-- 摸鱼小栈（MoyuArcade）独立部署用户表（PostgreSQL 16）
-- 当挂载在完整 ContiNew Admin 数据库中时，可直接复用 sys_user；独立运行后端时执行本脚本。
-- 安全说明：本脚本仅包含纯 DDL，不包含任何默认管理员口令或哈希。
-- 首次启动时请通过环境变量 MOYU_ADMIN_USERNAME / MOYU_ADMIN_PASSWORD 初始化管理员账号。

CREATE TABLE IF NOT EXISTS moyu_users (
  id            BIGSERIAL PRIMARY KEY,
  username      VARCHAR(64) NOT NULL UNIQUE,
  password_hash VARCHAR(128) NOT NULL,
  nickname      VARCHAR(64) NOT NULL DEFAULT '',
  role          VARCHAR(24) NOT NULL DEFAULT 'USER', -- USER / ADMIN
  created_at    TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
