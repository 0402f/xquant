-- ============================================================
-- RTDX_V.26.12.0_12 DDL：分类表新增图标字段 + 清空旧分类数据
-- icon_url 存分类图标地址（可空，前端为空时回退首字/默认样式）
--
-- 幂等：信息模式判存后再 ALTER，避免重复执行报 1060
-- 同时清空历史遗留的分类数据（CSDN 同步产生的分类，文章已清空）
-- ============================================================

SET @icon_url_exists := (
  SELECT COUNT(*)
  FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE()
    AND TABLE_NAME = 'category'
    AND COLUMN_NAME = 'icon_url'
);

SET @add_icon_url := IF(@icon_url_exists = 0,
  CONCAT('ALTER TABLE `category` ADD COLUMN `icon_url` VARCHAR(500) NOT NULL DEFAULT '''' ',
         'COMMENT ''分类图标地址（可空）'' AFTER `name`'),
  'SELECT ''icon_url already exists, skip'' AS migration_note');

PREPARE migrate_stmt FROM @add_icon_url;
EXECUTE migrate_stmt;
DEALLOCATE PREPARE migrate_stmt;

-- 清空旧分类（文章与 article_tag 已清空，可安全物理删除并重置自增）
DELETE FROM `category`;
ALTER TABLE `category` AUTO_INCREMENT = 1;
