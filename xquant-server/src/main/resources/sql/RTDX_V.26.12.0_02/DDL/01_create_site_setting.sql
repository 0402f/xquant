-- ============================================================
-- RTDX_V.26.12.0_02 DDL：站点配置表
-- 用于存放可在管理后台修改的站点级配置（JSON），如首页 Hero 背景
-- ============================================================

CREATE TABLE IF NOT EXISTS `site_setting` (
  `id`            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `setting_key`   VARCHAR(50)  NOT NULL               COMMENT '配置键，如 hero',
  `setting_value` TEXT         DEFAULT NULL           COMMENT '配置值（JSON）',
  `updated_at`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_setting_key` (`setting_key`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '站点配置表';
