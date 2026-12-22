#!/usr/bin/env bash
# 摸鱼小栈（MoyuArcade）子游戏静态产物批量构建脚本
# 用法：
#   ./scripts/build-subgames.sh                         # 构建全部 5 款已发布游戏
#   ./scripts/build-subgames.sh life-restart chinese-chess
#
# 可选环境变量：
#   SUBGAME_WORK_DIR=/tmp/moyu-subgames-build
#   NPM_REGISTRY=https://registry.npmmirror.com

set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
WORK_DIR="${SUBGAME_WORK_DIR:-/tmp/moyu-subgames-build}"
OUT_BASE="$ROOT_DIR/frontend/public/play"
BUILT_JSON="$ROOT_DIR/frontend/app/data/built-games.json"
NPM_REGISTRY="${NPM_REGISTRY:-https://registry.npmmirror.com}"

DEFAULT_SLUGS=("chinese-chess" "react-tetris" "life-restart" "handle" "vue-xiuxiangame" "2048" "neon-snake" "sokoban" "sudoku" "minesweeper" "nonogram" "froggit" "freecell" "robo-rescue" "checkers")
if [ "$#" -gt 0 ]; then
  SLUGS=("$@")
else
  SLUGS=("${DEFAULT_SLUGS[@]}")
fi

mkdir -p "$WORK_DIR" "$OUT_BASE"

clone_if_missing() {
  local slug="$1"
  local repo="$2"
  local dest="$WORK_DIR/$slug"
  if [ -d "$dest/.git" ]; then
    echo "[SKIP-CLONE] $slug 已存在于 $dest"
    return 0
  fi
  echo "[CLONE] $slug <- https://github.com/$repo.git"
  # GitHub 直连偶发 TLS 中断，失败后重试三次
  local attempt
  for attempt in 1 2 3; do
    rm -rf "$dest"
    if git clone --depth 1 "https://github.com/$repo.git" "$dest"; then
      return 0
    fi
    echo "[RETRY] $slug 第 $attempt 次克隆失败，稍后重试"
    sleep $((attempt * 5))
  done
  return 1
}

rewrite_abs_paths() {
  local html_path="$1"
  [ -f "$html_path" ] || return 0
  node -e '
    const fs = require("node:fs");
    const p = process.argv[1];
    let html = fs.readFileSync(p, "utf8");
    const updated = html.replace(/((?:src|href)=")\/(?!\/)/g, "$1./");
    if (updated !== html) {
      fs.writeFileSync(p, updated, "utf8");
      console.log(`[REWRITE] 已将 ${p} 中的根绝对路径改写为相对路径 ./`);
    }
  ' "$html_path"
}

copy_dist() {
  local src="$1"
  local slug="$2"
  local dest="$OUT_BASE/$slug"
  if [ ! -d "$src" ] || [ ! -f "$src/index.html" ]; then
    echo "[ERROR] $slug 构建目录缺失或不含 index.html: $src"
    return 1
  fi
  rm -rf "$dest"
  mkdir -p "$dest"
  cp -R "$src"/. "$dest"/ || return 1
  rewrite_abs_paths "$dest/index.html"
  echo "[OK] 已输出 $slug -> frontend/public/play/$slug/"
}

build_chinese_chess() {
  local src="$WORK_DIR/chinese-chess"
  clone_if_missing "chinese-chess" "itlwei/chess" || return 1
  local dest="$OUT_BASE/chinese-chess"
  rm -rf "$dest"
  mkdir -p "$dest"
  cp "$src/index.html" "$dest/" || return 1
  for dir in css js audio img; do
    if [ -d "$src/$dir" ]; then
      cp -R "$src/$dir" "$dest/" || return 1
    fi
  done
  [ -f "$src/LICENSE" ] && cp "$src/LICENSE" "$dest/"
  rewrite_abs_paths "$dest/index.html"
  # 移除上游不存在的遗留 Cordova 脚本引用，避免控制台 404
  node -e '
    const fs = require("node:fs");
    const p = process.argv[1];
    const html = fs.readFileSync(p, "utf8");
    const cleaned = html.replace(/<script[^>]*cordova[^>]*><\/script>\s*/gi, "");
    if (cleaned !== html) fs.writeFileSync(p, cleaned, "utf8");
  ' "$dest/index.html"
  echo "[OK] chinese-chess 静态产物已复制"
}

build_react_tetris() {
  local src="$WORK_DIR/react-tetris"
  clone_if_missing "react-tetris" "chvin/react-tetris" || return 1
  if [ -d "$src/docs" ] && [ -f "$src/docs/index.html" ]; then
    copy_dist "$src/docs" "react-tetris" || return 1
    return 0
  fi
  echo "[ERROR] react-tetris 未找到预构建 docs/ 目录"
  return 1
}

build_life_restart() {
  local src="$WORK_DIR/life-restart"
  local gh_pages_dir="$WORK_DIR/life-restart-gh-pages"
  clone_if_missing "life-restart" "VickScarlet/lifeRestart" || return 1

  # 尝试源码构建（需先执行 packages/data 的 v-transform）
  if (
    cd "$src" || exit 1
    npm_config_manage_package_manager_versions=false \
      pnpm install --no-frozen-lockfile --registry="$NPM_REGISTRY" || exit 1
    (
      cd "$src/packages/data" || exit 1
      npx --registry="$NPM_REGISTRY" -y v-transform transform -t ts -w src -d dist "**/[!~\$]*.xlsx" --map || exit 1
    ) || exit 1
    npm_config_manage_package_manager_versions=false \
      pnpm --filter @remake/web exec vite build --base=./ || exit 1
  ); then
    copy_dist "$src/apps/web/dist" "life-restart" && return 0
  fi

  # 若 v-transform 依赖 Bun 或源码构建失败，回退拉取官方 CI 产出的 gh-pages 分支
  echo "[WARN] life-restart 源码构建未成功，尝试回退拉取官方 gh-pages 预构建产物..."
  rm -rf "$gh_pages_dir"
  git clone --depth 1 -b gh-pages "https://github.com/VickScarlet/lifeRestart.git" "$gh_pages_dir" || return 1
  local dest="$OUT_BASE/life-restart"
  rm -rf "$dest"
  mkdir -p "$dest"
  # 排除 .git 目录
  find "$gh_pages_dir" -mindepth 1 -maxdepth 1 ! -name '.git' -exec cp -R {} "$dest/" \; || return 1
  if [ ! -f "$dest/index.html" ]; then
    echo "[ERROR] gh-pages 分支未找到 index.html"
    return 1
  fi
  rewrite_abs_paths "$dest/index.html"
  echo "[OK] 已通过官方 gh-pages 输出 life-restart -> frontend/public/play/life-restart/"
}

build_handle() {
  local src="$WORK_DIR/handle"
  clone_if_missing "handle" "antfu/handle" || return 1
  (
    cd "$src" || exit 1
    rm -rf node_modules
    npm install --legacy-peer-deps --registry="$NPM_REGISTRY" --no-audit --no-fund || exit 1
    ./node_modules/.bin/vite build --base=./ || exit 1
  ) || return 1
  copy_dist "$src/dist" "handle" || return 1
}

build_vue_xiuxiangame() {
  local src="$WORK_DIR/vue-xiuxiangame"
  clone_if_missing "vue-xiuxiangame" "setube/vue-xiuxiangame" || return 1
  (
    cd "$src" || exit 1
    rm -rf node_modules
    npm install --legacy-peer-deps --registry="$NPM_REGISTRY" --no-audit --no-fund || exit 1
    ./node_modules/.bin/vite build --base=./ || exit 1
  ) || return 1
  copy_dist "$src/dist" "vue-xiuxiangame" || return 1
  # 移除第三方统计脚本（避免离线控制台报错并保护玩家隐私）
  node -e '
    const fs = require("node:fs");
    const p = process.argv[1];
    const html = fs.readFileSync(p, "utf8");
    const cleaned = html
      .replace(/<script[^>]*51\.la[^>]*><\/script>\s*/gi, "")
      .replace(/<script[^>]*>\s*LA\.init\([^<]*<\/script>\s*/gi, "");
    if (cleaned !== html) fs.writeFileSync(p, cleaned, "utf8");
  ' "$OUT_BASE/vue-xiuxiangame/index.html"
}

FAILED=()
for slug in "${SLUGS[@]}"; do
  echo ""
  echo "========== 构建 $slug =========="
  case "$slug" in
    chinese-chess)
      build_chinese_chess || FAILED+=("$slug")
      ;;
    react-tetris)
      build_react_tetris || FAILED+=("$slug")
      ;;
    life-restart)
      build_life_restart || FAILED+=("$slug")
      ;;
    handle)
      build_handle || FAILED+=("$slug")
      ;;
    vue-xiuxiangame)
      build_vue_xiuxiangame || FAILED+=("$slug")
      ;;
    2048|neon-snake|sokoban|sudoku|minesweeper|nonogram|froggit|freecell|robo-rescue|checkers)
      node "$ROOT_DIR/scripts/build-reviewed-games.mjs" "$slug" || FAILED+=("$slug")
      ;;
    *)
      echo "[WARN] 未知或尚未配置构建流程的 slug: $slug"
      FAILED+=("$slug")
      ;;
  esac
done

echo ""
echo "========== 刷新 built-games.json 与绝对路径体检 =========="
node -e '
const fs = require("node:fs");
const path = require("node:path");
const outBase = process.argv[1];
const builtJson = process.argv[2];
const entries = fs.readdirSync(outBase, { withFileTypes: true })
  .filter(d => d.isDirectory())
  .map(d => d.name)
  .filter(slug => {
    const htmlPath = path.join(outBase, slug, "index.html");
    if (!fs.existsSync(htmlPath)) return false;
    const stat = fs.statSync(htmlPath);
    if (stat.size === 0) return false;
    const html = fs.readFileSync(htmlPath, "utf8");
    const absRefs = html.match(/(?:src|href)="\/(?!\/)[^"]+"/g) || [];
    if (absRefs.length > 0) {
      console.warn(`[WARN] ${slug}/index.html 发现疑似根绝对路径引用:`, absRefs.join(", "));
    } else {
      console.log(`[OK] ${slug}/index.html 路径检查通过`);
    }
    return true;
  })
  .sort();
fs.mkdirSync(path.dirname(builtJson), { recursive: true });
fs.writeFileSync(builtJson, JSON.stringify(entries, null, 2) + "\n", "utf8");
console.log("已写入 built-games.json:", entries.join(", ") || "(empty)");
' "$OUT_BASE" "$BUILT_JSON"

if [ "${#FAILED[@]}" -gt 0 ]; then
  echo ""
  echo "[WARN] 以下子游戏构建失败: ${FAILED[*]}"
  exit 1
fi
