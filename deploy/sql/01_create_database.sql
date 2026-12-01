-- ============================================================
-- XQuant 数据库初始化（一次性执行，需要 root 权限）
-- 执行方式: mysql -u root -p < deploy/sql/01_create_database.sql
-- ============================================================

CREATE DATABASE IF NOT EXISTS `xquant`
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

-- 应用账号（生产环境请修改密码，并与 deploy/xquant.env 的 DB_PASSWORD 保持一致）
CREATE USER IF NOT EXISTS 'xquant'@'localhost' IDENTIFIED BY 'change-me';
CREATE USER IF NOT EXISTS 'xquant'@'%' IDENTIFIED BY 'change-me';

GRANT ALL PRIVILEGES ON `xquant`.* TO 'xquant'@'localhost';
GRANT ALL PRIVILEGES ON `xquant`.* TO 'xquant'@'%';

FLUSH PRIVILEGES;
