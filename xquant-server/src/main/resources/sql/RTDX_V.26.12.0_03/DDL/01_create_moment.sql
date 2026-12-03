-- ============================================================
-- RTDX_V.26.12.0_03 DDL：说说表
-- 轻量记录：偶然想发的短内容，支持最多 9 张配图（JSON 数组）
-- ============================================================

CREATE TABLE IF NOT EXISTS `moment` (
  `id`         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `content`    VARCHAR(1000)   NOT NULL                COMMENT '内容',
  `images`     TEXT            DEFAULT NULL            COMMENT '配图 URL 列表（JSON 数组）',
  `author_id`  BIGINT UNSIGNED NOT NULL                COMMENT '发布人 ID',
  `deleted`    TINYINT         NOT NULL DEFAULT 0      COMMENT '逻辑删除: 1 已删除',
  `created_at` DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_created` (`created_at`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '说说表';
