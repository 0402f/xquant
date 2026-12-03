-- ============================================================
-- RTDX_V.26.12.0_04 DDL：网易云「我喜欢的音乐」缓存表
-- 管理员扫码登录后拉取喜欢列表并全量落库，供后台与后续电台页使用
-- ============================================================

CREATE TABLE IF NOT EXISTS `music_liked_song` (
  `song_id`    BIGINT UNSIGNED NOT NULL                COMMENT '网易云歌曲 ID',
  `name`       VARCHAR(255)    NOT NULL                COMMENT '歌曲名',
  `artists`    VARCHAR(255)    NOT NULL DEFAULT ''     COMMENT '歌手（/ 分隔）',
  `album`      VARCHAR(255)    NOT NULL DEFAULT ''     COMMENT '专辑名',
  `cover_url`  VARCHAR(500)    NOT NULL DEFAULT ''     COMMENT '专辑封面地址',
  `duration`   INT UNSIGNED    NOT NULL DEFAULT 0      COMMENT '时长（毫秒）',
  `fee`        TINYINT         NOT NULL DEFAULT 0      COMMENT '网易云收费类型: 0 免费, 1 VIP, 8 低音质免费',
  `position`   INT             NOT NULL DEFAULT 0      COMMENT '喜欢列表中的序号（0 起）',
  `synced_at`  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '最近同步时间',
  PRIMARY KEY (`song_id`),
  KEY `idx_position` (`position`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '网易云我喜欢的音乐缓存表';
