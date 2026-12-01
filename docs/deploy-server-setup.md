# XQuant 部署服务器安装手册

> 服务器：`<deploy-host>`（Ubuntu 24.04.5 LTS，x86_64，主机名 ubuntu-server）
> 安装日期：2026-12-01 · apt 源已切换为阿里云镜像 `https://mirrors.aliyun.com/ubuntu/`

## 1. 服务器访问

| 项 | 值 |
|---|---|
| SSH | `ssh dev@<deploy-host>`，端口 22 |
| 普通用户 | `dev` / `<deploy-password>`（可 sudo，密码同上） |
| root | 密码 `<root-password>`（SSH 直登默认禁用，经 `dev` + `sudo` 提权） |

## 2. 软件安装目录速查

| 软件 | 版本 | 可执行文件 | 安装/配置目录 | 数据/日志目录 |
|---|---|---|---|---|
| OpenJDK 17 | 17.0.21.1 | `/usr/bin/java`、`/usr/bin/javac` | `/usr/lib/jvm/java-17-openjdk-amd64` | — |
| MySQL | 8.0.46 | `/usr/bin/mysql`（客户端）、`/usr/sbin/mysqld`（服务端） | 配置 `/etc/mysql/`（主配置 `mysql.conf.d/mysqld.cnf`） | 数据 `/var/lib/mysql/`；错误日志 `/var/log/mysql/error.log` |
| Nginx | 1.24.0 | `/usr/sbin/nginx` | 配置 `/etc/nginx/`（站点 `/etc/nginx/conf.d/xquant.conf`） | 日志 `/var/log/nginx/{access,error}.log` |
| 辅助工具 | — | `git` `unzip` `rsync` `vim` `curl` `wget` `lsof` | — | — |

均为 apt 安装（`/usr` 前缀），无独立安装包目录。三个服务（mysql / nginx / xquant-server）均已 **enable 开机自启**。

## 3. MySQL 账号与连接

| 账号 | 密码 | 来源 | 用途 |
|---|---|---|---|
| `root@localhost` / `root@'%'` | `<root-password>` | 本次设置 | 管理员，可远程连接（认证插件 `mysql_native_password`，兼容 Navicat 等老客户端） |
| `xquant@localhost` / `xquant@'%'` | `change-me` | `deploy/sql/01_create_database.sql` | 应用账号，仅授权 `xquant` 库；Jenkins 凭据 `mysql-password` 填此值 |

- 监听：`0.0.0.0:3306`（已开启远程访问，本机已验证 3306 端口连通）
- 数据库 `xquant` 已创建（utf8mb4），表结构留待首次部署时由 `scripts/migrate.sh` 迁移
- 注意：root 改为密码认证后，`sudo mysql` 免密方式失效，请用 `mysql -uroot -p`

## 4. 为部署预置的内容（对应 Jenkinsfile 约定）

| 路径 | 说明 |
|---|---|
| `/data/xquant/server` | 后端 jar 目录（`xquant-server.jar`），属主 `xquant:xquant`，2775 |
| `/data/xquant/web` | 前端静态文件目录，属主 `xquant:xquant`，2775 |
| `/data/xquant/uploads` | 上传文件目录，属主 `xquant:xquant`，2775 |
| `/etc/xquant/xquant.env` | 后端环境变量（DB 账号、`UPLOAD_DIR`、随机 `JWT_SECRET`），权限 600 root |
| `/etc/systemd/system/xquant-server.service` | 后端服务单元，以 `xquant` 用户运行，已 enable（jar 部署前不会启动） |
| `/etc/sudoers.d/xquant-deploy` | `dev` 用户免密执行：`systemctl restart xquant-server`、`systemctl reload/start nginx` |
| `/etc/nginx/conf.d/xquant.conf` | 站点配置：静态根 `/data/xquant/web`、`/api/` 反代 `127.0.0.1:8080`、`/uploads/` 直读磁盘、SPA 回退 |

系统用户 `xquant`（nologin）已创建，`dev` 已加入 `xquant` 组（组权限对**新 SSH 会话**生效）。
当前访问 `http://<deploy-host>/` 返回 403、`/api/` 返回 502 属**预期**（前端/后端尚未部署）。

## 5. 常用运维命令

```bash
# 服务状态 / 启停
sudo systemctl status mysql nginx xquant-server
sudo systemctl restart mysql
sudo systemctl reload nginx          # 改配置后用 reload，先 nginx -t 检查语法
sudo systemctl restart xquant-server

# 查看日志
tail -f /var/log/mysql/error.log
tail -f /var/log/nginx/error.log
sudo journalctl -u xquant-server -f

# MySQL 登录
mysql -uroot -p                # root
mysql -uxquant -pchange-me xquant

# 修改配置后生效
sudo nginx -t && sudo systemctl reload nginx
sudo systemctl daemon-reload         # 改 systemd unit 后
```

## 6. 与 Jenkins 打通：还差 3 步（在 Jenkins 侧完成）

1. **修改 Jenkinsfile 占位符**（仓库根目录 `Jenkinsfile` 第 29-30 行）：
   - `DEPLOY_HOST = '<deploy-host>'`
   - `DEPLOY_USER = 'dev'`
2. **配置 SSH 凭据 `deploy-ssh-key`**：在 Jenkins 服务器上 `ssh-keygen` 生成密钥对，把公钥追加到本机 `/home/dev/.ssh/authorized_keys`（`dev` → `mkdir -p ~/.ssh && chmod 700 ~/.ssh`，公钥写入后 `chmod 600 ~/.ssh/authorized_keys`）。
3. **配置凭据 `mysql-password`**：类型 Secret text，值 `change-me`（与 `/etc/xquant/xquant.env` 中 `DB_PASSWORD` 一致；如需改密码，两处 + MySQL 用户三处同步改）。

可选：修改 `/etc/xquant/xquant.env` 前先备份；Jenkins 首次部署会自动建目录、跑迁移、重启服务。

## 7. 安全提示（实验环境）

- root 允许任意主机密码登录 MySQL，仅适合内网实验；上公网前请限制为 `root@localhost` 或指定网段
- `dev`/root 密码均为 6 位数字，仅限实验环境
- 服务器防火墙（ufw）处于关闭状态；22/80/3306 端口对内网开放
