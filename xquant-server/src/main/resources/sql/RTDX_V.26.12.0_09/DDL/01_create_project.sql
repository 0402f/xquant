-- ============================================================
-- RTDX_V.26.12.0_09 DDL：作品表
-- 前台「山脊造物」以展墙陈列作品/项目，后台管理维护
-- ============================================================

CREATE TABLE IF NOT EXISTS `project` (
  `id`           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `title`        VARCHAR(100)    NOT NULL                COMMENT '作品名称',
  `summary`      VARCHAR(300)    NOT NULL DEFAULT ''     COMMENT '一句话简介',
  `description`  TEXT            NULL                    COMMENT '作品档案正文（支持换行）',
  `cover_url`    VARCHAR(500)    NOT NULL DEFAULT ''     COMMENT '封面图地址（可空，空则用字母封面）',
  `project_url`  VARCHAR(500)    NOT NULL DEFAULT ''     COMMENT '在线地址（可空）',
  `repo_url`     VARCHAR(500)    NOT NULL DEFAULT ''     COMMENT '源码地址（可空）',
  `tech_stack`   VARCHAR(200)    NOT NULL DEFAULT ''     COMMENT '技术栈，逗号分隔',
  `category`     VARCHAR(30)     NOT NULL DEFAULT ''     COMMENT '分类：网站/应用/工具/实验等',
  `year`         INT             NULL                    COMMENT '创作年份',
  `featured`     TINYINT         NOT NULL DEFAULT 0      COMMENT '是否主推: 1 是, 0 否',
  `sort`         INT             NOT NULL DEFAULT 0      COMMENT '排序值（升序，越小越靠前）',
  `status`       TINYINT         NOT NULL DEFAULT 1      COMMENT '状态: 1 展示, 0 隐藏',
  `deleted`      TINYINT         NOT NULL DEFAULT 0      COMMENT '逻辑删除',
  `created_at`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_status_sort` (`status`, `sort`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '作品表';
