-- ============================================================
-- RTDX_V.26.12.0_06 DDL：相册支持 Live Photo 动态视频
-- image_url 仍为静态主图（HEIC 转出的 JPG）；video_url 存动态部分（H.264 MP4）
-- ============================================================

ALTER TABLE `gallery_photo`
  ADD COLUMN `video_url` VARCHAR(500) NOT NULL DEFAULT '' COMMENT 'Live Photo 动态视频地址（可空）' AFTER `image_url`;
