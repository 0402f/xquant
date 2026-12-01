# XQuant

个人博客与知识管理平台（前后端分离 monorepo）。

- 前端：Vue 3 + Vite + Pinia + Element Plus + ECharts（`xquant-web`）
- 后端：Spring Boot 3 + Java 17 + MyBatis-Plus + JWT（`xquant-server`）
- 数据库：MySQL 8.0，DML / DDL 脚本分离 + 版本化增量迁移

## 目录结构

```
xquant/
├── xquant-server/     # 后端（Maven 工程）
│   └── src/main/resources/sql/
│       └── RTDX_V.26.12.0_01/  # sql 下直接跟版本号，每版目录含 DDL/ 与 DML/
├── xquant-web/        # 前端（Vite 工程）
├── scripts/migrate.sh # 数据库迁移（schema_version 防重复执行）
├── deploy/            # 部署文件（sql/ 建库脚本、nginx 配置、systemd 服务、env 模板）
└── Jenkinsfile        # 传统部署流水线
```

## 本地开发启动

环境要求：JDK 17、Maven 3.9+、Node.js 18+、MySQL 8.0（本机 127.0.0.1:3306）

```bash
# 1. 初始化数据库（只需一次，输入 MySQL root 密码）
mysql -u root -p < deploy/sql/01_create_database.sql

# 2. 执行数据库版本脚本（建表 + 初始数据）
bash scripts/migrate.sh

# 3. 启动后端（端口 8080）
cd xquant-server && mvn spring-boot:run

# 4. 启动前端（端口 5173，已配置 /api 代理到 8080）
cd xquant-web && npm install && npm run dev
```

访问 <http://localhost:5173>，后台 <http://localhost:5173/admin>

- 初始管理员：`admin / XQuant@Init2026`（首次登录后请立即修改）
- 文件存储：阿里云 OSS，本地开发需设置环境变量 `ALIYUN_OSS_AK` / `ALIYUN_OSS_SK`（新开终端生效）

## 版本发布流程

版本命名：`RTDX_V.<年>.<月>.<主版本>_<当月序号>`，如 `RTDX_V.26.12.0_01`（2026 年 12 月第 1 版），之后逐月递增：`RTDX_V.27.01.0_01`、`RTDX_V.27.02.0_01`…

以 `RTDX_V.26.13.0_01` 为例：

1. 新建 `xquant-server/src/main/resources/sql/RTDX_V.26.13.0_01/`，内含两个子目录：
   - `DDL/`：结构变更脚本，如 `01_add_place_table.sql`
   - `DML/`：数据变更脚本，如 `01_init_place_dict.sql`
   
   执行时先 DDL 后 DML，目录内按文件名序号执行；只写增量，不改历史版本
2. 代码版本号同步升级（`pom.xml` / `package.json`）
3. 本地执行 `bash scripts/migrate.sh RTDX_V.26.13.0_01` 验证新脚本
4. 提交后由 Jenkins 流水线自动执行迁移与发布（`schema_version` 表保证不重复执行）

## 生产部署（传统方式）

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

Jenkins 端：配置 `deploy-ssh-key`、`mysql-password` 两个凭据，修改 `Jenkinsfile` 顶部的 `DEPLOY_HOST` / `DEPLOY_USER`，新建 Pipeline 指向本仓库即可。

## 常用命令

```bash
# 只执行某个版本的 SQL
bash scripts/migrate.sh RTDX_V.26.12.0_01

# 查看已执行的版本
mysql -u xquant -p xquant -e "SELECT * FROM schema_version"

# 后端打包
cd xquant-server && mvn clean package

# 前端构建
cd xquant-web && npm run build
```
