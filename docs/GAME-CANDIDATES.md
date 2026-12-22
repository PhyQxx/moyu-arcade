# 摸鱼小栈 · 开源游戏候选资源库

调研日期：2026-12-22

本表为**待评审候选**，不是已上线游戏。已核对公开上游说明、许可证标识和网页入口；尚未克隆、构建或完成实际移动端/沙箱验收。接入前必须检查游戏自身及第三方美术、音频、字体、题库和关卡数据各自许可。

## 1. 与现有目录去重

`scripts/sources.json` 已有 10 条：
- 已发布/已审核方向：人生重开模拟器、汉兜、中国象棋 H5、俄罗斯方块、我的文字修仙全靠刷。
- 待许可审核：五子棋 AI、鱼了个鱼、合成大西瓜、中国象棋进阶版、多人在线斗地主。

这 10 条不计入新增候选。优先补齐消除合成、怀旧街机、逻辑益智、纸牌、棋类的缺口；不以同玩法换皮充数。

## 2. 推荐资源库

| 资源 | 规模与许可 | 策略 |
| --- | --- | --- |
| [LittleJS Arcade](https://github.com/KilledByAPixel/LittleJSArcade) / [试玩大厅](https://killedbyapixel.github.io/LittleJSArcade/) | 50+ 小游戏（上游 LittleJS README），单文件；代码及绝大部分自有素材 MIT，Twemoji 字体 CC BY 4.0 | 首选批量来源；选不同玩法、补中文说明，保留字体署名。单文件静态发布最适配当前框架 |
| [Simon Tatham's Portable Puzzle Collection](https://www.chiark.greenend.org.uk/~sgtatham/puzzles/) / [原始源码](https://git.tartarus.org/simon/puzzles.git) | 40 个逻辑谜题（官方列表），MIT；网页版本 JS + WebAssembly | 挑选数独、扫雷、数织、搭桥、管道连通等独立游戏；统一构建/复用公共资源。注意 WASM MIME 和移动端操作 |
| [wavde/games](https://github.com/wavde/games) / [试玩](https://wavde.github.io/games/) | 44 款，MIT，原生 HTML/CSS/JS、免构建 | 补齐纸牌/益智/棋盘等类别；审计共享模块、存档键与可选 WebRTC 连接，去掉重复玩法 |
| [skymoon173/mini-game-collection](https://github.com/skymoon173/mini-game-collection) | README 列约 21 个网页版游戏与互动实验，MIT（第三方录音组件另有许可） | 可作为中文街机候选来源；只选独立可玩游戏，不选录音、外部工具和重复项目 |
| [prateek121/90s-games](https://github.com/prateek121/90s-games) | 声称 114 款 Canvas 单文件游戏，仓库 MIT | 扩充候选池，不能把合集数量当作已可上线数量。逐款确认素材权利和玩法质量 |

数量有大量重叠，不应简单相加。

## 3. 首批建议试接 20 款（不与现有 10 条重复）

| 优先级 | 游戏 | 分类 | 上游源码或所属合集 | 初步许可/接入提示 |
| --- | --- | --- | --- | --- |
| P0 | 2048 | 消除合成 | [gabrielecirulli/2048](https://github.com/gabrielecirulli/2048) | MIT；静态文件，中文文案/触摸适配；确认字体许可 |
| P0 | 霓虹贪吃蛇 | 怀旧街机 | [wuli0812/neon-snake](https://github.com/wuli0812/neon-snake) | MIT；项目声明原生轻量、响应式和滑动控制 |
| P0 | 推箱子 | 成语益智之外的逻辑益智 | [DoctorLai/sokoban-web](https://github.com/DoctorLai/sokoban-web) | MIT；TS/Vite；审计关卡数据来源后相对路径构建 |
| P0 | 数独（Solo） | 逻辑益智 | [Simon Tatham](https://www.chiark.greenend.org.uk/~sgtatham/puzzles/) | MIT；JS/WASM，难度生成 |
| P0 | 扫雷（Mines） | 逻辑益智 | [Simon Tatham](https://www.chiark.greenend.org.uk/~sgtatham/puzzles/) | MIT；检查移动端长按标旗 |
| P0 | 数织（Pattern） | 逻辑益智 | [Simon Tatham](https://www.chiark.greenend.org.uk/~sgtatham/puzzles/) | MIT；不同于数独的填格玩法 |
| P0 | 单人台球（Pool） | 体育休闲 | [LittleJS 源码](https://github.com/KilledByAPixel/LittleJSArcade) / [试玩](https://killedbyapixel.github.io/LittleJSArcade/games/pool.html) | MIT；单文件，移动端与鼠标均需验收 |
| P0 | 青蛙过河（Froggit） | 怀旧街机 | [LittleJS](https://github.com/KilledByAPixel/LittleJSArcade) / [试玩](https://killedbyapixel.github.io/LittleJSArcade/games/froggit.html) | MIT；短局，检查暂停和触控 |
| P0 | 空当接龙（FreeCell） | 传统棋牌/纸牌 | [LittleJS](https://github.com/KilledByAPixel/LittleJSArcade) / [试玩](https://killedbyapixel.github.io/LittleJSArcade/games/freecell.html) | MIT；检查牌面素材、拖放和存档 |
| P0 | 机器人大救援（Robo Rescue） | 动作闯关 | [LittleJS](https://github.com/KilledByAPixel/LittleJSArcade) / [试玩](https://killedbyapixel.github.io/LittleJSArcade/games/roboRescue.html) | MIT；官方推荐作品，逐款核验键鼠/触屏 |
| P1 | 中国飞行棋 | 传统棋牌 | [netmanfisher/chinese-ludo](https://github.com/netmanfisher/chinese-ludo) | MIT；纯前端同屏 2–4 人，核查棋盘和骰子图片许可 |
| P1 | 麻将消消乐（Mah） | 消除合成 | [ffalt/mah](https://github.com/ffalt/mah) / [试玩](https://ffalt.github.io/mah/) | MIT；上游有中文、多种布局和触屏；Angular 构建并逐项保留 artwork/font/sound 许可 |
| P1 | 西洋跳棋（Checkers） | 传统棋牌 | [LittleJS](https://github.com/KilledByAPixel/LittleJSArcade) / [试玩](https://killedbyapixel.github.io/LittleJSArcade/games/checkers.html) | MIT；检查对战模式 |
| P1 | 表情生存（Emoji Survivors） | 动作生存 | [LittleJS](https://github.com/KilledByAPixel/LittleJSArcade) / [试玩](https://killedbyapixel.github.io/LittleJSArcade/games/emojiSurvivors.html) | MIT + Twemoji CC BY 4.0（如使用该字体），建议加入来源说明 |
| P1 | 搭桥（Bridges） | 逻辑益智 | [Simon Tatham](https://www.chiark.greenend.org.uk/~sgtatham/puzzles/) | MIT；连通数字岛屿 |
| P1 | 管道连通（Net） | 逻辑益智 | [Simon Tatham](https://www.chiark.greenend.org.uk/~sgtatham/puzzles/) | MIT；旋转管道连接所有节点 |
| P1 | 塔防（Inert） | 策略塔防 | [CorentinTh/inert](https://github.com/CorentinTh/inert) | MIT；原生 TS，需验证关卡与构建 |
| P1 | 信任的进化 | 模拟/轻教育 | [ncase/trust](https://github.com/ncase/trust) / [作者关联简中版](https://sekai.co/trust/) | 原项目 CC0-1.0；中文翻译和第三方素材分别核验 |
| P1 | 小黑屋（A Dark Room） | 文字模拟/冒险 | [doublespeakgames/adarkroom](https://github.com/doublespeakgames/adarkroom) | MPL-2.0；已有简中；独立保留受许可文件的源码和声明，音频/移动端适配需测试 |
| P2 | 千世书 | 文字模拟 | [rockbenben/thousand-lives](https://github.com/rockbenben/thousand-lives) | 代码 MIT、字体 OFL；有离线剧本模式。仅接离线模式，禁用外发模型/第三方代理及 API Key 输入，再审查插画许可 |

P0 是建议先试接的 10 款，不代表已验收。P1/P2 可按质量和复杂度择优。

## 4. 注意的非宽松许可和版权风险

- [Hextris](https://github.com/Hextris/hextris) 官方当前说明 GPL v3 或更高版本；[SpaceHuggers](https://github.com/KilledByAPixel/SpaceHuggers) GPL-3.0。可以作为后续独立审查候选，不能标成 MIT；公开对应源码与许可，勿直接并入平台私有代码。
- [PaperGames](https://github.com/YourChaosChris/PaperGames) 虽然 GitHub 列出 MIT 文件，最新 README 已清楚声明主仓库使用 PolyForm Noncommercial 1.0.0；此前截至 v253 的旧版本才是 MIT。不要用于可能有广告或收费的现版平台；若选择旧版，先固定准确标签并验证当时授权及素材。
- 看到 MIT 的第三方 IP 仿作（例如宝可梦、植物大战僵尸、商业游戏美术/音乐）也不能因此认定其资产可重新发布。
- 其他候选仓库未提供 LICENSE、仅写“学习交流”或只提供试玩链接时，默认待审核，不直接上线。

## 5. 接入验收标准（沿用现有架构）

1. 固定上游 commit/tag，记录仓库、作者、许可证与 notices；第三方素材及数据逐项核对。无明确再分发许可以替换素材或暂缓处理。
2. 为每款取独立 slug，在 `scripts/sources.json` 初始记录为 `draft` / `licenseStatus: pending`。经许可核验后再改相应状态；合集需要支持子路径与固定版本，而不是误当成多个完全独立仓库。
3. 通过现有 `scripts/build-subgames.sh` 扩展构建，有效产物放 `frontend/public/play/<slug>/index.html`；纯静态使用复制与正确相对路径，Vite 配置 base；WASM/字体共享资源须维护独立许可。
4. 在隔离本地预览环境验证移动端/键鼠操作、完整一局、暂停与老板键、退出静音、存档隔离、无外部跟踪/广告/未授权请求；不放宽宿主沙箱权限。
5. 只有许可、构建、真实交互都通过才改 published，补实拍小图和双语/中文简介。不要只依据仓库 Star 数、试玩页存在或 AI 声明就发布。

本次仅资源调研；没有修改游戏清单、构建脚本、数据库、生产环境或推送。


## 首批接入记录

已在本地准备10款：2048、霓虹贪吃蛇、推箱子、数独、扫雷、数织、青蛙过河、空当接龙、机器人大救援、西洋跳棋。台球由于 Box2D 额外许可证文件未成功核实暂缓。各来源、固定版本和许可证收录于 vendor/reviewed-games/<slug>/，SHA-256 清单固定审核产物。推箱子禁用了统计/广告；2048 去除未核实字体和图标。桌面及移动视口基本加载无错误，但除 2048、贪吃蛇、推箱子以外暂不标记为手机友好。其余候选不变。
