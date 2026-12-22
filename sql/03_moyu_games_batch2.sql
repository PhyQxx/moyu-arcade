BEGIN;

-- 第二批审核后的独立小游戏；仅新增，不覆盖现有运营配置。
INSERT INTO moyu_games (slug, name, category, description, entry_url, orientation, mobile_ready, players_mode, author, source_url, license, license_status, status, sort_order, tags) VALUES
  ('2048', '2048', '消除合成', '滑动合并相同数字，挑战 2048。', '/play/2048/index.html', 'portrait', TRUE, '单人', 'Gabriele Cirulli', 'https://github.com/gabrielecirulli/2048', 'MIT', 'permissive', 'published', 110, '["数字合成","经典"]'::jsonb),
  ('neon-snake', '霓虹贪吃蛇', '怀旧街机', '三种节奏，吞噬能量并不断增长。', '/play/neon-snake/index.html', 'any', TRUE, '单人', 'Neon Snake contributors', 'https://github.com/wuli0812/neon-snake', 'MIT', 'permissive', 'published', 120, '["街机","贪吃蛇"]'::jsonb),
  ('sokoban', '推箱子', '逻辑益智', '把箱子推到目标位置，支持撤销和中文界面。', '/play/sokoban/index.html', 'any', TRUE, '单人', 'DoctorLai', 'https://github.com/DoctorLai/sokoban-web', 'MIT', 'permissive', 'published', 130, '["关卡","推理"]'::jsonb),
  ('sudoku', '数独', '逻辑益智', '在每行、列和宫格中填入不重复的数字。', '/play/sudoku/index.html', 'landscape', FALSE, '单人', 'Simon Tatham', 'https://www.chiark.greenend.org.uk/~sgtatham/puzzles/', 'MIT', 'permissive', 'published', 140, '["数独","填格"]'::jsonb),
  ('minesweeper', '扫雷', '逻辑益智', '由数字提示推断雷的位置，挑战无猜局。', '/play/minesweeper/index.html', 'any', FALSE, '单人', 'Simon Tatham', 'https://www.chiark.greenend.org.uk/~sgtatham/puzzles/', 'MIT', 'permissive', 'published', 150, '["扫雷","经典"]'::jsonb),
  ('nonogram', '数织', '逻辑益智', '根据行列数字填格，还原图案。', '/play/nonogram/index.html', 'landscape', FALSE, '单人', 'Simon Tatham', 'https://www.chiark.greenend.org.uk/~sgtatham/puzzles/', 'MIT', 'permissive', 'published', 160, '["数织","图形推理"]'::jsonb),
  ('froggit', '青蛙过河', '怀旧街机', '控制青蛙跨越道路与河流。', '/play/froggit/index.html', 'landscape', FALSE, '单人', 'Frank Force', 'https://github.com/KilledByAPixel/LittleJSArcade/blob/main/games/froggit.html', 'MIT', 'permissive', 'published', 170, '["反应","闯关"]'::jsonb),
  ('freecell', '空当接龙', '传统棋牌', '运用空闲单元整理纸牌，完成四个花色。', '/play/freecell/index.html', 'landscape', FALSE, '单人', 'Frank Force', 'https://github.com/KilledByAPixel/LittleJSArcade/blob/main/games/freecell.html', 'MIT', 'permissive', 'published', 180, '["纸牌","单人"]'::jsonb),
  ('robo-rescue', '机器人大救援', '怀旧街机', '操控机器人探索并完成救援任务。', '/play/robo-rescue/index.html', 'landscape', FALSE, '单人', 'Frank Force', 'https://github.com/KilledByAPixel/LittleJSArcade/blob/main/games/roboRescue.html', 'MIT', 'permissive', 'published', 190, '["动作","闯关"]'::jsonb),
  ('checkers', '西洋跳棋', '传统棋牌', '在棋盘上移动和跳吃棋子，支持人机和同屏对战。', '/play/checkers/index.html', 'any', FALSE, '人机/双人同屏', 'Frank Force', 'https://github.com/KilledByAPixel/LittleJSArcade/blob/main/games/checkers.html', 'MIT', 'permissive', 'published', 200, '["棋盘","人机对战"]'::jsonb)
ON CONFLICT (slug) DO NOTHING;
COMMIT;
