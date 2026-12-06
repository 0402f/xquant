-- ============================================================
-- RTDX_V.26.12.0_07 DDL：友链表
-- 前台「驿路友邻」以明信片墙展示，后台管理维护
-- ============================================================

CREATE TABLE IF NOT EXISTS `friend_link` (
  `id`          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name`        VARCHAR(50)     NOT NULL                COMMENT '站点名称',
  `url`         VARCHAR(500)    NOT NULL                COMMENT '站点地址（http/https）',
  `logo_url`    VARCHAR(500)    NOT NULL DEFAULT ''     COMMENT '站点图标地址（可空）',
  `description` VARCHAR(200)    NOT NULL DEFAULT ''     COMMENT '一句话介绍',
  `sort`        INT             NOT NULL DEFAULT 0      COMMENT '排序值（升序，越小越靠前）',
  `status`      TINYINT         NOT NULL DEFAULT 1      COMMENT '状态: 1 展示, 0 隐藏',
  `deleted`     TINYINT         NOT NULL DEFAULT 0      COMMENT '逻辑删除',
  `created_at`  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at`  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_status_sort` (`status`, `sort`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '友链表';
