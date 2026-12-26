<p align="center">
  <img src="docs/banner.svg" alt="Ridge · 知识山脊（XQuant）— 记录技术与思考" width="100%" />
</p>

<p align="center">
  <a href="https://ridge.jiewei.cloud/"><img src="https://img.shields.io/badge/LIVE%20DEMO-ridge.jiewei.cloud-1462d6?style=for-the-badge&logo=googlechrome&logoColor=white" alt="在线体验" /></a>
  <img src="https://img.shields.io/badge/Vue%203-42B883?style=for-the-badge&logo=vuedotjs&logoColor=white" alt="Vue 3" />
  <img src="https://img.shields.io/badge/Vite%206-646CFF?style=for-the-badge&logo=vite&logoColor=white" alt="Vite 6" />
  <img src="https://img.shields.io/badge/Element%20Plus-409EFF?style=for-the-badge&logo=element&logoColor=white" alt="Element Plus" />
  <img src="https://img.shields.io/badge/ECharts-AA344D?style=for-the-badge&logo=apacheecharts&logoColor=white" alt="ECharts" />
  <img src="https://img.shields.io/badge/Vditor-3B82F6?style=for-the-badge&logo=markdown&logoColor=white" alt="Vditor" />
  <img src="https://img.shields.io/badge/Spring%20Boot%203-6DB33F?style=for-the-badge&logo=springboot&logoColor=white" alt="Spring Boot 3" />
  <img src="https://img.shields.io/badge/Java%2017-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java 17" />
  <img src="https://img.shields.io/badge/MySQL%208-4479A1?style=for-the-badge&logo=mysql&logoColor=white" alt="MySQL 8" />
  <img src="https://img.shields.io/badge/JWT-14243E?style=for-the-badge&logo=jsonwebtokens&logoColor=white" alt="JWT" />
  <img src="https://img.shields.io/badge/%E9%98%BF%E9%87%8C%E4%BA%91%20OSS-FF6A00?style=for-the-badge&logo=alibabacloud&logoColor=white" alt="阿里云 OSS" />
  <img src="https://img.shields.io/badge/Jenkins-D33833?style=for-the-badge&logo=jenkins&logoColor=white" alt="Jenkins" />
  <img src="https://img.shields.io/badge/WebGL-NovaTrace-2A8FD8?style=for-the-badge&logo=webgl&logoColor=white" alt="WebGL NovaTrace" />
</p>

<p align="center">
  <b>Ridge · 知识山脊（XQuant）</b> —— 记录技术与思考，在知识山脊上持续前行。<br/>
  一座持续生长的个人数字花园：博客、作品集、影像画廊、山脊电台、说说、友链，以及 WebGL 粒子星系「星野」。
</p>

<p align="center">
  <a href="#-功能特性">功能特性</a> ·
  <a href="#-界面预览">界面预览</a> ·
  <a href="#%EF%B8%8F-管理后台">管理后台</a> ·
  <a href="#-系统架构">系统架构</a> ·
  <a href="#-快速开始">快速开始</a> ·
  <a href="#%EF%B8%8F-配置说明">配置说明</a> ·
  <a href="#-数据库与迁移">数据库与迁移</a> ·
  <a href="#-cicd-与部署">CI/CD 与部署</a>
</p>

## ✨ 功能特性

前后端分离的 monorepo，包含三个可独立构建的子工程：`xquant-server`（后端 API）、`xquant-web`（前台 + 管理后台）、`xquant-cosmos`（独立 WebGL 页面「星野」）。

### 🏔️ 首页 Landing

- 背景支持四种模式：**雪山湖景**、**纯色**、**图片**、**视频**，在后台「站点设置 → 首页背景」切换并实时预览
- 眉标小字、主标题、副标题全部可后台配置，留空时回退默认文案
- 底部双快捷卡片直达「影像画廊」与「山脊电台」，滚动提示引导进入内容

### 📖 博客与文章

- **首页**：博客轮播、**写作日历**（按发布记录在月历上点亮，底部折线呈现写作节奏）、分类与标签侧栏、文章索引与关键词搜索
- **文章详情**：大图封面、摘要块、**A- / A+ 字号调节**、目录（TOC）、阅读量、字数与预计阅读时长、作者卡片、相关文章、评论区（支持楼中楼回复）
- Markdown 渲染（`marked`），代码块高亮与排版样式适配深浅两套主题
- 置顶文章、草稿 / 发布状态、分类、标签、摘要（500 字内计数）与封面图完整可配

### 🧩 作品集

- 分类筛选 chips（全部 / 游戏 / 网站 / 工具 …），卡片带 `No.` 编号、**精选**角标与技术栈标签
- 点击卡片进入 **WORKS ARCHIVE 归档详情**：编号、分类、项目介绍、技术栈、外链与项目截图
- 支持「展开更多」与空状态引导

### 🖼️ 影像画廊

- 按年份分组的 **YEAR IN REVIEW 年度回忆**，顶部统计总张数与各年份入口
- 两种浏览模式一键切换：**网格** / **流动**（环形浏览，多行方向交错的自动流动影像墙，悬停暂停）
- **Live Photo**：按住（移动端长按）照片即可播放对应实况视频，松开恢复静图
- 灯箱查看大图：EXIF 拍摄时间、标题、说明与前后翻页
- 配套 `scripts/photo-importer`：从 iPhone 相册批量导入（HEIC 转 JPG、读取拍摄日期与 GPS、自动跳过已导入照片）

### 🎧 山脊电台

- 黑胶唱机视觉：**轻点唱片或拨动唱针**随机放一首，唱针可拖动
- 完整听单：搜索歌名 / 歌手 / 专辑、常听歌手快筛、常听歌手榜、正在播放进度条与上下首
- 数据来自 **网易云音乐我喜欢的音乐**：后台扫码登录、同步歌曲、获取播放地址与歌词（`NeteaseClient` 走 eapi 协议）
- 首页展示总收藏数、音乐人、专辑与累计时长

### 💬 说说与友链

- **说说**：纵向时间线展示随笔，按时间倒序，后台可增删改
- **友链**：明信片风格站点卡片（头像、站点名、简介、域名、RSS 贴纸），支持「申请友链」表单与后台审核

### 🌌 星野 · NovaTrace（WebGL）

- 位于 `xquant-cosmos` 的独立页面（默认 `/cosmos/` 部署），零 API 依赖，构建产物为纯静态
- 三万颗粒子由 Worker 生成、WebGL 渲染成一条山路般的星系，三幕叙事滚动：
  - 第一夜「山脊之上」— 过群山的风，走银河的路
  - 第二夜「星河落成山」— 《兰亭集序》节选
  - 终章「归港」— 沿山脊回到博客各栏目
- 粒子随鼠标轻推而散，点击任意处泛起涟漪；`VITE_BLOG_URL` 可指定博客站地址

### 🎨 主题与交互

- **纸墨蓝**浅色主题（纸面 `#eff4fc` / 深纸 `#e3ebfa` / 墨色 `#14243e` / 主色 `#1462d6`）与深色主题（`xq-dark`，meta `#0d1424`）
- 深浅切换使用 **View Transition 径向扩散**动画（从点击位置向外扩散，不支持时平滑淡入淡出；尊重 `prefers-reduced-motion`）
- 导航栏支持 `paper`（自适应玻璃）/ `glass` / `custom` 三种风格与自定义颜色，可在后台 **隐藏任意栏目**（导航、移动端菜单、首页快捷入口共用同一配置）
- 引入「霞鹜文楷 Lite」网页字体，移动端自适应布局与折叠菜单

## 🖼️ 界面预览

> 以下截图来自在线站点 `ridge.jiewei.cloud` 与本地演示数据的 1440 × 900 实拍，统一压缩为 WebP。

**首页 · 博客 · 文章详情**

<table>
  <tr>
    <td width="33.33%" align="center"><img src="docs/screenshots/landing.webp" alt="首页 Landing" /></td>
    <td width="33.33%" align="center"><img src="docs/screenshots/blog.webp" alt="博客首页" /></td>
    <td width="33.33%" align="center"><img src="docs/screenshots/article.webp" alt="文章详情" /></td>
  </tr>
  <tr>
    <td align="center"><sub>首页 · 视频 / 图片背景与快捷入口</sub></td>
    <td align="center"><sub>博客 · 轮播、写作日历、分类标签与文章索引</sub></td>
    <td align="center"><sub>文章详情 · 封面、字号调节、摘要与侧栏</sub></td>
  </tr>
</table>

**作品集 · 影像画廊 · 山脊电台**

<table>
  <tr>
    <td width="33.33%" align="center"><img src="docs/screenshots/works.webp" alt="作品集" /></td>
    <td width="33.33%" align="center"><img src="docs/screenshots/gallery.webp" alt="影像画廊" /></td>
    <td width="33.33%" align="center"><img src="docs/screenshots/music.webp" alt="山脊电台" /></td>
  </tr>
  <tr>
    <td align="center"><sub>作品集 · 分类筛选与编号卡片</sub></td>
    <td align="center"><sub>影像画廊 · 年度回忆与网格 / 流动浏览</sub></td>
    <td align="center"><sub>山脊电台 · 黑胶唱机与完整听单</sub></td>
  </tr>
</table>

**说说 · 友链 · 星野 NovaTrace**

<table>
  <tr>
    <td width="33.33%" align="center"><img src="docs/screenshots/moments.webp" alt="说说" /></td>
    <td width="33.33%" align="center"><img src="docs/screenshots/friends.webp" alt="友链" /></td>
    <td width="33.33%" align="center"><img src="docs/screenshots/cosmos.webp" alt="星野 NovaTrace" /></td>
  </tr>
  <tr>
    <td align="center"><sub>说说 · 时间线</sub></td>
    <td align="center"><sub>友链 · 明信片卡片与申请入口</sub></td>
    <td align="center"><sub>星野 NovaTrace · WebGL 粒子星系</sub></td>
  </tr>
</table>

## 🛠️ 管理后台

后台入口 `/admin`（未登录或非管理员会唤起登录弹窗）。左侧分组导航：**工作台 / 内容 / 媒体 / 社区**，顶栏提供「快速前往 Ctrl K」「查看前台」「写文章」。

<table>
  <tr>
    <td width="50%" align="center"><img src="docs/screenshots/admin-dashboard.webp" alt="数据看板" /></td>
    <td width="50%" align="center"><img src="docs/screenshots/admin-editor.webp" alt="文章写作台" /></td>
  </tr>
  <tr>
    <td align="center"><sub>数据看板 · 站点概览、发布与互动趋势、文章分类环图、最新文章与最近上传</sub></td>
    <td align="center"><sub>写作台 · Vditor 编辑器、目录、专注写作、发布设置与 Ctrl+S 保存</sub></td>
  </tr>
</table>

<table>
  <tr>
    <td width="50%" align="center"><img src="docs/screenshots/admin-articles.webp" alt="文章管理" /></td>
    <td width="50%" align="center"><img src="docs/screenshots/admin-settings.webp" alt="站点设置" /></td>
  </tr>
  <tr>
    <td align="center"><sub>文章管理 · 状态筛选、置顶、上下架与删除</sub></td>
    <td align="center"><sub>站点设置 · 首页背景、导航设置、作者档案、博客轮播</sub></td>
  </tr>
</table>

- **数据看板**：累计浏览、已发布文章、已通过评论、注册用户、草稿数；ECharts 近 7 天发布与互动趋势、文章分类占比、最新文章与最近上传
- **写作台**：Vditor Markdown 编辑器（粘贴 / 上传图片、实时目录、预览）、专注写作、收起设置、分类 / 标签 / 置顶 / 摘要 / 封面、字数与阅读时长统计、`Ctrl/⌘ + S` 保存
- **内容管理**：文章、分类（含图标）、标签、作品（发布 / 归档详情）、评论（审核 / 回复）
- **媒体管理**：相册照片（含 Live Photo 视频）、文件记录、音乐（网易云扫码登录、同步、试听）、相册导入
- **社区管理**：用户角色与状态、友链与友链申请审核
- **站点设置**：首页背景与文案（带实时预览）、导航设置（风格 / 颜色 / 栏目显隐，同步移动端菜单）、作者档案、博客轮播

## 🏗️ 系统架构

```mermaid
flowchart LR
    subgraph Client["浏览器"]
        WEB["xquant-web<br/>Vue 3 + Vite 6<br/>前台 + 管理后台"]
        COS["xquant-cosmos<br/>Vue 3 · WebGL 粒子星系<br/>星野 | NovaTrace"]
    end

    subgraph Server["xquant-server · Spring Boot 3（:8080）"]
        SEC["JWT 拦截器 / 权限校验<br/>BCrypt 密码"]
        API["公开接口 · /api/**<br/>12 个 Controller"]
        ADM["后台接口 · /api/admin/**<br/>12 个 Controller"]
        SVC["Service 业务层<br/>MyBatis-Plus"]
    end

    DB[("MySQL 8<br/>14 张业务表")]
    OSS["阿里云 OSS<br/>图片 / 视频 / 音频"]
    NET["网易云音乐<br/>eapi 接口"]

    WEB -->|/api 反向代理| SEC
    SEC --> API
    SEC --> ADM
    API --> SVC
    ADM --> SVC
    SVC --> DB
    SVC -->|上传 / 删除文件| OSS
    SVC -->|同步歌单 / 歌词 / 播放地址| NET
    WEB -. 图片与实况视频 .-> OSS
    COS -. 静态部署 /cosmos/ .-> WEB
```

- 开发环境 `xquant-web` 的 Vite 代理将 `/api`、`/uploads` 转发到 `127.0.0.1:8080`；生产环境由 Nginx 统一反代
- 认证：`/api/auth/register` 仅注册普通 `USER`，管理员账号由初始化 SQL 种子创建，后台接口由拦截器校验 `ADMIN` 角色
- 站点文案、首页背景、导航风格与显隐、作者档案、博客轮播均存于数据库 `site_setting`，后台保存后前台即时生效

## 🧰 技术栈

| 层次 | 技术 |
| --- | --- |
| 前台 | Vue 3.5、Vue Router 4、Pinia 2、Element Plus 2.9、ECharts 5.6、Vditor 4、marked 15、TagCloud、dayjs、霞鹜文楷 Lite、Vite 6 |
| 管理后台 | Element Plus、Vditor Markdown 编辑器、ECharts 数据看板、Ctrl K 快速前往 |
| 星野 | Vue 3.5 + 原生 WebGL（手写 GLSL 着色器）、Web Worker 生成粒子、Vite 6 |
| 后端 | Spring Boot 3.5.3、Java 17、MyBatis-Plus、Hutool、jjwt、Spring Validation、Spring Boot Actuator（仅 health） |
| 数据库 | MySQL 8.0、版本化 SQL 迁移（`RTDX_V.<yy.MM>.<major>_<seq>`） |
| 存储 | 阿里云 OSS（Bucket `xquantx`，支持自定义 CDN 域名） |
| 认证 | JWT（7 天过期）、BCrypt 密码哈希 |
| 运维 | Jenkins 声明式流水线、systemd、Nginx、Jira 工单回写 |
| 工具脚本 | Node.js ESM（照片导入、OSS 清理、媒体转码 / 重归一化） |

## 📁 项目结构

```text
xquant/
├── xquant-server/                         # 后端（Maven 工程，产物 target/xquant-server.jar）
│   └── src/main/
│       ├── java/com/xquant/
│       │   ├── controller/                # 12 个公开接口：文章 / 认证 / 分类 / 文件 / 友链 / 画廊 / 说说 / 作品 / 音乐 / 设置 / 标签 / 用户
│       │   ├── controller/admin/          # 12 个后台接口：文章 / 分类 / 评论 / 看板 / 友链 / 画廊 / 说说 / 音乐 / 作品 / 设置 / 标签 / 用户
│       │   ├── service/ · service/impl/   # 13 个业务实现
│       │   ├── entity/ · mapper/ · dto/ · vo/ · config/ · interceptor/ · utils/ · common/
│       │   └── XquantServerApplication.java
│       └── resources/
│           ├── application.yml            # 端口、数据源、JWT、OSS、网易云等环境变量占位
│           └── sql/RTDX_V.26.12.0_01..12/ # 版本化 DDL / DML 迁移脚本
├── xquant-web/                            # 前台 + 管理后台（Vite 工程，端口 5173）
│   ├── public/                            # ridge.webp、本地 Vditor 静态资源
│   └── src/
│       ├── views/front/                   # Landing · Home · ArticleDetail · Works · Gallery · Music · Moments · Friends
│       ├── views/admin/                   # Dashboard · ArticleEdit · Articles · Categories · Tags · Comments · Users · Files
│       │   └── settings/                  # HeroSettings · ThemeSettings · AuthorSettings · CarouselSettings
│       ├── layouts/                       # FrontLayout / AdminLayout / frontNav
│       ├── stores/                        # user · theme（导航显隐）· colorMode（深浅色）
│       ├── api/ · components/ · router/ · styles/ · utils/
│       └── main.js
├── xquant-cosmos/                         # 独立 WebGL 页面「星野 | NovaTrace」（端口 5174，base ./）
│   └── src/
│       ├── views/Cosmos.vue               # 三幕叙事页面
│       ├── utils/cosmosField.js           # WebGL 渲染与交互
│       ├── utils/cosmosGen.js · cosmosGenWorker.js
│       └── styles/
├── scripts/
│   ├── migrate.sh                         # 数据库版本迁移（schema_version 防重复）
│   └── photo-importer/                    # iPhone 照片导入器（prepare / import / process-media / check-integrity …）
├── deploy/
│   ├── sql/01_create_database.sql         # 建库 + 应用账号
│   ├── nginx/xquant.conf                  # Nginx 站点配置（反代、静态缓存、/releases/ 归档）
│   ├── systemd/xquant-server.service      # systemd 服务单元
│   └── xquant.env.example                 # 生产环境变量模板
├── docs/                                  # 部署 / Jenkins / CI/CD / Jira 手册 + 横幅与截图
├── Jenkinsfile                            # 声明式流水线（test / release 双模式）
└── README.md
```

## 🚀 快速开始

### 环境要求

| 依赖 | 版本 |
| --- | --- |
| JDK | 17+ |
| Maven | 3.9+ |
| Node.js | 18+（推荐 20+） |
| MySQL | 8.0（默认 `127.0.0.1:3306`） |

### 1. 初始化数据库

```bash
mysql -u root -p < deploy/sql/01_create_database.sql
```

脚本会创建 `xquant` 数据库（`utf8mb4`）与应用账号 `xquant@localhost` / `xquant@%`（示例密码 `change-me`，生产环境请修改并与 `DB_PASSWORD` 保持一致）。

### 2. 执行版本迁移

```bash
MYSQL_USER=xquant MYSQL_PASSWORD=change-me bash scripts/migrate.sh
```

按顺序执行 `xquant-server/src/main/resources/sql/RTDX_V.*` 下的全部版本（每个版本先 DDL 后 DML），已执行的版本记录在 `schema_version` 表，重复运行自动跳过。

### 3. 启动后端（:8080）

```bash
cd xquant-server
export DB_USER=xquant DB_PASSWORD=change-me
mvn spring-boot:run
```

> 未设置 `DB_PASSWORD` 时默认 `change-me`；文件上传需设置 `ALIYUN_OSS_AK` / `ALIYUN_OSS_SK`（阿里云 OSS 的 RAM 子账号密钥），否则媒体上传会失败。

### 4. 启动前端（:5173）

```bash
cd xquant-web
npm install
npm run dev
```

### 5. （可选）启动星野（:5174）

```bash
cd xquant-cosmos
npm install
npm run dev
```

`xquant-cosmos/.env.example` 说明：`VITE_BLOG_URL` 填博客站地址（如 `https://example.com`，末尾不带 `/`）；同域部署留空，终章入口使用相对路径。

### 入口

| 入口 | 地址 | 说明 |
| --- | --- | --- |
| 公开站点 | `http://localhost:5173/` | 首页 Landing，导航进入博客 / 作品 / 画廊 / 音乐 / 说说 / 友链 |
| 管理后台 | `http://localhost:5173/admin` | 需管理员登录 |
| 初始管理员 | `admin / XQuant@Init2026` | 由 `RTDX_V.26.12.0_01` 种子 SQL 创建，**首次登录后请立即修改密码** |
| 星野 NovaTrace | `http://localhost:5174/` | 独立 WebGL 页面，生产环境建议部署到 `/cosmos/` |
| 健康检查 | `http://localhost:8080/actuator/health` | 仅暴露 `health` |

> 注意：迁移 `RTDX_V.26.12.0_12` 会重置 `category` 表并清空分类数据（为分类增加 `icon_url` 字段），新库首次启动后请在后台「分类管理」重新创建分类。

## ⚙️ 配置说明

后端配置全部通过环境变量注入（`xquant-server/src/main/resources/application.yml` 提供本地默认值，生产环境写入 `/etc/xquant/xquant.env`）：

| 变量 | 默认值 | 说明 |
| --- | --- | --- |
| `DB_HOST` | `127.0.0.1` | MySQL 地址 |
| `DB_PORT` | `3306` | MySQL 端口 |
| `DB_NAME` | `xquant` | 数据库名 |
| `DB_USER` | `root` | 数据库账号 |
| `DB_PASSWORD` | `change-me` | 数据库密码（生产必须修改） |
| `JWT_SECRET` | `change-me-in-production-…` | JWT 签名密钥，生产用 `openssl rand -base64 48` 生成 |
| `MUSIC_REAL_IP` | 空 | 请求网易云时携带的 `X-Real-IP`，用于规避风控 `-460` |
| `ALIYUN_OSS_AK` | 空 | 阿里云 OSS AccessKey ID（建议仅授权 OSS 的 RAM 子账号） |
| `ALIYUN_OSS_SK` | 空 | 阿里云 OSS AccessKey Secret |
| `ALIYUN_OSS_BUCKET` | `xquantx` | 存储空间名称 |
| `ALIYUN_OSS_ENDPOINT` | `oss-cn-hangzhou.aliyuncs.com` | 地域节点 |
| `ALIYUN_OSS_DOMAIN` | 空 | 绑定 CDN / 自定义域名后填写，留空使用官方域名 |

前端变量：

| 变量 | 位置 | 说明 |
| --- | --- | --- |
| `VITE_PROXY_TARGET` | `xquant-web/vite.config.js` | 开发代理目标，默认 `http://127.0.0.1:8080` |
| `VITE_BLOG_URL` | `xquant-cosmos/.env.example` | 星野终章入口的博客站地址，同域部署可留空 |

> 生产模板见 [`deploy/xquant.env.example`](deploy/xquant.env.example)；`.env` 与 `.env.*` 已在 `.gitignore` 中，切勿提交真实凭据。

## 🗄️ 数据库与迁移

### 迁移机制

- 版本目录位于 `xquant-server/src/main/resources/sql/`，命名规则 **`RTDX_V.<年>.<月>.<主版本>_<当月序号>`**，如 `RTDX_V.26.12.0_01`（2026 年 12 月第 1 版）
- 每个版本目录包含 `DDL/`（结构变更）与 `DML/`（数据变更），执行时先 DDL 后 DML，目录内按文件名序号排序
- 只写增量、不改历史版本；`scripts/migrate.sh` 通过 `schema_version` 表记录已执行版本
- 常用命令：

```bash
bash scripts/migrate.sh                          # 执行全部未执行版本
bash scripts/migrate.sh RTDX_V.26.12.0_01        # 只执行指定版本
mysql -u xquant -p xquant -e "SELECT * FROM schema_version"
```

### 数据表

| 表 | 说明 |
| --- | --- |
| `sys_user` | 用户：管理员 / 普通用户，BCrypt 密码，状态与角色 |
| `article` | 文章：标题、摘要、Markdown 内容、封面、状态、置顶、浏览量、发布时间 |
| `category` / `tag` / `article_tag` | 分类（含 `icon_url`）、标签与文章标签关联 |
| `comment` | 评论：文章评论与楼中楼回复（`parent_id`）、审核状态 |
| `file_record` | 文件记录：上传到 OSS 的图片 / 视频 / 音频元信息 |
| `site_setting` | 站点设置：首页背景与文案、导航主题（`navStyle` / `navColor` / `hiddenTabs`）、作者档案、博客轮播 |
| `moment` | 说说：时间线短文 |
| `music_liked_song` | 山脊电台：网易云我喜欢的音乐同步歌曲 |
| `gallery_photo` | 画廊照片：图片、EXIF 拍摄时间、Live Photo 实况视频 |
| `friend_link` / `friend_link_apply` | 友链站点与友链申请 |
| `project` | 作品集：名称、分类、描述、技术栈、链接、精选、截图 |
| `schema_version` | 迁移版本记录（由迁移脚本维护） |

## 🚢 CI/CD 与部署

### Jenkins 流水线

[`Jenkinsfile`](Jenkinsfile) 为声明式流水线，针对「Jenkins 只负责构建、应用部署在一台 Linux 服务器」的传统部署方式设计。

**构建参数**

| 参数 | 说明 |
| --- | --- |
| `RUN_MODE` | `test` = 构建 + 迁移数据库 + 部署到测试环境 + 健康检查；`release` = 跑测试、构建、打包归档并自动打版本 tag（不部署、不动数据库） |
| `BUILD_TARGET` | `全部` / `仅后端` / `仅前端` |
| `SKIP_TESTS` | 跳过测试（仅 `test` 模式有效；`release` 强制测试） |
| `RUN_DB_MIGRATE` | 部署前执行增量 SQL（仅 `test` 模式） |
| `TARGET_VERSION` | 只执行指定版本 SQL（留空 = 全部未执行版本） |

**阶段**：后端构建 → 前端构建 → 数据库迁移 → 部署后端（jar + systemd 重启）→ 部署前端（静态产物 + Nginx）→ 健康检查 → 计算版本号 → 打包归档到 `<deploy-host>:/data/releases/xquant/<版本>/` → 推送版本标签。

**自动版本号**：`v<yy.MM>.<当月序号>`（如 `v26.12.0`、`v26.12.1`），新月份从 `.0` 重新开始；标签由流水线在归档成功后推送，代表该版本已完整归档。

**Jira 回写（可选）**：提交信息带工单号（如 `XQUAN-1`）时，构建结果与测试环境部署记录自动回写到对应 Jira 工单开发页签（需在 Jenkins 配置 Atlassian Jira Software Cloud 站点连接）。

使用前请按实际环境修改 `Jenkinsfile` 顶部 `environment` 中的 `DEPLOY_HOST` / `DEPLOY_USER` 与凭据 ID（默认 `deploy-ssh-key`、`mysql-password`、`git-ssh-key`）。

### 生产部署

目标：1 台 Linux 部署服务器（JDK 17 + Nginx + MySQL 客户端），Jenkins 只负责构建。

服务器一次性初始化（root 执行）：

```bash
useradd -r -m -d /data/xquant xquant
mkdir -p /data/xquant/{server,web,logs} /etc/xquant
chown -R xquant:xquant /data/xquant

# 应用数据库（本机 MySQL 或独立 MySQL 均可，改 deploy/xquant.env 对应配置）
mysql -u root -p < deploy/sql/01_create_database.sql

# systemd 服务与环境变量
cp deploy/systemd/xquant-server.service /etc/systemd/system/
cp deploy/xquant.env.example /etc/xquant/xquant.env
vi /etc/xquant/xquant.env        # 填真实 DB 密码、JWT_SECRET 与 ALIYUN_OSS_AK/SK
chmod 600 /etc/xquant/xquant.env
systemctl daemon-reload && systemctl enable xquant-server

# nginx
cp deploy/nginx/xquant.conf /etc/nginx/conf.d/
nginx -t && systemctl enable --now nginx
```

`deploy/nginx/xquant.conf` 已包含：`/api/` 反代到 `127.0.0.1:8080`（携带 `X-Real-IP` 等头）、前台上传大小限制 `60m`、gzip、静态资源 30 天缓存、`/releases/` 归档目录索引与 SPA 回退。

### 常用命令

```bash
# 后端打包
cd xquant-server && mvn clean package        # 产物 target/xquant-server.jar

# 前端与星野构建
cd xquant-web && npm run build
cd xquant-cosmos && npm run build

# 运行后端测试
cd xquant-server && mvn -B test
```

### 辅助脚本

`scripts/photo-importer/` 是一套 Node.js 工具，用于把 iPhone 相册批量导入站点「画廊」，详见 [`scripts/photo-importer/README.md`](scripts/photo-importer/README.md)：

| 脚本 | 说明 |
| --- | --- |
| `copy-iphone.ps1` | 从 iPhone DCIM 拷贝照片到电脑 |
| `prepare.mjs` | 预处理：按年月分桶、HEIC 转 JPG、提取 EXIF 日期 / GPS，生成 `manifest.json` |
| `import.mjs` | 逐张上传 OSS 并创建画廊照片记录（重复运行自动跳过） |
| `process-media.mjs` / `renormalize.mjs` / `reaudio-video.mjs` / `swap-video-audio.mjs` | 媒体处理、重归一化与视频音轨调整 |
| `check-integrity.mjs` / `oss-clean.mjs` | 完整性校验与 OSS 清理 |

## 🧪 测试

```bash
cd xquant-server && mvn -B test
```

当前包含 [`SiteSettingServiceImplTest`](xquant-server/src/test/java/com/xquant/service/impl/SiteSettingServiceImplTest.java)：验证导航主题 `hiddenTabs` 去重、旧数据（无 `hiddenTabs`）兼容以及切换显隐时保留自定义配色等逻辑。

## 📚 文档

- [`docs/deploy-server-setup.md`](docs/deploy-server-setup.md) — 部署服务器初始化手册
- [`docs/jenkins-server-setup.md`](docs/jenkins-server-setup.md) — Jenkins 服务器搭建与凭据配置
- [`docs/cicd-complete-guide.md`](docs/cicd-complete-guide.md) — 完整 CI/CD 流程说明
- [`docs/jira-integration-guide.md`](docs/jira-integration-guide.md) — Jira 工单回写集成指南

## 🔐 安全说明

- 所有真实密钥、内网地址与个人路径已从代码与提交历史中清理；仓库内仅保留通用占位符（`<deploy-host>`、`change-me` 等），`.env` / `.env.*` 已在 `.gitignore` 中，切勿提交真实凭据
- 初始管理员密码 `XQuant@Init2026` 仅用于本地演示与首次初始化，**首次登录后请立即修改**；生产环境请重新生成管理员 BCrypt 哈希或登录后改密
- 阿里云 OSS 建议使用仅授权目标 Bucket 的 RAM 子账号；生产环境 `JWT_SECRET` 务必使用长随机字符串，`/etc/xquant/xquant.env` 权限设为 `600`
- `/api/auth/register` 仅创建普通 `USER` 角色；后台接口统一校验 `ADMIN` 权限；密码使用 BCrypt 哈希存储；Actuator 仅暴露 `health`
- 生产环境请为 MySQL 应用账号设置强密码，并避免将数据库端口直接暴露到公网

---

<p align="center">
  <sub>Ridge · 知识山脊（XQuant）—— 记录技术与思考，在知识山脊上持续前行。</sub><br/>
  <sub>如果这个项目对你有帮助，欢迎点个 ⭐ Star 支持一下。</sub>
</p>
