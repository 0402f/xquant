-- ============================================================
-- RTDX_V.26.12.0_01 DDL（纯建表，不含数据）
-- 由 scripts/migrate.sh 按版本顺序执行，执行成功后记录到 schema_version
-- ============================================================

CREATE TABLE IF NOT EXISTS `sys_user` (
  `id`         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `username`   VARCHAR(50)     NOT NULL                COMMENT '登录名',
  `password`   VARCHAR(100)    NOT NULL                COMMENT 'BCrypt 密码密文',
  `nickname`   VARCHAR(50)     DEFAULT NULL            COMMENT '昵称',
  `avatar`     VARCHAR(255)    DEFAULT NULL            COMMENT '头像 URL',
  `email`      VARCHAR(100)    DEFAULT NULL            COMMENT '邮箱',
  `role`       VARCHAR(20)     NOT NULL DEFAULT 'USER' COMMENT '角色: ADMIN / USER',
  `status`     TINYINT         NOT NULL DEFAULT 1      COMMENT '状态: 1 启用 0 禁用',
  `deleted`    TINYINT         NOT NULL DEFAULT 0      COMMENT '逻辑删除: 1 已删除',
  `created_at` DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '用户表';

CREATE TABLE IF NOT EXISTS `category` (
  `id`         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name`       VARCHAR(50)     NOT NULL                COMMENT '分类名称',
  `sort`       INT             NOT NULL DEFAULT 0      COMMENT '排序值（升序）',
  `deleted`    TINYINT         NOT NULL DEFAULT 0      COMMENT '逻辑删除: 1 已删除',
  `created_at` DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_name` (`name`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '文章分类表';

CREATE TABLE IF NOT EXISTS `tag` (
  `id`         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name`       VARCHAR(50)     NOT NULL                COMMENT '标签名称',
  `created_at` DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_name` (`name`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '文章标签表';

CREATE TABLE IF NOT EXISTS `article` (
  `id`           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `title`        VARCHAR(200)    NOT NULL                COMMENT '标题',
  `summary`      VARCHAR(500)    DEFAULT NULL            COMMENT '摘要',
  `content`      LONGTEXT        NOT NULL                COMMENT '正文（Markdown）',
  `cover_url`    VARCHAR(255)    DEFAULT NULL            COMMENT '封面图 URL',
  `category_id`  BIGINT UNSIGNED NOT NULL                COMMENT '分类 ID',
  `author_id`    BIGINT UNSIGNED NOT NULL                COMMENT '作者 ID',
  `status`       TINYINT         NOT NULL DEFAULT 0      COMMENT '状态: 0 草稿 1 已发布',
  `view_count`   INT             NOT NULL DEFAULT 0      COMMENT '浏览量',
  `is_top`       TINYINT         NOT NULL DEFAULT 0      COMMENT '是否置顶: 1 置顶',
  `published_at` DATETIME        DEFAULT NULL            COMMENT '首次发布时间',
  `deleted`      TINYINT         NOT NULL DEFAULT 0      COMMENT '逻辑删除: 1 已删除',
  `created_at`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_category` (`category_id`),
  KEY `idx_status_pub` (`status`, `published_at`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '文章表';

CREATE TABLE IF NOT EXISTS `article_tag` (
  `id`         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `article_id` BIGINT UNSIGNED NOT NULL                COMMENT '文章 ID',
  `tag_id`     BIGINT UNSIGNED NOT NULL                COMMENT '标签 ID',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_article_tag` (`article_id`, `tag_id`),
  KEY `idx_tag` (`tag_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '文章-标签关联表';

CREATE TABLE IF NOT EXISTS `comment` (
  `id`         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `article_id` BIGINT UNSIGNED NOT NULL                COMMENT '文章 ID',
  `user_id`    BIGINT UNSIGNED NOT NULL                COMMENT '评论人 ID',
  `parent_id`  BIGINT UNSIGNED NOT NULL DEFAULT 0      COMMENT '父评论 ID，0 表示一级评论',
  `content`    VARCHAR(1000)   NOT NULL                COMMENT '评论内容',
  `status`     TINYINT         NOT NULL DEFAULT 0      COMMENT '状态: 0 待审核 1 通过 2 拒绝',
  `deleted`    TINYINT         NOT NULL DEFAULT 0      COMMENT '逻辑删除: 1 已删除',
  `created_at` DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_article` (`article_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '评论表';

CREATE TABLE IF NOT EXISTS `file_record` (
  `id`            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id`       BIGINT UNSIGNED NOT NULL                COMMENT '上传人 ID',
  `original_name` VARCHAR(255)    NOT NULL                COMMENT '原始文件名',
  `stored_name`   VARCHAR(255)    NOT NULL                COMMENT '存储文件名',
  `url`           VARCHAR(255)    NOT NULL                COMMENT '访问 URL',
  `size`          BIGINT UNSIGNED NOT NULL DEFAULT 0      COMMENT '文件大小（字节）',
  `mime_type`     VARCHAR(100)    DEFAULT NULL            COMMENT 'MIME 类型',
  `created_at`    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '上传文件记录表';
