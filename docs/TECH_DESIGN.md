# 摸鱼小栈（MoyuArcade）可落地技术实现方案

- **文档版本**：v3.0（定稿可执行版）
- **项目名称**：摸鱼小栈 / MoyuArcade（`moyu-arcade`）
- **核心原则**：复用成熟开源底座、前后台物理隔离、静态产物独立分发、游客免登录可用、隐私数据不离端

## 1. 定稿技术架构

整体采用 **“Nuxt 4 定制前台大厅 + ContiNew Admin 后端与运营后台 + 对象存储 CDN + 独立 `iframe` 沙箱”** 的组合方案，避免从零重复造登录、RBAC、限流、后台 CRUD 等轮子。

```mermaid
flowchart TD
    U["用户浏览器 (桌面 / 手机 / 微信)"] --> N["Nginx 反向代理 / CDN"]
    N -->|"HTML / SEO 页面"| FE["frontend: Nuxt 4 大厅 (SSG / SSR)"]
    N -->|"/games/* 与 /covers/*"| OS["对象存储 + CDN (OSS / COS / R2)"]
    N -->|"/api/*"| BE["backend: ContiNew Admin (Spring Boot 3)"]
    N -->|"/admin/*"| ADM["admin-ui: 运营后台 (仅内部使用)"]

    BE --> PG["PostgreSQL 16"]
    BE --> RD["Redis 7 (缓存 / 排行 / 限流)"]
    BE -.->|"定时任务同步"| GH["GitHub REST API"]
    FE --> LS["localStorage (游客兜底 + 老板键本地截图)"]
```

### 技术选型清单

| 模块 | 选型 | 协议 | 选择理由 |
| --- | --- | --- | --- |
| 前台大厅 | **Nuxt 4**（基于 `antfu/vitesse-nuxt`）+ `@nuxtjs/seo` + `VitePWA` | MIT | 原生 SEO（Sitemap / Meta / JSON-LD）、首屏直出快、自带暗色模式与离线缓存；如需 Nuxt 3 则锁定 `@nuxtjs/seo` v5 |
| UI 组件 | **Tailwind / UnoCSS**（可按需配 `nuxt/ui` v4） | MIT | 轻量化还原“暖纸墨色 + 朱砂红”定稿视觉，绝不引入后台重组件库 |
| 后端底座 | **ContiNew Admin**（Spring Boot 3 + Sa-Token + MyBatis-Plus + Redisson） | Apache-2.0 | 代码规范清爽，开箱提供登录、RBAC、代码生成器、限流、XSS 过滤、Docker 部署 |
| 运营后台 | ContiNew Admin UI（内部独立部署） | Apache-2.0 | 只用于游戏审核、上下架、协议核验、处理报错与版权投诉，不对玩家暴露 |
| 数据库 | **PostgreSQL 16** | PostgreSQL | 支持 JSONB 存储标签与老板键文本配置，扩展性好 |
| 缓存/排行 | **Redis 7** | - | 列表缓存、游玩热度缓冲、热门榜/高分榜（ZSet）、接口限流 |
| 静态托管 | **OSS / COS / Cloudflare R2 + CDN** | - | 游戏构建产物与封面图独立分发，零占业务服务器带宽 |

## 2. 工程目录结构（Monorepo）

```text
moyu-arcade/
├── docs/
│   ├── PRD.md                      # 产品需求文档
│   └── TECH_DESIGN.md              # 本文档
├── prototype/
│   └── index.html                  # 已定稿的可交互视觉原型（参考源）
├── frontend/                       # Nuxt 4 玩家大厅
│   ├── app/
│   │   ├── pages/
│   │   │   ├── index.vue           # 大厅首页（筛选 / 搜索 / 收藏 / 最近游玩）
│   │   │   ├── games/[slug].vue    # 独立游戏详情与试玩页（SEO 入口）
│   │   │   ├── submit.vue          # 玩家投稿开源小游戏
│   │   │   └── about.vue           # 开源致谢、协议说明与版权下架入口
│   │   ├── components/
│   │   │   ├── HeaderBar.vue       # 导航栏 + 搜索 + 随机 + 主题 + 老板键
│   │   │   ├── FilterBar.vue       # 分类细线 Tab + 手机适配/宽松协议开关
│   │   │   ├── GameCard.vue        # 卡片（编号、SVG 封面/WebP、协议、收藏）
│   │   │   ├── GameArtwork.vue     # 10 套极简几何 SVG 兜底封面
│   │   │   ├── GamePlayer.vue      # iframe 沙箱播放器（ClientOnly）
│   │   │   ├── BossOverlay.vue     # 老板键伪装页（表格 / 文档 / 全屏截图）
│   │   │   └── BossSettingsModal.vue # 老板键自定义设置弹窗
│   │   ├── composables/
│   │   │   ├── useGameStore.ts     # 统一数据层（游客 localStorage / 登录 API）
│   │   │   └── useBossKey.ts       # 快捷键监听、标签页标题替换、配置持久化
│   │   └── utils/
│   │       └── bossPresets.ts      # 研发 / 产品运营 / 财务行政 / 通用文档模板
│   ├── public/games/               # 本地联调时的子游戏构建产物
│   └── nuxt.config.ts
├── backend/                        # 基于 ContiNew Admin 裁剪 + 业务模块
│   └── continew-module-moyu/       # 新增自定义业务模块
│       ├── catalog/                # 游戏目录、筛选、GitHub 元信息同步任务
│       ├── member/                 # 收藏、最近游玩、游客数据合并 sync
│       ├── boss/                   # 老板键文本配置云同步（剥离图片字段）
│       ├── stats/                  # 游玩计数缓冲刷盘、点赞、排行榜
│       └── feedback/               # 报错反馈、版权移除、游戏投稿
├── scripts/
│   ├── sources.json                # 人工维护的上游仓库 + 中文覆盖项
│   ├── sync-games.mjs              # 自动拉取 GitHub API 元信息 + 合并清单
│   ├── build-subgames.sh           # 拉取仓库、改相对路径构建并输出产物
│   └── capture-covers.mjs          # 可选：Playwright 截取首屏并压成 WebP
├── sql/
│   └── 01_moyu_schema.sql          # 业务表 DDL（挂载在 ContiNew 库内）
└── docker-compose.yml              # nginx + backend + postgres + redis
```

## 3. 核心业务实现方案

### 3.1 游戏接入与元信息同步（混合模式）

采用 **“人工覆盖为主 + 脚本自动拉取客观信息”** 的流程：

1. **`scripts/sources.json`**（人工仅维护 5 行）：上游 `repo`、固定 `commit/tag`、中文名 `name`、平台分类 `category`、`licenseStatus`（`permissive` / `attribution` / `pending`）、横竖屏与手机适配标记。
2. **`scripts/sync-games.mjs`**：调用 GitHub REST API 自动补齐 `author`、`license`、`repoStars`、`repoUpdatedAt`，人工字段优先级高于自动字段。
3. **`scripts/build-subgames.sh`**：浅克隆指定版本 → 注入相对路径配置 → 执行 `build` → 同步产物至对象存储或 `public/games/<slug>/`：
   - Vite 项目：`base: './'`
   - Vue CLI / Webpack：`publicPath: './'`
   - CRA：`package.json` 增加 `"homepage": "."`
   - 原生 HTML/JS：将绝对根路径 `/...` 改写为 `./...`
4. **首批上线范围**：仅发布 `licenseStatus` 为 `permissive`（MIT / Apache-2.0）及已显著署名的项目（`lifeRestart`、`handle`、`itlwei/Chess`、`react-tetris`、`vue-xiuxiangame`）；其余 `pending` 项目先留 `draft` 状态。

### 3.2 Nuxt 4 路由、SEO 与首屏性能

- **独立详情页 `/games/[slug]`**：预渲染出完整 HTML（含游戏简介、操作提示、原作者、协议、仓库链接），配合 `@nuxtjs/seo` 自动生成 `sitemap.xml`、`robots.txt` 与 JSON-LD（`VideoGame` / `SoftwareApplication`）。
- **首屏极轻原则**：
  - 首页仅渲染轻量的游戏卡片元数据（Gzip 后控制在 100 KB 级）；
  - 游戏本体绝不预加载，点击试玩才在 `<ClientOnly>` 内挂载 `iframe`；
  - 极简 SVG 封面零额外网络请求；后续若启用真实截图，统一压缩为 `< 60 KB` 的 WebP 并加 `loading="lazy"`。
- **渲染策略**：
  - `/games/[slug]`、`/about` 使用静态预渲染（SSG / ISR）提升收录与首屏速度；
  - 大厅首页支持 SSG 首屏直出，客户端挂载后按需拉取最新热度、点赞与个人收藏态。

### 3.3 `iframe` 沙箱播放器实现

```vue
<ClientOnly>
  <iframe
    v-if="activeGame"
    :key="`${activeGame.slug}-${reloadSeed}`"
    :src="activeGame.entryUrl"
    :title="activeGame.name"
    sandbox="allow-scripts allow-same-origin allow-pointer-lock allow-modals allow-forms"
    allow="fullscreen; autoplay"
    referrerpolicy="no-referrer"
    loading="lazy"
  />
</ClientOnly>
```

- **保留 `allow-same-origin`**：确保子游戏可正常读写自身 `localStorage` / `IndexedDB` 存档。
- **干净卸载**：关闭播放器或触发老板键时必须用 `v-if` 销毁 DOM，避免背景音乐与 `keydown` 监听残留。
- **重开机制**：通过自增 `reloadSeed` 强制重建 `iframe`，兼容所有框架的游戏。
- **竖屏适配**：桌面端打开竖屏游戏默认居中限制宽度（`410px`），并提供手动切换宽屏/全屏按钮。

### 3.4 自定义老板键（`useBossKey.ts`）

- **4 套职业预设**：研发 / IT、产品 / 运营、财务 / 行政、通用文档 / 学生，外加「自定义截图」全屏替换模式。
- **动态标签页伪装**：触发时把 `document.title` 切换为配置的工作标题，退出时恢复原标题。
- **可选快捷键**：`Esc`（默认）/ `Alt + B` / `Ctrl + Shift + X`；在输入框/下拉框内聚焦时不误触发。
- **隐私红线**：表格/文档/标题/快捷键配置在登录后可同步到后端 `boss_configs`；**本地上传的工作截图（`imageDataUrl`）只存浏览器本地，后端入库前强制校验并剥离该字段**。

### 3.5 双模式数据适配层（`useGameStore.ts`）

组件只调用 `useGameStore()`，不直接操作 `localStorage` 或 HTTP 客户端：

- **游客态（未登录）**：收藏、最近游玩（最多 8 条）、主题、老板键配置全部读写 `localStorage`（统一前缀 `moyu_arcade_`）。
- **登录态**：读写后端 `/api/v1/me/**`，同时在本地保留镜像保证首屏无闪烁；用户首次登录时调用 `POST /api/v1/me/sync` 将本地收藏与历史一次性合并到云端。

## 4. 数据库表结构（PostgreSQL 16）

在 ContiNew Admin 现有数据库基础上新增以下业务表（`user_id` 关联框架用户表，不重复造账号体系）：

```sql
-- 1. 游戏目录表
CREATE TABLE moyu_games (
  id              BIGSERIAL PRIMARY KEY,
  slug            VARCHAR(64) NOT NULL UNIQUE,
  name            VARCHAR(100) NOT NULL,
  category        VARCHAR(32) NOT NULL,
  tags            JSONB NOT NULL DEFAULT '[]'::jsonb,
  description     VARCHAR(255) NOT NULL DEFAULT '',
  entry_url       VARCHAR(255) NOT NULL,
  cover_url       VARCHAR(255),
  orientation     VARCHAR(16) NOT NULL DEFAULT 'any',     -- portrait / landscape / any
  mobile_ready    BOOLEAN NOT NULL DEFAULT TRUE,
  players_mode    VARCHAR(32) NOT NULL DEFAULT '单人',
  author          VARCHAR(100) NOT NULL DEFAULT '',
  source_url      VARCHAR(255) NOT NULL,
  license         VARCHAR(64) NOT NULL DEFAULT '待确认',
  license_status  VARCHAR(24) NOT NULL DEFAULT 'pending', -- permissive / attribution / pending
  repo_stars      INT NOT NULL DEFAULT 0,
  repo_updated_at TIMESTAMPTZ,
  play_count      BIGINT NOT NULL DEFAULT 0,
  like_count      INT NOT NULL DEFAULT 0,
  status          VARCHAR(16) NOT NULL DEFAULT 'draft',   -- draft / published / hidden
  sort_order      INT NOT NULL DEFAULT 100,
  created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_moyu_games_pub ON moyu_games(status, category, sort_order);

-- 2. 用户收藏表
CREATE TABLE moyu_user_favorites (
  user_id     BIGINT NOT NULL,
  game_id     BIGINT NOT NULL REFERENCES moyu_games(id) ON DELETE CASCADE,
  created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  PRIMARY KEY (user_id, game_id)
);

-- 3. 最近游玩表
CREATE TABLE moyu_play_history (
  user_id        BIGINT NOT NULL,
  game_id        BIGINT NOT NULL REFERENCES moyu_games(id) ON DELETE CASCADE,
  last_played_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  PRIMARY KEY (user_id, game_id)
);

-- 4. 老板键云端文本配置（禁止存截图）
CREATE TABLE moyu_boss_configs (
  user_id     BIGINT PRIMARY KEY,
  config_json JSONB NOT NULL,
  updated_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- 5. 问题 / 版权移除反馈表
CREATE TABLE moyu_game_reports (
  id          BIGSERIAL PRIMARY KEY,
  game_id     BIGINT REFERENCES moyu_games(id) ON DELETE SET NULL,
  type        VARCHAR(24) NOT NULL, -- broken / copyright / mobile / other
  content     TEXT NOT NULL,
  contact     VARCHAR(128),
  status      VARCHAR(16) NOT NULL DEFAULT 'open',
  created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- 6. 开源小游戏投稿表
CREATE TABLE moyu_game_submissions (
  id          BIGSERIAL PRIMARY KEY,
  name        VARCHAR(100) NOT NULL,
  source_url  VARCHAR(255) NOT NULL,
  category    VARCHAR(32),
  license     VARCHAR(64),
  note        TEXT,
  user_id     BIGINT,
  status      VARCHAR(16) NOT NULL DEFAULT 'pending',
  created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- 7. 积分榜表（二期接入 postMessage 回调的游戏启用）
CREATE TABLE moyu_game_scores (
  id          BIGSERIAL PRIMARY KEY,
  game_id     BIGINT NOT NULL REFERENCES moyu_games(id) ON DELETE CASCADE,
  user_id     BIGINT NOT NULL,
  score       BIGINT NOT NULL,
  created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_moyu_scores_rank ON moyu_game_scores(game_id, score DESC);
```

## 5. Redis Key 设计与 REST API 清单

### 5.1 Redis Key 规范

| Key 模板 | 类型 | TTL / 策略 |
| --- | --- | --- |
| `moyu:catalog:published` | String (JSON) | 10 分钟；后台上下架或修改时主动删除实现秒级生效 |
| `moyu:stats:play:delta` | Hash (`slug -> count`) | 定时任务每 5 分钟批量 flush 回写 PostgreSQL `play_count` |
| `moyu:rank:hot` | ZSet (`slug`, playCount) | 10 分钟刷新，供“热门”排序 |
| `moyu:rl:{ip}:{route}` | String | 60 秒窗口，投稿、反馈、计数接口限流 |

### 5.2 核心接口

| 方法 | 路径 | 权限 | 说明 |
| --- | --- | --- | --- |
| `GET` | `/api/v1/games` | 公开 | 列表查询（`category`, `q`, `mobileReady`, `licenseStatus`, `sort`） |
| `GET` | `/api/v1/games/{slug}` | 公开 | 详情页与版权声明 |
| `POST` | `/api/v1/games/{slug}/play` | 公开（限流） | 游玩次数 +1（写入 Redis delta） |
| `POST` | `/api/v1/games/{slug}/like` | 公开（限流） | 点赞（按用户/IP 防重） |
| `POST` | `/api/v1/reports` | 公开（限流） | 提交白屏报错或版权下架请求 |
| `POST` | `/api/v1/submissions` | 公开/登录 | 投稿开源小游戏 |
| `GET/PUT/DELETE` | `/api/v1/me/favorites[/{slug}]` | 需登录 | 云端收藏管理 |
| `POST` | `/api/v1/me/sync` | 需登录 | 登录后一次性合并游客本地收藏与历史 |
| `GET/PUT` | `/api/v1/me/boss-config` | 需登录 | 同步老板键文本配置（服务端剥离 `imageDataUrl`） |
| `CRUD` | `/api/v1/admin/moyu/games/**` | Admin | ContiNew 后台管理：上下架、协议变更、手动刷新缓存 |

## 6. 部署与安全要点

### 6.1 Nginx 分流与缓存策略

```nginx
server {
    listen 80;
    server_name _;

    gzip on;
    gzip_types text/plain text/css application/javascript application/json image/svg+xml;

    # API 转发至 ContiNew Admin 后端
    location /api/ {
        proxy_pass http://backend:8000/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }

    # 静态资源长缓存
    location ~* \.(js|css|webp|png|jpg|svg|woff2)$ {
        root /var/www/moyu-arcade;
        expires 30d;
        add_header Cache-Control "public, immutable";
    }

    # HTML 入口不强缓存，确保更新与下架即时生效
    location ~* \.html$ {
        root /var/www/moyu-arcade;
        add_header Cache-Control "no-cache";
    }

    location / {
        root /var/www/moyu-arcade;
        try_files $uri $uri/ /index.html;
    }
}
```

### 6.2 安全与合规底线

- **快速下架通道**：后台改 `status = 'hidden'` 并删除 `moyu:catalog:published` 缓存，无需重新构建前端即可秒级下线。
- **输入安全**：`source_url` 仅允许 `https://`；`boss_configs` 入库前剥离 HTML 标签与 `imageDataUrl`，前端展示一律转义防 XSS。
- **防刷**：`play` / `like` / `reports` / `submissions` 全部复用 ContiNew Admin 内置限流注解（基于 Redis）。
- **国内运营边界**：前期不开放斗地主/麻将等联网棋牌对战及任何充值入口；所有公开游戏均在详情页保留原作者与 `LICENSE` 声明。

## 7. 分阶段落地路线与验收标准

| 阶段 | 核心任务 | 验收标准 |
| --- | --- | --- |
| **Phase 1：前台大厅上线** | 基于 `vitesse-nuxt` 搭建 `frontend/`，迁移定稿 UI、10 套 SVG 封面、筛选、自定义老板键；接入 `lifeRestart` 与 `itlwei/Chess` 2 款真实构建产物 | 大厅与 `/games/[slug]` 静态预渲染成功，2 款游戏在 `iframe` 内桌面与手机端均可完整游玩，按老板键可正常切换与恢复 |
| **Phase 2：批量接游戏 + SEO** | 完善 `sources.json`、`sync-games.mjs`、`build-subgames.sh`，补齐 `handle`、`react-tetris`、`vue-xiuxiangame`；启用 `@nuxtjs/seo` 与 PWA | 5 款协议清晰游戏上线，生成 `sitemap.xml` / `robots.txt`，无控制台 404/白屏报错 |
| **Phase 3：接入后端与运营后台** | 拉起 ContiNew Admin + PostgreSQL + Redis，落地 `01_moyu_schema.sql` 与 `continew-module-moyu`，前端 `useGameStore` 切换对接 API | 后台可一键上下架游戏并在前台秒级生效；游客收藏在登录后成功合并同步；老板键文本可跨设备同步且不上传截图 |
| **Phase 4：增长与扩展** | 上线投稿/报错反馈表单、热门榜（Redis ZSet）、游戏进度/高分回调 `postMessage` SDK | 投稿与报错可在后台闭环处理；单游戏高分榜实时更新 |
