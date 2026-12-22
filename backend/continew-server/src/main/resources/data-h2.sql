INSERT INTO moyu_games (
  slug, name, category, description, entry_url, orientation, mobile_ready,
  players_mode, author, source_url, license, license_status, status, sort_order
)
SELECT 'life-restart', '人生重开模拟器', '文字模拟', '抽天赋、配属性，看看这辈子能活出什么离谱又真实的故事。', '/play/life-restart/index.html', 'portrait', TRUE, '单人', 'VickScarlet', 'https://github.com/VickScarlet/lifeRestart', 'MIT', 'permissive', 'published', 10
WHERE NOT EXISTS (SELECT 1 FROM moyu_games WHERE slug = 'life-restart');

INSERT INTO moyu_games (
  slug, name, category, description, entry_url, orientation, mobile_ready,
  players_mode, author, source_url, license, license_status, status, sort_order
)
SELECT 'handle', '汉兜（Handle）', '成语益智', '按拼音、声调和偏旁猜四字成语，适合每天摸鱼来一局。', '/play/handle/index.html', 'portrait', TRUE, '单人', 'antfu', 'https://github.com/antfu/handle', 'MIT', 'permissive', 'published', 20
WHERE NOT EXISTS (SELECT 1 FROM moyu_games WHERE slug = 'handle');

INSERT INTO moyu_games (
  slug, name, category, description, entry_url, orientation, mobile_ready,
  players_mode, author, source_url, license, license_status, status, sort_order
)
SELECT 'chinese-chess', '中国象棋 H5', '传统棋牌', '纯原生 JS 驱动的象棋 AI 对战，零依赖，开局不用等后端。', '/play/chinese-chess/index.html', 'portrait', TRUE, '单人', 'itlwei', 'https://github.com/itlwei/chess', 'MIT', 'permissive', 'published', 30
WHERE NOT EXISTS (SELECT 1 FROM moyu_games WHERE slug = 'chinese-chess');

INSERT INTO moyu_games (
  slug, name, category, description, entry_url, orientation, mobile_ready,
  players_mode, author, source_url, license, license_status, status, sort_order
)
SELECT 'react-tetris', '俄罗斯方块', '怀旧街机', '经典掌机手感还原，支持键盘方向键和手机触控操作。', '/play/react-tetris/index.html', 'portrait', TRUE, '单人', 'chvin', 'https://github.com/chvin/react-tetris', 'Apache-2.0', 'permissive', 'published', 40
WHERE NOT EXISTS (SELECT 1 FROM moyu_games WHERE slug = 'react-tetris');

INSERT INTO moyu_games (
  slug, name, category, description, entry_url, orientation, mobile_ready,
  players_mode, author, source_url, license, license_status, status, sort_order
)
SELECT 'vue-xiuxiangame', '我的文字修仙全靠刷', '文字模拟', '互动式文字修仙挂机游戏，攒修为、刷境界、渡雷劫。', '/play/vue-xiuxiangame/index.html', 'portrait', TRUE, '单人', 'setube', 'https://github.com/setube/vue-xiuxiangame', '自定义(须署名)', 'attribution', 'published', 50
WHERE NOT EXISTS (SELECT 1 FROM moyu_games WHERE slug = 'vue-xiuxiangame');

INSERT INTO moyu_games (slug, name, category, description, entry_url, orientation, mobile_ready, players_mode, author, source_url, license, license_status, status, sort_order, tags)
SELECT '2048', '2048', '消除合成', '滑动合并相同数字，挑战 2048。', '/play/2048/index.html', 'portrait', TRUE, '单人', 'Gabriele Cirulli', 'https://github.com/gabrielecirulli/2048', 'MIT', 'permissive', 'published', 110, '["数字合成","经典"]'
WHERE NOT EXISTS (SELECT 1 FROM moyu_games WHERE slug = '2048');

INSERT INTO moyu_games (slug, name, category, description, entry_url, orientation, mobile_ready, players_mode, author, source_url, license, license_status, status, sort_order, tags)
SELECT 'neon-snake', '霓虹贪吃蛇', '怀旧街机', '三种节奏，吞噬能量并不断增长。', '/play/neon-snake/index.html', 'any', TRUE, '单人', 'Neon Snake contributors', 'https://github.com/wuli0812/neon-snake', 'MIT', 'permissive', 'published', 120, '["街机","贪吃蛇"]'
WHERE NOT EXISTS (SELECT 1 FROM moyu_games WHERE slug = 'neon-snake');

INSERT INTO moyu_games (slug, name, category, description, entry_url, orientation, mobile_ready, players_mode, author, source_url, license, license_status, status, sort_order, tags)
SELECT 'sokoban', '推箱子', '逻辑益智', '把箱子推到目标位置，支持撤销和中文界面。', '/play/sokoban/index.html', 'any', TRUE, '单人', 'DoctorLai', 'https://github.com/DoctorLai/sokoban-web', 'MIT', 'permissive', 'published', 130, '["关卡","推理"]'
WHERE NOT EXISTS (SELECT 1 FROM moyu_games WHERE slug = 'sokoban');

INSERT INTO moyu_games (slug, name, category, description, entry_url, orientation, mobile_ready, players_mode, author, source_url, license, license_status, status, sort_order, tags)
SELECT 'sudoku', '数独', '逻辑益智', '在每行、列和宫格中填入不重复的数字。', '/play/sudoku/index.html', 'landscape', FALSE, '单人', 'Simon Tatham', 'https://www.chiark.greenend.org.uk/~sgtatham/puzzles/', 'MIT', 'permissive', 'published', 140, '["数独","填格"]'
WHERE NOT EXISTS (SELECT 1 FROM moyu_games WHERE slug = 'sudoku');

INSERT INTO moyu_games (slug, name, category, description, entry_url, orientation, mobile_ready, players_mode, author, source_url, license, license_status, status, sort_order, tags)
SELECT 'minesweeper', '扫雷', '逻辑益智', '由数字提示推断雷的位置，挑战无猜局。', '/play/minesweeper/index.html', 'any', FALSE, '单人', 'Simon Tatham', 'https://www.chiark.greenend.org.uk/~sgtatham/puzzles/', 'MIT', 'permissive', 'published', 150, '["扫雷","经典"]'
WHERE NOT EXISTS (SELECT 1 FROM moyu_games WHERE slug = 'minesweeper');

INSERT INTO moyu_games (slug, name, category, description, entry_url, orientation, mobile_ready, players_mode, author, source_url, license, license_status, status, sort_order, tags)
SELECT 'nonogram', '数织', '逻辑益智', '根据行列数字填格，还原图案。', '/play/nonogram/index.html', 'landscape', FALSE, '单人', 'Simon Tatham', 'https://www.chiark.greenend.org.uk/~sgtatham/puzzles/', 'MIT', 'permissive', 'published', 160, '["数织","图形推理"]'
WHERE NOT EXISTS (SELECT 1 FROM moyu_games WHERE slug = 'nonogram');

INSERT INTO moyu_games (slug, name, category, description, entry_url, orientation, mobile_ready, players_mode, author, source_url, license, license_status, status, sort_order, tags)
SELECT 'froggit', '青蛙过河', '怀旧街机', '控制青蛙跨越道路与河流。', '/play/froggit/index.html', 'landscape', FALSE, '单人', 'Frank Force', 'https://github.com/KilledByAPixel/LittleJSArcade/blob/main/games/froggit.html', 'MIT', 'permissive', 'published', 170, '["反应","闯关"]'
WHERE NOT EXISTS (SELECT 1 FROM moyu_games WHERE slug = 'froggit');

INSERT INTO moyu_games (slug, name, category, description, entry_url, orientation, mobile_ready, players_mode, author, source_url, license, license_status, status, sort_order, tags)
SELECT 'freecell', '空当接龙', '传统棋牌', '运用空闲单元整理纸牌，完成四个花色。', '/play/freecell/index.html', 'landscape', FALSE, '单人', 'Frank Force', 'https://github.com/KilledByAPixel/LittleJSArcade/blob/main/games/freecell.html', 'MIT', 'permissive', 'published', 180, '["纸牌","单人"]'
WHERE NOT EXISTS (SELECT 1 FROM moyu_games WHERE slug = 'freecell');

INSERT INTO moyu_games (slug, name, category, description, entry_url, orientation, mobile_ready, players_mode, author, source_url, license, license_status, status, sort_order, tags)
SELECT 'robo-rescue', '机器人大救援', '怀旧街机', '操控机器人探索并完成救援任务。', '/play/robo-rescue/index.html', 'landscape', FALSE, '单人', 'Frank Force', 'https://github.com/KilledByAPixel/LittleJSArcade/blob/main/games/roboRescue.html', 'MIT', 'permissive', 'published', 190, '["动作","闯关"]'
WHERE NOT EXISTS (SELECT 1 FROM moyu_games WHERE slug = 'robo-rescue');

INSERT INTO moyu_games (slug, name, category, description, entry_url, orientation, mobile_ready, players_mode, author, source_url, license, license_status, status, sort_order, tags)
SELECT 'checkers', '西洋跳棋', '传统棋牌', '在棋盘上移动和跳吃棋子，支持人机和同屏对战。', '/play/checkers/index.html', 'any', FALSE, '人机/双人同屏', 'Frank Force', 'https://github.com/KilledByAPixel/LittleJSArcade/blob/main/games/checkers.html', 'MIT', 'permissive', 'published', 200, '["棋盘","人机对战"]'
WHERE NOT EXISTS (SELECT 1 FROM moyu_games WHERE slug = 'checkers');
