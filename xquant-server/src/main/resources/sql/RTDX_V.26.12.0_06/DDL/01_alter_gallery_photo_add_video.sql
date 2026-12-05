-- ============================================================
-- RTDX_V.26.12.0_06 DDL：相册支持 Live Photo 动态视频
-- image_url 仍为静态主图（HEIC 转出的 JPG）；video_url 存动态部分（H.264 MP4）
--
-- 幂等：部分环境可能已手工执行过该变更但未记录 schema_version，
-- 直接 ADD COLUMN 会报 1060 Duplicate column name，导致整个版本无法归档。
-- ============================================================

SET @video_url_exists := (
  SELECT COUNT(*)
  FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE()
    AND TABLE_NAME = 'gallery_photo'
    AND COLUMN_NAME = 'video_url'
);

SET @add_video_url := IF(@video_url_exists = 0,
  CONCAT('ALTER TABLE `gallery_photo` ADD COLUMN `video_url` VARCHAR(500) NOT NULL DEFAULT '''' ',
         'COMMENT ''Live Photo 动态视频地址（可空）'' AFTER `image_url`'),
  'SELECT ''video_url already exists, skip'' AS migration_note');

PREPARE migrate_stmt FROM @add_video_url;
EXECUTE migrate_stmt;
DEALLOCATE PREPARE migrate_stmt;
