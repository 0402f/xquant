-- ============================================================
-- RTDX_V.26.12.0_05 DDL：个人相册照片表
-- 前后台通用的照片画廊：后台录入/上传，前台按年度生成照片回忆录
-- ============================================================

CREATE TABLE IF NOT EXISTS `gallery_photo` (
  `id`          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `title`       VARCHAR(120)    NOT NULL DEFAULT ''     COMMENT '标题',
  `description` VARCHAR(500)    NOT NULL DEFAULT ''     COMMENT '描述',
  `location`    VARCHAR(120)    NOT NULL DEFAULT ''     COMMENT '拍摄地点',
  `shot_date`   DATE            NULL                    COMMENT '拍摄日期（决定年度分组）',
  `image_url`   VARCHAR(500)    NOT NULL                COMMENT '图片地址',
  `status`      TINYINT         NOT NULL DEFAULT 1      COMMENT '状态: 1 展示, 0 隐藏',
  `deleted`     TINYINT         NOT NULL DEFAULT 0      COMMENT '逻辑删除',
  `created_at`  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at`  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_shot_date` (`shot_date`),
  KEY `idx_status` (`status`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '个人相册照片表';
