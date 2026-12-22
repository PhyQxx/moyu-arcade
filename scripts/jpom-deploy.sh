#!/usr/bin/env bash
# 摸鱼小栈（MoyuArcade）Jpom 构建脚本
#
# 由 Jpom 在拉取代码后、于构建工作区（仓库根目录）内执行：
#   还原或构建子游戏产物 -> 校验 Compose -> 备份数据库 -> 构建镜像 -> 重建容器 -> 健康检查
#
# 可选环境变量（一般使用默认值即可）：
#   MOYU_DATA_DIR=/vol1/docker/jpom/data/moyu-arcade          持久化目录：deploy.env、子游戏缓存、数据库备份
#   MOYU_ENV_FILE=$MOYU_DATA_DIR/deploy.env                   生产配置（变量名与 .env.example 一致）
#   MOYU_NODE_BIN_DIR=/root/.nvm/versions/node/v22.22.0/bin   宿主机 Node 22（Jpom 进程的 PATH 不含 nvm）
#   MOYU_PROXY=http://127.0.0.1:7890                           宿主机代理；可达时仅让 git 克隆走代理，留空则直连
#   NPM_REGISTRY=https://registry.npmmirror.com

set -euo pipefail

DATA_DIR="${MOYU_DATA_DIR:-/vol1/docker/jpom/data/moyu-arcade}"
ENV_FILE="${MOYU_ENV_FILE:-$DATA_DIR/deploy.env}"
NODE_BIN_DIR="${MOYU_NODE_BIN_DIR:-/root/.nvm/versions/node/v22.22.0/bin}"
MOYU_PROXY="${MOYU_PROXY-http://127.0.0.1:7890}"
CACHE_DIR="$DATA_DIR/play-cache"
WORK_DIR="$DATA_DIR/subgame-work"
BACKUP_DIR="$DATA_DIR/backups"
PLAY_DIR="frontend/public/play"
BUILT_JSON="frontend/app/data/built-games.json"
KEEP_BACKUPS=10
KEEP_ROLLBACK=3

log() { printf '\n[moyu-deploy] %s\n' "$*"; }
die() { printf '\n[moyu-deploy] 错误: %s\n' "$*" >&2; exit 1; }

# 读取 deploy.env 中的单个变量并去掉成对引号。不 source 整个文件，避免密码里的特殊字符被 shell 解释。
env_get() {
  local value
  value="$(grep -E "^${1}=" "$ENV_FILE" | tail -n 1 | cut -s -d= -f2- || true)"
  case "$value" in
    \"*\") value="${value:1:${#value}-2}" ;;
    \'*\') value="${value:1:${#value}-2}" ;;
  esac
  printf '%s' "$value"
}

clear_play_dir() {
  # .gitkeep 是仓库跟踪文件，只清理其余产物
  find "$PLAY_DIR" -mindepth 1 ! -name .gitkeep -exec rm -rf {} + 2>/dev/null || true
}

restore_play_cache() {
  local key_dir="$1"
  clear_play_dir
  tar -xzf "$key_dir/play.tar.gz" -C "$PLAY_DIR"
  cp "$key_dir/built-games.json" "$BUILT_JSON"
}

prune_play_cache() {
  local old
  old="$(ls -1dt "$CACHE_DIR"/*/ 2>/dev/null | tail -n +$((KEEP_ROLLBACK + 1)) || true)"
  [ -z "$old" ] || rm -rf $old
}

[ -f "$ENV_FILE" ] || die "未找到生产配置 $ENV_FILE"
[ -d "$NODE_BIN_DIR" ] || die "未找到 Node 目录 $NODE_BIN_DIR"
export PATH="$NODE_BIN_DIR:$PATH"

# Jpom 进程不带 shell 里的代理变量，而宿主机侧的子游戏构建要从 GitHub 克隆源码。
# 本机代理可达时，仅通过 git 配置让 git 走代理；npm 等仍直连各自的镜像源。
if [ -n "$MOYU_PROXY" ]; then
  proxy_endpoint="${MOYU_PROXY#*://}"
  proxy_endpoint="${proxy_endpoint%%/*}"
  proxy_host="${proxy_endpoint%:*}"
  proxy_port="${proxy_endpoint##*:}"
  if (exec 3<>"/dev/tcp/$proxy_host/$proxy_port") 2>/dev/null; then
    export GIT_CONFIG_COUNT=1 GIT_CONFIG_KEY_0="http.proxy" GIT_CONFIG_VALUE_0="$MOYU_PROXY"
    log "git 克隆经由本机代理 $MOYU_PROXY"
  else
    log "本机代理 $MOYU_PROXY 不可达，git 直连"
  fi
  unset proxy_endpoint proxy_host proxy_port
fi

WEB_PORT="$(env_get MOYU_WEB_PORT)"
WEB_PORT="${WEB_PORT:-8020}"
COMPOSE=(docker compose --env-file "$ENV_FILE")
STAMP="$(date +%Y%m%d-%H%M%S)"
BUILD_LOG="$(mktemp)"

# build-subgames.sh 会改写被跟踪的 built-games.json，结束时恢复成仓库版本，保证 Jpom 下次拉取不受影响
cleanup() {
  git checkout -- "$BUILT_JSON" 2>/dev/null || true
  rm -f "$BUILD_LOG"
}
trap cleanup EXIT

log "构建信息: commit=${BUILD_COMMIT_ID:-unknown} branch=${BUILD_BRANCH_NAME:-unknown} build=#${BUILD_NUMBER_ID:-unknown}"

mkdir -p "$CACHE_DIR" "$WORK_DIR" "$BACKUP_DIR" "$PLAY_DIR"

# 1. 子游戏产物：仓库不收录，按 sources.json 与构建脚本的哈希缓存，只在清单变化时重建
node scripts/build-reviewed-games.mjs --verify
MANIFEST_KEY="$(cat scripts/sources.json scripts/build-subgames.sh scripts/build-reviewed-games.mjs vendor/reviewed-games/manifest.json | sha256sum | cut -d' ' -f1)"
KEY_DIR="$CACHE_DIR/$MANIFEST_KEY"
if [ -f "$KEY_DIR/play.tar.gz" ]; then
  log "命中子游戏缓存 ${MANIFEST_KEY:0:12}，直接还原"
  restore_play_cache "$KEY_DIR"
else
  log "子游戏缓存未命中，开始在宿主机构建（首次需要数分钟）"
  clear_play_dir
  # Base cache is the exact unchanged five-game manifest from the previous release.
  # This path avoids re-downloading unrelated upstream games when adding vendored snapshots.
  LEGACY_KEY_DIR="$CACHE_DIR/ca16e5ab5adcad3f000f0ac8a06e848a2df69b6ad3191a228c1531e40f56aebd"
  legacy_ready=0
  if [ -f "$LEGACY_KEY_DIR/play.tar.gz" ] && [ -f "$LEGACY_KEY_DIR/built-games.json" ]; then
    restore_play_cache "$LEGACY_KEY_DIR"
    if node -e 'const fs=require("node:fs");const s=["chinese-chess","react-tetris","life-restart","handle","vue-xiuxiangame"];if(s.some(x=>!fs.existsSync("frontend/public/play/"+x+"/index.html")))process.exit(1)'; then
      legacy_ready=1
      for slug in $(node -e 'console.log(Object.keys(require("./vendor/reviewed-games/manifest.json")).join(" "))'); do
        node scripts/build-reviewed-games.mjs "$slug" || die "审核产物复制失败: $slug"
      done
      node -e 'const fs=require("node:fs");const a=fs.readdirSync("frontend/public/play",{withFileTypes:true}).filter(x=>x.isDirectory()&&fs.existsSync("frontend/public/play/"+x.name+"/index.html")).map(x=>x.name).sort();fs.writeFileSync("frontend/app/data/built-games.json",JSON.stringify(a,null,2)+"\n")'
      log "已复用上一版精确匹配的五款老游戏产物，并添加本次审核快照"
    fi
  fi
  if [ "$legacy_ready" -eq 1 ] || SUBGAME_WORK_DIR="$WORK_DIR" NPM_REGISTRY="${NPM_REGISTRY:-https://registry.npmmirror.com}" \
      bash scripts/build-subgames.sh; then
    rm -rf "$KEY_DIR.tmp"
    mkdir -p "$KEY_DIR.tmp"
    tar -czf "$KEY_DIR.tmp/play.tar.gz" -C "$PLAY_DIR" --exclude=.gitkeep .
    cp "$BUILT_JSON" "$KEY_DIR.tmp/built-games.json"
    mv "$KEY_DIR.tmp" "$KEY_DIR"
    prune_play_cache
  else
    LATEST="$(ls -1t "$CACHE_DIR"/*/built-games.json 2>/dev/null | head -n 1 || true)"
    [ -n "$LATEST" ] || die "子游戏构建失败，且没有可用的历史缓存"
    log "子游戏构建失败，回退到最近一次缓存 $(basename "$(dirname "$LATEST")" | cut -c1-12)"
    restore_play_cache "$(dirname "$LATEST")"
  fi
fi
log "已就绪子游戏: $(tr -d '\n ' < "$BUILT_JSON")"
# Never deploy a fallback cache missing a published game.
node -e 'const fs=require("node:fs");const src=JSON.parse(fs.readFileSync("scripts/sources.json"));const built=new Set(JSON.parse(fs.readFileSync("frontend/app/data/built-games.json")));const missing=src.filter(x=>x.status==="published"||(!x.status&&x.licenseStatus!=="pending")).filter(x=>!built.has(x.slug)||!fs.existsSync("frontend/public/play/"+x.slug+"/index.html"));if(missing.length){console.error("Missing published assets",missing.map(x=>x.slug));process.exit(1)}'


# 2. 校验 Compose 配置
log "校验 Compose 配置"
"${COMPOSE[@]}" config --quiet

# 3. 数据库已在运行时先备份，再动任何容器
if [ "$("${COMPOSE[@]}" ps --status running -q postgres 2>/dev/null | wc -l)" -gt 0 ]; then
  log "备份 PostgreSQL"
  BACKUP_FILE="$BACKUP_DIR/moyu-$STAMP.sql.gz"
  if "${COMPOSE[@]}" exec -T --user postgres postgres \
      sh -c 'pg_dump -U "$POSTGRES_USER" -d "$POSTGRES_DB" --no-owner' | gzip > "$BACKUP_FILE"; then
    ls -1t "$BACKUP_DIR"/moyu-*.sql.gz 2>/dev/null | tail -n +$((KEEP_BACKUPS + 1)) | xargs -r rm -f
    log "数据库备份完成: $(basename "$BACKUP_FILE") ($(du -h "$BACKUP_FILE" | cut -f1))"
  else
    rm -f "$BACKUP_FILE"
    die "数据库备份失败，终止发布"
  fi
fi

# 4. 给当前运行中的镜像打回滚标签
for service in backend web; do
  if docker image inspect "moyu-arcade-$service:latest" >/dev/null 2>&1; then
    docker tag "moyu-arcade-$service:latest" "moyu-arcade-$service:rollback-$STAMP"
  fi
done
for service in backend web; do
  docker images --format '{{.Tag}}' "moyu-arcade-$service" | grep '^rollback-' | sort -r \
    | tail -n +$((KEEP_ROLLBACK + 1)) | xargs -r -I{} docker rmi "moyu-arcade-$service:{}" >/dev/null 2>&1 || true
done

# 5. 构建镜像。共享 BuildKit 缓存出现权限错误时，仅本次构建回退到旧构建器，不清理或改动其他项目的缓存。
log "构建镜像 backend + web"
if ! "${COMPOSE[@]}" build >"$BUILD_LOG" 2>&1; then
  cat "$BUILD_LOG" >&2
  if grep -Eq '/buildkit/content/blobs/.*operation not permitted' "$BUILD_LOG"; then
    log "检测到 BuildKit 缓存权限错误，使用旧构建器重试"
    DOCKER_BUILDKIT=0 "${COMPOSE[@]}" build
  else
    die "镜像构建失败，线上容器未被改动"
  fi
else
  tail -n 40 "$BUILD_LOG"
fi

# 6. 重建容器
log "重建容器"
if ! "${COMPOSE[@]}" up -d --no-build --remove-orphans; then
  "${COMPOSE[@]}" ps -a >&2 || true
  "${COMPOSE[@]}" logs --no-color --tail=120 backend >&2 || true
  die "容器启动失败，请检查上方日志"
fi

# 7. 健康检查：首页可访问，且目录接口（依赖 PostgreSQL 与 Redis）正常返回
BASE_URL="http://127.0.0.1:$WEB_PORT"
log "健康检查 $BASE_URL"
healthy=0
for attempt in $(seq 1 40); do
  if curl -fsS -m 5 "$BASE_URL/api/v1/games" 2>/dev/null | grep -q '"code":0' \
      && curl -fsS -m 5 -o /dev/null "$BASE_URL/" 2>/dev/null; then
    healthy=1
    break
  fi
  sleep 3
done
if [ "$healthy" -ne 1 ]; then
  "${COMPOSE[@]}" ps -a >&2 || true
  "${COMPOSE[@]}" logs --no-color --tail=120 backend web >&2 || true
  die "健康检查失败，请检查上方日志；回滚镜像已保留为 moyu-arcade-{backend,web}:rollback-$STAMP"
fi

# New games are published in PostgreSQL only after the static entry points are verified.
for slug in 2048 neon-snake sokoban sudoku minesweeper nonogram froggit freecell robo-rescue checkers; do
  curl -fsS -m 8 -o /dev/null "$BASE_URL/play/$slug/index.html" || die "新游戏静态入口不可用: $slug"
done
"${COMPOSE[@]}" exec -T postgres sh -c 'psql -v ON_ERROR_STOP=1 -U "$POSTGRES_USER" -d "$POSTGRES_DB"' < sql/03_moyu_games_batch2.sql
# Invalidate just the catalog cache, not Redis data or sessions.
"${COMPOSE[@]}" exec -T redis sh -c 'REDISCLI_AUTH="$REDIS_PASSWORD" redis-cli DEL moyu:catalog:published' >/dev/null
catalog_json="$(curl -fsS -m 10 "$BASE_URL/api/v1/games")"
CATALOG_JSON="$catalog_json" node -e 'const j=JSON.parse(process.env.CATALOG_JSON);const slugs=new Set((j.data||[]).map(g=>g.slug));const expected=Object.keys(require("./vendor/reviewed-games/manifest.json"));if(j.code!==0||expected.some(s=>!slugs.has(s))){console.error("New game catalog validation failed");process.exit(1)}'
log "部署完成: commit=${BUILD_COMMIT_ID:-unknown} -> $BASE_URL"
"${COMPOSE[@]}" ps
