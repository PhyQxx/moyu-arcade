<div align="center">

<img src="frontend/public/icon.svg" width="96" alt="摸鱼小栈图标" />

# 摸鱼小栈（MoyuArcade）

面向国内玩家的开源网页小游戏汇总平台——免安装、即点即玩、移动端友好、协议透明

[English](README.md) | 简体中文

![Vue 3](https://img.shields.io/badge/Vue-3.5-4FC08D?logo=vuedotjs&logoColor=white)
![Nuxt](https://img.shields.io/badge/Nuxt-4.7-00DC82)
![TypeScript](https://img.shields.io/badge/TypeScript-5.x-3178C6?logo=typescript&logoColor=white)
![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5-6DB33F?logo=springboot&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-4169E1?logo=postgresql&logoColor=white)
![Redis](https://img.shields.io/badge/Redis-7-DC382D?logo=redis&logoColor=white)
![Docker Compose](https://img.shields.io/badge/Docker%20Compose-%E5%B7%B2%E9%85%8D%E7%BD%AE-2496ED?logo=docker&logoColor=white)

[功能手册](docs/FEATURES.md) · [部署与验收](docs/SETUP.md) · 线上入口：[https://moyu.pnkx.top:8](https://moyu.pnkx.top:8)

![摸鱼小栈大厅实机截图](docs/screenshots/workspace.png)

</div>

## 项目概览

摸鱼小栈把一批协议清晰的开源网页小游戏集中到一个统一的大厅里：游客无需注册即可筛选、搜索并直接开玩；登录用户可云同步收藏与最近游玩记录；「老板键」一键把整个页面伪装成工作界面并静音游戏。前台为 Nuxt 4 SSG 静态站点（含 SEO 与 PWA），后端为 Spring Boot 3 提供的目录 / 会员 / 反馈 / 统计 API，生产环境运行于家庭 NAS，通过 Docker Compose 与 Jpom 自动发版。

当前已完成 Phase 1（前台大厅 + 真实子游戏接入）、Phase 2（批量子游戏构建 + SEO + PWA + 投稿/关于页）、Phase 3（后端鉴权 + 游客合并云同步 + 老板键隐私脱敏 + 运营管理台）。

## 功能亮点

- **开箱即玩**：15 款开源游戏以独立沙箱产物接入 `/play/<slug>/`，点击卡片即开，无需安装。
- **找游戏不难**：分类/标签筛选、关键词搜索、随机开一局，详情页带上游仓库与协议说明。
- **收藏与最近游玩**：游客本地可用，登录后云端同步并自动合并本地记录。
- **老板键**：`Esc` 等快捷键触发伪装页面（表格 / 文档 / 图片）并静音游戏，支持自定义预设与工作截图（截图仅存浏览器本地，不上传）。
- **亮暗主题**：暖纸墨色 + 朱砂红 Design Tokens，跟随系统并可手动切换。
- **移动端友好**：响应式 H5 布局，支持添加到主屏幕（PWA）。
- **投稿与反馈**：开源游戏投稿、坏链/版权/移动端问题反馈入口。
- **运营管理台**：`/admin` 支持游戏上下架、投稿与反馈处理（后端 API 已实现）。

> 已知限制：因前端 `resolveApiBase()` 缺陷，浏览器侧登录 / 云同步 / 管理台入口当前不可达；后端 API 本身可用（详见[功能手册 8.2](docs/FEATURES.md#82-后端已实现但当前版本前端在真实浏览器中不可达已知缺陷)）。

## 已接入游戏

| 游戏 | 分类 | 开源协议 | 上游仓库 |
| --- | --- | --- | --- |
| 人生重开模拟器 | 文字模拟 | MIT | `VickScarlet/lifeRestart` |
| 汉兜（Handle） | 成语益智 | MIT | `antfu/handle` |
| 中国象棋 H5 | 传统棋牌 | MIT | `itlwei/chess` |
| 俄罗斯方块 | 怀旧街机 | Apache-2.0 | `chvin/react-tetris` |
| 我的文字修仙全靠刷 | 文字模拟 | 自定义（须署名） | `setube/vue-xiuxiangame` |
| 2048 | 消除合成 | MIT | `gabrielecirulli/2048` |
| 霓虹贪吃蛇 | 怀旧街机 | MIT | `wuli0812/neon-snake` |
| 推箱子 | 逻辑益智 | MIT | `DoctorLai/sokoban-web` |
| 数独 / 扫雷 / 数织 | 逻辑益智 | MIT | Simon Tatham’s Puzzles |
| 青蛙过河 / 空当接龙 / 机器人大救援 / 西洋跳棋 | 街机 / 棋牌 | MIT | `KilledByAPixel/LittleJSArcade` |

第二批游戏的固定版本及许可见 [候选资源与接入记录](docs/GAME-CANDIDATES.md)。下方截图保留初版实拍样式。

## 截图与文档

| | |
| --- | --- |
| ![游戏详情页](docs/screenshots/game-detail-tetris.png) | ![游戏播放器](docs/screenshots/play-modal-life-restart.png) |
| ![老板键伪装页](docs/screenshots/boss-overlay.png) | ![移动端大厅](docs/screenshots/mobile-hall.png) |

- **[docs/FEATURES.md](docs/FEATURES.md)**：详细中文图文功能手册，按「打开即玩 / 找游戏 / 收藏 / 老板键 / 移动端 / 投稿反馈 / 登录云同步 / 管理台」等使用场景组织，含 REST API、localStorage 键、限流与已知问题附录。
- **[docs/SETUP.md](docs/SETUP.md)**：完整部署与验收说明（环境变量、后端两种启动方式、Docker Compose 生产拓扑、NAS · Jpom 自动发版、隐私与安全红线）。

## 技术栈

| 层 | 技术 |
| --- | --- |
| 前台 | Nuxt 4.7 / Vue 3.5 / TypeScript，SSG + SEO（@nuxtjs/seo）+ PWA（@vite-pwa/nuxt），Vitest 单测 |
| 后端 | Java 21 / Spring Boot 3.5 / MyBatis-Plus / Sa-Token，H2（开发）与 PostgreSQL 16 + Redis 7（生产）双 profile |
| 子游戏 | 拉取上游开源仓库本地构建为沙箱产物，`scripts/build-subgames.sh` 统一管理 |
| 部署 | Docker Compose（Nginx 唯一入口，仅绑定 `127.0.0.1`）、GitHub Actions + Jpom 自动构建发版 |

完整目录结构见 [docs/SETUP.md](docs/SETUP.md#目录结构)。

## 从源码运行

```bash
# 1) 前端
cd frontend
pnpm install --registry=https://registry.npmmirror.com
../scripts/build-subgames.sh   # 首次需要：子游戏产物不入库
pnpm dev                       # http://localhost:3000，纯静态游客模式

# 2) 后端（可选，H2 内存库，零外部依赖）
MOYU_ADMIN_USERNAME=admin MOYU_ADMIN_PASSWORD=<你的强密码> \
  mvn -f backend/pom.xml -s backend/.mvn/settings.xml -pl continew-server spring-boot:run

# 3) 测试
pnpm test && pnpm typecheck    # 前端
mvn -f backend/pom.xml -s backend/.mvn/settings.xml test
```

Docker Compose 一键起全套（PostgreSQL 16 + Redis 7 + backend + Nginx 前台）：

```bash
cp .env.example .env   # 填写 POSTGRES_PASSWORD 等敏感凭据
docker compose up -d --build
```

环境变量清单、联调模式、生产拓扑与验收清单详见 [docs/SETUP.md](docs/SETUP.md#快速开始)。

## 许可与版权

- 本仓库未附带 LICENSE 文件；如需复用平台代码与文档，请先与仓库维护者确认。
- 所接入子游戏来自上游开源项目，协议如上表（MIT / Apache-2.0 / 自定义须署名），各游戏版权归上游作者所有。
