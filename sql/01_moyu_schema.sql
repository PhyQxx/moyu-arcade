-- 摸鱼小栈（MoyuArcade）业务表结构（PostgreSQL 16）
-- 挂载在 ContiNew Admin 数据库中，user_id 关联框架用户表

-- 1. 游戏目录表
CREATE TABLE IF NOT EXISTS moyu_games (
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
CREATE INDEX IF NOT EXISTS idx_moyu_games_pub ON moyu_games(status, category, sort_order);

-- 2. 用户收藏表
CREATE TABLE IF NOT EXISTS moyu_user_favorites (
  user_id     BIGINT NOT NULL,
  game_id     BIGINT NOT NULL REFERENCES moyu_games(id) ON DELETE CASCADE,
  created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  PRIMARY KEY (user_id, game_id)
);

-- 3. 最近游玩表
CREATE TABLE IF NOT EXISTS moyu_play_history (
  user_id        BIGINT NOT NULL,
  game_id        BIGINT NOT NULL REFERENCES moyu_games(id) ON DELETE CASCADE,
  last_played_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  PRIMARY KEY (user_id, game_id)
);

-- 4. 老板键云端文本配置（禁止存私人截图 imageDataUrl）
CREATE TABLE IF NOT EXISTS moyu_boss_configs (
  user_id     BIGINT PRIMARY KEY,
  config_json JSONB NOT NULL,
  updated_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- 5. 问题 / 版权移除反馈表
CREATE TABLE IF NOT EXISTS moyu_game_reports (
  id          BIGSERIAL PRIMARY KEY,
  game_id     BIGINT REFERENCES moyu_games(id) ON DELETE SET NULL,
  type        VARCHAR(24) NOT NULL, -- broken / copyright / mobile / other
  content     TEXT NOT NULL,
  contact     VARCHAR(128),
  status      VARCHAR(16) NOT NULL DEFAULT 'open',
  created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- 6. 开源小游戏投稿表
CREATE TABLE IF NOT EXISTS moyu_game_submissions (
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
CREATE TABLE IF NOT EXISTS moyu_game_scores (
  id          BIGSERIAL PRIMARY KEY,
  game_id     BIGINT NOT NULL REFERENCES moyu_games(id) ON DELETE CASCADE,
  user_id     BIGINT NOT NULL,
  score       BIGINT NOT NULL,
  created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX IF NOT EXISTS idx_moyu_scores_rank ON moyu_game_scores(game_id, score DESC);

-- 初始种子数据（首批协议清晰的可直接发布游戏）
INSERT INTO moyu_games (
  slug, name, category, description, entry_url, orientation, mobile_ready,
  players_mode, author, source_url, license, license_status, status, sort_order
) VALUES
  ('life-restart', '人生重开模拟器', '文字模拟', '抽天赋、配属性，看看这辈子能活出什么离谱又真实的故事。', '/play/life-restart/index.html', 'portrait', TRUE, '单人', 'VickScarlet', 'https://github.com/VickScarlet/lifeRestart', 'MIT', 'permissive', 'published', 10),
  ('handle', '汉兜（Handle）', '成语益智', '按拼音、声调和偏旁猜四字成语，适合每天摸鱼来一局。', '/play/handle/index.html', 'portrait', TRUE, '单人', 'antfu', 'https://github.com/antfu/handle', 'MIT', 'permissive', 'published', 20),
  ('chinese-chess', '中国象棋 H5', '传统棋牌', '纯原生 JS 驱动的象棋 AI 对战，零依赖，开局不用等后端。', '/play/chinese-chess/index.html', 'portrait', TRUE, '单人', 'itlwei', 'https://github.com/itlwei/chess', 'MIT', 'permissive', 'published', 30),
  ('react-tetris', '俄罗斯方块', '怀旧街机', '经典掌机手感还原，支持键盘方向键和手机触控操作。', '/play/react-tetris/index.html', 'portrait', TRUE, '单人', 'chvin', 'https://github.com/chvin/react-tetris', 'Apache-2.0', 'permissive', 'published', 40),
  ('vue-xiuxiangame', '我的文字修仙全靠刷', '文字模拟', '互动式文字修仙挂机游戏，攒修为、刷境界、渡雷劫。', '/play/vue-xiuxiangame/index.html', 'portrait', TRUE, '单人', 'setube', 'https://github.com/setube/vue-xiuxiangame', '自定义(须署名)', 'attribution', 'published', 50)
ON CONFLICT (slug) DO NOTHING;
