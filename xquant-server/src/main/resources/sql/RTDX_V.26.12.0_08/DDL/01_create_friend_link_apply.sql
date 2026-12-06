-- ============================================================
-- RTDX_V.26.12.0_08 DDL：友链申请表
-- 前台访客投递明信片申请友链，后台审核通过后写入 friend_link
-- ============================================================

CREATE TABLE IF NOT EXISTS `friend_link_apply` (
  `id`          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name`        VARCHAR(50)     NOT NULL                COMMENT '站点名称',
  `url`         VARCHAR(500)    NOT NULL                COMMENT '站点地址（http/https）',
  `logo_url`    VARCHAR(500)    NOT NULL DEFAULT ''     COMMENT '站点图标地址（可空）',
  `description` VARCHAR(200)    NOT NULL DEFAULT ''     COMMENT '一句话介绍',
  `contact`     VARCHAR(100)    NOT NULL DEFAULT ''     COMMENT '联系方式（邮箱/微信等，仅后台可见）',
  `status`      TINYINT         NOT NULL DEFAULT 0      COMMENT '状态: 0 待审核, 1 已通过, 2 已拒绝',
  `reviewed_at` DATETIME        NULL                    COMMENT '审核时间',
  `created_at`  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '申请时间',
  `updated_at`  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_status_created` (`status`, `created_at`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '友链申请表';
