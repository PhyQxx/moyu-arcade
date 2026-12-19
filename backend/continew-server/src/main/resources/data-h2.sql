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
