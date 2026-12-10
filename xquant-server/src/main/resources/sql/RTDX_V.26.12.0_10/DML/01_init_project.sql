-- ============================================================
-- RTDX_V.26.12.0_10 DML：已部署作品初始化
-- 图屿（cloud.jiewei.cloud）与此刻（now.jiewei.cloud）两座真实上线的站点，
-- 以标题判重，重复执行不会产生多条记录
--
-- 注意：本条种子数据曾放在 _09，但 _09 版本在服务器上已先于本文件执行并
-- 记入 schema_version，migrate.sh 对已执行的版本会整体跳过，故独立成 _10。
-- ============================================================

INSERT INTO `project`
  (`title`, `summary`, `description`, `cover_url`, `project_url`, `repo_url`,
   `tech_stack`, `category`, `year`, `featured`, `sort`, `status`)
SELECT
  '图屿 Tuyu',
  '每张图，都是一座岛。上传原图，即刻获得可分享的直链。',
  '一个「把图片当作岛屿收藏」的原图图床：上传原图不压缩、不转码、不加水印，一键复制 URL / Markdown 直链，博客与文档随手引用。\n\n每个账号拥有独立的私有图库与空间配额（默认 2GB、单张 10MB），账号之间彼此隔离；每个账号还有独立 API Key，服务端一次 POST 就能上传并取回直链，博客、聊天工具与内部系统都能接入。\n\n前端以 Vue 3 + TypeScript 搭出上传工作区，后端 Spring Boot + MySQL 管理账号与配额，图片经 GitHub 仓库存储并由 Cloudflare Worker 代理加速；整站由 Jenkins 流水线一键发布，经 Cloudflare Tunnel 以自有域名对外提供访问。',
  'https://xquantx.oss-cn-hangzhou.aliyuncs.com/xquant/project/2026/12/cd28652a674a4b259e2e3cfecfb41d2c.png',
  'https://cloud.jiewei.cloud/',
  '',
  'Vue 3, TypeScript, Spring Boot 3, MySQL, GitHub 存储, Cloudflare Worker',
  '工具', 2026, 1, 0, 1
WHERE NOT EXISTS (
  SELECT 1 FROM `project` WHERE `title` = '图屿 Tuyu' AND `deleted` = 0
);

INSERT INTO `project`
  (`title`, `summary`, `description`, `cover_url`, `project_url`, `repo_url`,
   `tech_stack`, `category`, `year`, `featured`, `sort`, `status`)
SELECT
  '此刻',
  '记录生活的每一刻。单人发布、访客可点赞评论的个人生活记录站。',
  '一个写给自己的生活记录站：站长用「发布台」写下此刻，支持图文、短视频、Live Photo 实况与地图选点；访客无需注册即可浏览时间流、点赞与评论。\n\n说说按天分组排成时间流，自动附上天气、温度与农历；另有旅行地图把带定位的说说串成走过的路线，数据看板用 ECharts 呈现记录的节奏。\n\nNext.js 14 App Router + TypeScript + Tailwind CSS 构建全栈应用，Prisma + MySQL 存数据，Auth.js v5 管理登录与角色，媒体文件直传阿里云 OSS，地图基于 Leaflet + OpenStreetMap；经 Cloudflare Tunnel 以自有域名对外发布。',
  'https://xquantx.oss-cn-hangzhou.aliyuncs.com/xquant/project/2026/12/1440ad23d4cb4e2c9de30fa8f6b8d124.png',
  'https://now.jiewei.cloud/',
  '',
  'Next.js 14, TypeScript, Tailwind CSS, Prisma, MySQL, Auth.js, 阿里云 OSS, Leaflet, ECharts',
  '网站', 2026, 1, 0, 1
WHERE NOT EXISTS (
  SELECT 1 FROM `project` WHERE `title` = '此刻' AND `deleted` = 0
);
