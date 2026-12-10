-- ============================================================
-- RTDX_V.26.12.0_11 DML：回溯者 ECHO 上线入库
-- 回溯者 ECHO（echo.jiewei.cloud）以标题判重，重复执行不会产生多条记录
-- ============================================================

INSERT INTO `project`
  (`title`, `summary`, `description`, `cover_url`, `project_url`, `repo_url`,
   `tech_stack`, `category`, `year`, `featured`, `sort`, `status`)
SELECT
  '回溯者 ECHO',
  '时间回溯 × 影子协作的网格解谜，三十六关山径等你走通。',
  '一款围绕「时间回溯」展开的网格解谜：每走一步都会留下足迹，按下回溯，整段走过的路化作影子——它之后将逐回合重演你曾经的路径，替你踩住够不着的踏板。\n\n四章共 36 关从单人移动递进到多影子与四踏板迷宫：让所有踏板在同一回合被玩家或影子踩住才能通关，最多同时存在 3 个影子。触控滑动棋盘或点方向键移动，设备上支持音效与震动反馈，进度与星级保存在本机。\n\nuni-app（Vue 3 + Vite）一套代码同时产出微信小程序、App 与 H5 三个平台；本期网页版以 H5 形态经 Cloudflare Tunnel 对外发布，排行榜采用本地演示数据，服务层已按接口契约预留真实后端接入点。',
  'https://xquantx.oss-cn-hangzhou.aliyuncs.com/xquant/project/2026/12/5c89953485fc455395bf0bc9987f19a7.png',
  'https://echo.jiewei.cloud/',
  '',
  'uni-app, Vue 3, Vite, 微信小程序, H5',
  '游戏', 2026, 0, 0, 1
WHERE NOT EXISTS (
  SELECT 1 FROM `project` WHERE `title` = '回溯者 ECHO' AND `deleted` = 0
);
