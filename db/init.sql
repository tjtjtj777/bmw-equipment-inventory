-- 初始化数据库与专用账号（用 root 执行一次）
-- 用法：mysql -u root -p --default-character-set=utf8mb4 < db/init.sql

CREATE DATABASE IF NOT EXISTS stocktake
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS stocktake_test
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

CREATE USER IF NOT EXISTS 'stocktake'@'localhost' IDENTIFIED BY 'stocktake123';
CREATE USER IF NOT EXISTS 'stocktake'@'127.0.0.1' IDENTIFIED BY 'stocktake123';

GRANT ALL PRIVILEGES ON stocktake.* TO 'stocktake'@'localhost';
GRANT ALL PRIVILEGES ON stocktake.* TO 'stocktake'@'127.0.0.1';
GRANT ALL PRIVILEGES ON stocktake_test.* TO 'stocktake'@'localhost';
GRANT ALL PRIVILEGES ON stocktake_test.* TO 'stocktake'@'127.0.0.1';

FLUSH PRIVILEGES;
