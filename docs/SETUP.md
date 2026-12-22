# 摸鱼小栈（MoyuArcade）部署与验收说明

本文承接旧版 README 的完整部署内容；双语首页（[README.md](../README.md) / [README.zh-CN.md](../README.zh-CN.md)）只保留简明快速开始。功能说明见 [FEATURES.md](FEATURES.md)。

## 目录结构

```text
moyu-arcade/
├── docs/
│   ├── PRD.md                 # 产品需求文档 (v1.0)
│   ├── TECH_DESIGN.md         # 技术架构与实施方案 (v3.0)
│   ├── FEATURES.md            # 功能手册（图文）
│   ├── SETUP.md               # 本文档：部署与验收
│   └── screenshots/           # 手册与首页使用的实机截图
├── frontend/                  # Nuxt 4 前台大厅（SSG + SEO + PWA + 可选 API 接入）
│   ├── app/
│   │   ├── assets/css/        # 暖纸墨色 + 朱砂红 Design Tokens
│   │   ├── components/        # HeaderBar, FilterBar, GameCard, GameArtwork, GamePlayer, AuthModal, Boss*
│   │   ├── composables/       # useTheme, useAuth, useGameStore, useBossKey
│   │   ├── data/              # games.json（sync 生成）, built-games.json（build 生成）
│   │   ├── pages/             # /, /games/[slug], /submit, /about, /admin
│   │   ├── types/             # TypeScript 类型定义
│   │   └── utils/             # 筛选校验与老板键预设工具
│   ├── public/play/           # 子游戏构建产物（与 /games/[slug] 详情路由隔离）
│   └── tests/                 # Vitest 单元测试
├── backend/                   # Java 21 + Spring Boot 3.5 + MyBatis-Plus + Sa-Token
│   ├── continew-module-moyu/  # auth / catalog / member / stats / boss / feedback / common / config
│   └── continew-server/       # 启动入口、dev(H2)/prod(PG+Redis) 配置与集成测试
├── scripts/
│   ├── sources.json           # 人工维护的上游仓库 + 中文覆盖项
│   ├── sync-games.mjs         # 自动拉取 GitHub API 元信息 -> frontend/app/data/games.json
│   ├── build-subgames.sh      # 拉取并构建子游戏产物 -> frontend/public/play/<slug>/
│   └── jpom-deploy.sh         # Jpom 构建入口：产物缓存/镜像构建/备份回滚/健康检查
├── sql/
│   ├── 01_moyu_schema.sql     # PostgreSQL 16 业务表 DDL 与种子数据
│   └── 02_moyu_users.sql      # 独立部署用户表（纯 DDL，无默认口令）
├── deploy/
│   ├── nginx.conf             # web 容器的 Nginx 配置（还原真实 IP、分流与缓存）
│   ├── web.Dockerfile         # 前台镜像：pnpm generate + Nginx 托管
│   └── prototype/index.html   # 已定稿可交互单文件原型
├── .github/workflows/         # push main：前后端测试 -> 触发 Jpom 构建部署
├── docker-compose.yml         # PostgreSQL 16 + Redis 7 + backend + web（唯一入口）
└── .env.example               # 环境变量模板（敏感凭据一律走环境变量）
```

## 快速开始

### 1. 安装前端依赖

```bash
cd frontend
pnpm install --registry=https://registry.npmmirror.com
```

### 2. 同步游戏元信息 & 构建子游戏产物（可选）

```bash
# 同步元信息（避免限流可传 GITHUB_TOKEN）
node scripts/sync-games.mjs

# 构建全部 5 款已发布游戏，或仅构建指定游戏
./scripts/build-subgames.sh
./scripts/build-subgames.sh chinese-chess life-restart
```

构建完成后会自动刷新 `frontend/app/data/built-games.json`，并检查 `index.html` 中是否残留根绝对路径引用。

### 3. 启动前端（纯静态模式 / 联调模式）

```bash
cd frontend
pnpm dev          # 纯静态游客模式（无后端依赖）

# 连接本地后端联调（启用登录、收藏/最近游玩云同步、点赞、老板键文本同步与 /admin 管理台）
NUXT_PUBLIC_API_BASE=http://localhost:8000 pnpm dev
```

> **当前版本注意**：由于前端 `resolveApiBase()` 的已知缺陷（见 FEATURES.md「使用限制与已知问题」8.2），上述联调模式下浏览器侧仍会判定为纯静态模式，登录/云同步/管理台入口不出现。后端 API 本身可用 curl 直接验证。

前端测试、类型检查与静态生成：

```bash
cd frontend
pnpm test         # Vitest 单元测试
pnpm typecheck    # TypeScript 类型检查
pnpm generate     # 生成 SSG 静态站点到 .output/public（含 sitemap.xml、robots.txt、PWA）
```

本地静态产物预览（因 `nuxt generate` 无服务端入口）：

```bash
python3 -m http.server 3000 --directory frontend/.output/public
```

### 4. 环境变量配置

敏感凭据（数据库密码、Redis 密码、管理员初始密码、`GITHUB_TOKEN` 等）均通过环境变量注入，绝不入库：

```bash
cp .env.example .env
# 编辑 .env，填写 POSTGRES_PASSWORD 及可选的 MOYU_ADMIN_USERNAME / MOYU_ADMIN_PASSWORD
```

变量清单见 `.env.example`（15 个：`POSTGRES_DB/USER/PASSWORD`、`REDIS_PASSWORD`、`MOYU_ADMIN_USERNAME/PASSWORD/NICKNAME`、`MOYU_CORS_ALLOWED_ORIGINS`、`SA_TOKEN_TIMEOUT`、`NUXT_PUBLIC_API_BASE`、`NUXT_PUBLIC_SITE_URL`、`MOYU_WEB_PORT`、`MOYU_JAVA_OPTS`、`NPM_REGISTRY`、`GITHUB_TOKEN`）。前端单独联调也可复制 `frontend/.env.example` 为 `frontend/.env`。

### 5. 启动后端服务

#### 方式 A：H2 内存库开发模式（零外部依赖）

```bash
# 留空则不创建默认管理员；需要登录 /admin 时通过环境变量注入：
MOYU_ADMIN_USERNAME=admin MOYU_ADMIN_PASSWORD=<你的强密码> \
  mvn -f backend/pom.xml -s backend/.mvn/settings.xml -pl continew-server spring-boot:run
```

默认监听 `http://localhost:8000`，启动后自动加载 `schema-h2.sql` 与 `data-h2.sql`（仅内置 5 款已发布游戏，无硬编码管理员密码或哈希）。dev 配置下 `MOYU_CORS_ALLOWED_ORIGINS` 缺省为 `*`，方便本地联调。

#### 方式 B：Docker Compose（PostgreSQL 16 + Redis 7 + Backend + Nginx 前台）

```bash
# 确保根目录已存在 .env 且已填写 POSTGRES_PASSWORD、REDIS_PASSWORD、
# MOYU_CORS_ALLOWED_ORIGINS、NUXT_PUBLIC_API_BASE、NUXT_PUBLIC_SITE_URL
docker compose up -d --build
```

Compose 生产拓扑：PostgreSQL 与 Redis 仅在 Compose 内网可达（不发布端口，Redis 启用密码），
唯一入口是 `web`（Nginx 托管 Nuxt SSG 产物并转发 `/api/`），仅绑定宿主机回环地址
`127.0.0.1:${MOYU_WEB_PORT:-8020}`，由网关（Lucky / Nginx）反向代理对外提供 HTTPS。

### 6. 后端测试与打包

```bash
mvn -f backend/pom.xml -s backend/.mvn/settings.xml test
mvn -f backend/pom.xml -s backend/.mvn/settings.xml package
```

### 7. 自动部署（NAS · Jpom）

线上运行于家庭 NAS，通过 Jpom 实现推 `main` 自动构建部署：

- **发版流程**：push 到 `main` → GitHub Actions 跑前后端测试 → 全部通过后调用 Jpom
  触发接口（Secret `JPOM_MOYU_TRIGGER_URL`）→ Jpom 经专用只读 SSH 部署密钥拉取代码 →
  执行 `scripts/jpom-deploy.sh` → 子游戏产物按清单哈希缓存还原/重建 → 构建镜像 →
  备份数据库并保留回滚镜像 → 重建容器 → 健康检查通过后结束；Actions 会等待 Jpom
  构建结果，失败或超时则任务标红。
- **Jpom 构建项**：「摸鱼小栈」（分支 `main`，构建命令 `bash scripts/jpom-deploy.sh`，
  发布方式「不发布」，开启「严格执行」使脚本非零退出码判定构建失败）。
- **生产配置**：NAS 上 `/vol1/docker/jpom/data/moyu-arcade/deploy.env`（仅 root 可读，
  变量名与 `.env.example` 一致）；数据库备份滚动保留 10 份于同目录 `backups/`。
- **子游戏产物**：不入库（`.gitignore` 忽略），由构建脚本在 NAS 生成并按
  `sources.json + build-subgames.sh` 哈希缓存；清单未变时秒级还原。
- **公网入口**：`https://moyu.pnkx.top:8`（Lucky 反代 `127.0.0.1:8020`，
  泛域名 `*.pnkx.top` 证书）。本地直连验证用 `http://127.0.0.1:8020`。

### 8. 隐私与安全红线

- **老板键截图不离端**：自定义上传的工作截图（`imageDataUrl`）仅保存于浏览器 `localStorage`，前后端均强制剥离该字段且云端不落盘。
- **零硬编码凭据**：所有数据库口令、管理员初始账号口令与 Token 均走环境变量；`.env` / `.env.*` / `*.pem` / `*.key` 等已在 `.gitignore` 严格忽略。
- **输入安全**：`source_url` 仅允许 `https://`；投稿、报错与老板键文本入库前剥离 HTML 标签。
- **快速下架**：管理员在 `/admin` 或 `PATCH /api/v1/admin/moyu/games/{id}/status` 切换为 `hidden` 后，立即清除目录缓存并在前台下线。

## 验收清单（本地）

1. `pnpm test`、`pnpm typecheck` 全绿；`mvn ... test` 全绿（CI 在 push main 时同样执行）。
2. `pnpm dev` 打开 `http://localhost:3000`：大厅可筛选、可搜索、可收藏、可游玩 5 款游戏；老板键 `Esc` 触发伪装并静音游戏。
3. 联调模式（`NUXT_PUBLIC_API_BASE`）下后端 `/actuator/health` 为 UP，`GET /api/v1/games` 返回 5 款游戏；浏览器侧登录/管理台受 8.2 已知缺陷影响不可达，属当前版本预期。
4. `pnpm generate` 后用静态服务器预览 `.output/public`，确认 PWA manifest、sitemap.xml、robots.txt 生成。
