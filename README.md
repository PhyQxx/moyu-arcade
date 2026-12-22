<div align="center">

<img src="frontend/public/icon.svg" width="96" alt="MoyuArcade icon" />

# MoyuArcade (摸鱼小栈)

An open-source web mini-game hub for Chinese players — no install needed, click to play, mobile-friendly, transparent licensing

[English](README.md) | 简体中文

![Vue 3](https://img.shields.io/badge/Vue-3.5-4FC08D?logo=vuedotjs&logoColor=white)
![Nuxt](https://img.shields.io/badge/Nuxt-4.7-00DC82)
![TypeScript](https://img.shields.io/badge/TypeScript-5.x-3178C6?logo=typescript&logoColor=white)
![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5-6DB33F?logo=springboot&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-4169E1?logo=postgresql&logoColor=white)
![Redis](https://img.shields.io/badge/Redis-7-DC382D?logo=redis&logoColor=white)
![Docker Compose](https://img.shields.io/badge/Docker%20Compose-configured-2496ED?logo=docker&logoColor=white)

[Feature Manual](docs/FEATURES.md) · [Deployment Guide](docs/SETUP.md) · Live: [https://moyu.pnkx.top:8](https://moyu.pnkx.top:8)

![MoyuArcade lobby screenshot](docs/screenshots/workspace.png)

</div>

## Overview

MoyuArcade collects a curated set of properly licensed open-source web games into a single lobby: guests can filter, search and start playing without an account; signed-in users get cloud sync for favorites and recently played; and the "boss key" instantly disguises the whole page as a work document while muting the game. The front end is a Nuxt 4 SSG static site (SEO + PWA), backed by a Spring Boot 3 API for catalog / member / feedback / stats, running in production on a home NAS deployed via Docker Compose and Jpom.

Completed milestones: Phase 1 (front-end lobby + real sub-games), Phase 2 (batch sub-game builds + SEO + PWA + submit/about pages), Phase 3 (backend auth + guest-merge cloud sync + boss-key privacy + admin console).

## Highlights

- **Instant play**: 15 open-source games wired in as sandboxed builds under `/play/<slug>/` — click a card and play, nothing to install.
- **Easy discovery**: category/tag filters, keyword search, one-click random game, detail pages with upstream repo and license info.
- **Favorites & recently played**: work locally for guests; cloud sync with local-record merging for signed-in users.
- **Boss key**: hotkeys such as `Esc` trigger a disguise page (spreadsheet / document / image) and mute the game; custom presets and work screenshots supported (screenshots stay in browser localStorage, never uploaded).
- **Light & dark themes**: warm paper-and-ink palette with vermilion accents, follows the system and can be toggled manually.
- **Mobile friendly**: responsive H5 layout, installable as a PWA.
- **Submission & feedback**: propose open-source games, report broken links / copyright / mobile issues.
- **Admin console**: `/admin` for game visibility toggles, submission and feedback triage (backend API implemented).

> Known limitation: due to a `resolveApiBase()` defect in the front end, the browser-side login / cloud-sync / admin entries are currently unreachable; the backend APIs themselves work (see [Feature Manual §8.2](docs/FEATURES.md#82-后端已实现但当前版本前端在真实浏览器中不可达已知缺陷), in Chinese).

## Included Games

| Game | Category | License | Upstream |
| --- | --- | --- | --- |
| 人生重开模拟器 (Life Restart) | Text simulation | MIT | `VickScarlet/lifeRestart` |
| 汉兜 (Handle) | Idiom puzzle | MIT | `antfu/handle` |
| 中国象棋 H5 (Chinese Chess) | Board game | MIT | `itlwei/chess` |
| 俄罗斯方块 (Tetris) | Retro arcade | Apache-2.0 | `chvin/react-tetris` |
| 我的文字修仙全靠刷 (Xianxia idle) | Text simulation | Custom (attribution required) | `setube/vue-xiuxiangame` |

**Batch 2:** 2048, Neon Snake, Sokoban, Sudoku, Minesweeper, Nonogram, Froggit, FreeCell, Robo Rescue, Checkers (MIT). See [upstream sources and integration notes](docs/GAME-CANDIDATES.md). Earlier screenshots remain representative of the initial release.

## Screenshots & Docs

| | |
| --- | --- |
| ![Game detail page](docs/screenshots/game-detail-tetris.png) | ![Game player](docs/screenshots/play-modal-life-restart.png) |
| ![Boss key disguise](docs/screenshots/boss-overlay.png) | ![Mobile lobby](docs/screenshots/mobile-hall.png) |

- **[docs/FEATURES.md](docs/FEATURES.md)** — detailed Chinese feature manual (illustrated), organized by user goals: instant play, discovery, favorites, boss key, mobile/PWA, submission & feedback, sign-in & cloud sync, admin console; includes appendices for the REST API, localStorage keys, rate limits and known issues.
- **[docs/SETUP.md](docs/SETUP.md)** — full deployment and acceptance guide (environment variables, two backend startup modes, Docker Compose production topology, NAS · Jpom auto-deploy, privacy & security invariants), in Chinese.

## Tech Stack

| Layer | Technology |
| --- | --- |
| Front end | Nuxt 4.7 / Vue 3.5 / TypeScript, SSG + SEO (@nuxtjs/seo) + PWA (@vite-pwa/nuxt), Vitest unit tests |
| Back end | Java 21 / Spring Boot 3.5 / MyBatis-Plus / Sa-Token, dual profiles: H2 (dev) and PostgreSQL 16 + Redis 7 (prod) |
| Sub-games | Upstream open-source repos built locally into sandboxed artifacts, managed by `scripts/build-subgames.sh` |
| Deployment | Docker Compose (Nginx as the only entrypoint, bound to `127.0.0.1`), GitHub Actions + Jpom auto build & deploy |

Full repository layout: [docs/SETUP.md](docs/SETUP.md#目录结构).

## Run from Source

```bash
# 1) Front end
cd frontend
pnpm install --registry=https://registry.npmmirror.com
../scripts/build-subgames.sh   # required once: sub-game artifacts are not committed
pnpm dev                       # http://localhost:3000, static guest mode

# 2) Back end (optional, in-memory H2, zero external dependencies)
MOYU_ADMIN_USERNAME=admin MOYU_ADMIN_PASSWORD=<a-strong-password> \
  mvn -f backend/pom.xml -s backend/.mvn/settings.xml -pl continew-server spring-boot:run

# 3) Tests
pnpm test && pnpm typecheck    # front end
mvn -f backend/pom.xml -s backend/.mvn/settings.xml test
```

Full stack via Docker Compose (PostgreSQL 16 + Redis 7 + backend + Nginx front end):

```bash
cp .env.example .env   # fill in POSTGRES_PASSWORD and other credentials
docker compose up -d --build
```

See [docs/SETUP.md](docs/SETUP.md#快速开始) for the environment variable list, API-integrated dev mode, production topology and the acceptance checklist.

## License & Copyright

- This repository ships without a LICENSE file; please confirm with the maintainers before reusing platform code or docs.
- Each included game comes from its upstream open-source project under the license listed above (MIT / Apache-2.0 / custom attribution-required); game copyrights remain with the upstream authors.
