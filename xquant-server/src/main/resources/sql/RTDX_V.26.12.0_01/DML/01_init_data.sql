-- ============================================================
-- RTDX_V.26.12.0_01 DML（初始数据，幂等：可重复执行不产生脏数据）
-- 初始管理员: admin / XQuant@Init2026（BCrypt 哈希，首次登录后请立即修改密码）
-- ============================================================

-- 管理员账号
INSERT INTO `sys_user` (`username`, `password`, `nickname`, `role`, `status`)
SELECT 'admin', '$2a$10$uAHQk9ZzhaYzXT21569jCOyppWUkbkp.2J8Ell5BZCqDKdnFDWjH2', '管理员', 'ADMIN', 1
WHERE NOT EXISTS (SELECT 1 FROM `sys_user` WHERE `username` = 'admin');

-- 默认分类
INSERT INTO `category` (`name`, `sort`)
SELECT '技术笔记', 1 WHERE NOT EXISTS (SELECT 1 FROM `category` WHERE `name` = '技术笔记');
INSERT INTO `category` (`name`, `sort`)
SELECT '生活随笔', 2 WHERE NOT EXISTS (SELECT 1 FROM `category` WHERE `name` = '生活随笔');
INSERT INTO `category` (`name`, `sort`)
SELECT '量化探索', 3 WHERE NOT EXISTS (SELECT 1 FROM `category` WHERE `name` = '量化探索');

-- 默认标签
INSERT INTO `tag` (`name`)
SELECT 'Java' WHERE NOT EXISTS (SELECT 1 FROM `tag` WHERE `name` = 'Java');
INSERT INTO `tag` (`name`)
SELECT 'Vue' WHERE NOT EXISTS (SELECT 1 FROM `tag` WHERE `name` = 'Vue');
INSERT INTO `tag` (`name`)
SELECT 'MySQL' WHERE NOT EXISTS (SELECT 1 FROM `tag` WHERE `name` = 'MySQL');
INSERT INTO `tag` (`name`)
SELECT 'Jenkins' WHERE NOT EXISTS (SELECT 1 FROM `tag` WHERE `name` = 'Jenkins');
INSERT INTO `tag` (`name`)
SELECT '量化' WHERE NOT EXISTS (SELECT 1 FROM `tag` WHERE `name` = '量化');

-- 示例文章（已发布）
INSERT INTO `article` (`title`, `summary`, `content`, `category_id`, `author_id`, `status`, `view_count`, `is_top`, `published_at`)
SELECT '你好，XQuant',
       'XQuant 的第一篇文章，记录这个博客系统的起点。',
       '# 你好，XQuant\n\n这是 XQuant 的第一篇文章，由 RTDX_V.26.12.0_01 初始化脚本写入。\n\n## 技术栈\n\n- 后端：Spring Boot + MyBatis-Plus + MySQL\n- 前端：Vue 3 + Element Plus + ECharts\n- 部署：Nginx + systemd + Jenkins\n\n欢迎使用，登录后台即可发布你自己的文章。',
       (SELECT `id` FROM `category` WHERE `name` = '技术笔记'),
       (SELECT `id` FROM `sys_user` WHERE `username` = 'admin'),
       1, 0, 1, NOW()
WHERE NOT EXISTS (SELECT 1 FROM `article` WHERE `title` = '你好，XQuant');

-- 示例文章（草稿）
INSERT INTO `article` (`title`, `summary`, `content`, `category_id`, `author_id`, `status`, `view_count`, `is_top`)
SELECT 'XQuant 开发计划',
       'RTDX_V.27.01.0_01 地图足迹模块的开发计划草稿。',
       '# XQuant 开发计划\n\n## RTDX_V.27.01.0_01（规划中）\n\n- 地图足迹：记录去过的地点\n- 地点与图片关联\n- 地图对接\n',
       (SELECT `id` FROM `category` WHERE `name` = '量化探索'),
       (SELECT `id` FROM `sys_user` WHERE `username` = 'admin'),
       0, 0, 0
WHERE NOT EXISTS (SELECT 1 FROM `article` WHERE `title` = 'XQuant 开发计划');

-- 示例文章标签关联
INSERT INTO `article_tag` (`article_id`, `tag_id`)
SELECT a.`id`, t.`id` FROM `article` a, `tag` t
WHERE a.`title` = '你好，XQuant' AND t.`name` IN ('Java', 'Vue', 'MySQL')
  AND NOT EXISTS (SELECT 1 FROM `article_tag` at2 WHERE at2.`article_id` = a.`id` AND at2.`tag_id` = t.`id`);
