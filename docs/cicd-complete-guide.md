# XQuant CI/CD 完整手册（Jenkins 自动部署）

> 状态：**已打通**（2026-12-01，构建 #4 全绿，45 秒完成发布）
> 线上地址：`http://<deploy-host>/` · 管理账号 `admin / XQuant@Init2026`
> 相关手册：`docs/jenkins-server-setup.md`（<jenkins-host> 构建机）、`docs/deploy-server-setup.md`（<deploy-host> 部署机）

## 1. 整体架构

```
开发者本机                        Jenkins 构建机 (<jenkins-host>)              部署服务器 (<deploy-host>)
───────────                      ────────────────────────────────             ────────────────────────────
git push ──> Gitee 私有仓库 ──>  ① 拉取代码 (git-ssh-key)
                                 ② Maven 打包 jar / Node 构建 dist
                                 ③ SSH 推送到 <deploy-host> (deploy-ssh-key) ──────>  /data/xquant/server/xquant-server.jar
                                       ④ 数据库迁移 (mysql-password) ─>  MySQL xquant 库
                                       ⑤ systemd 重启 xquant-server
                                       ⑥ 前端 dist 解压到 /data/xquant/web + reload nginx
                                 ⑦ 健康检查 http://127.0.0.1:8080/actuator/health
```

| 组件 | 位置 | 说明 |
|---|---|---|
| Jenkins | `http://<jenkins-host>:8080` | 任务名 **`xquant-pipeline`**，Pipeline script from SCM |
| 代码仓库 | `https://github.com/0402f/xquant.git` | 分支 `master`，脚本路径 `Jenkinsfile` |
| 构建环境 | <jenkins-host>：Maven 3.8.7、Node v22.20.0/npm 10.9.3、Java 21、git | 以 `jenkins` 服务用户运行 |
| 部署目标 | <deploy-host>：JDK 17、MySQL 8.0.46、Nginx 1.24 | 部署用户 `dev`，服务用户 `xquant` |
| 站点目录 | `<deploy-host>:/data/xquant/{server,web,uploads}` | 环境变量 `/etc/xquant/xquant.env` |

## 2. 服务器与账号速查

| 服务器 | SSH | 用户/密码 | 关键服务 |
|---|---|---|---|
| Jenkins | `ssh jenkis@<jenkins-host>` | `jenkis` / `<jenkins-password>`（sudo 同密码） | Jenkins 服务以 **`jenkins`** 用户运行（注意拼写差一个 n） |
| 部署机 | `ssh dev@<deploy-host>` | `dev` / `<deploy-password>`（sudo 同密码） | MySQL `root/<root-password>`，应用账号 `xquant/change-me` |

## 3. 已完成的配置清单（打通时做过什么）

### 3.1 Jenkins 凭据（三件套）

| 凭据 ID | 类型 | 内容 | 用途 |
|---|---|---|---|
| `deploy-ssh-key` | SSH Username with private key | Username=`dev`，私钥为 <jenkins-host> 上 `~/.ssh/deploy_key` | 部署阶段免密 SSH 到 <deploy-host> |
| `mysql-password` | Secret text | `change-me` | 迁移脚本连 MySQL |
| `git-ssh-key` | SSH Username with private key | Username=`git`，私钥为本地 `~/.ssh/git_deploy_key` | 拉取 Gitee 私有库 |

### 3.2 密钥与信任关系

- 部署密钥对：jenkis@<jenkins-host> 的 `~/.ssh/deploy_key`（公钥已入 dev@<deploy-host> `authorized_keys`）
- Gitee 主机指纹已写入 **`jenkins` 服务用户** 的 `/var/lib/jenkins/.ssh/known_hosts`（登录用户 `jenkis` 的不算数）
- 免密 sudo（<deploy-host>，`/etc/sudoers.d/xquant-deploy`）：`dev` 可免密执行 `systemctl restart xquant-server`、`systemctl reload/start nginx`

### 3.3 Jenkins 插件

- **SSH Agent**（部署阶段 `sshagent` 步骤依赖，后装）

### 3.4 构建机镜像（jenkins 服务用户生效）

- Maven：`/var/lib/jenkins/.m2/settings.xml` → 阿里云 central 镜像
- npm：`/var/lib/jenkins/.npmrc` → `https://registry.npmmirror.com`
- 登录用户 `jenkis` 的同名配置也存在（`/home/jenkis/`），但构建实际用 `jenkins` 用户的

### 3.5 Jenkinsfile 关键项（仓库根目录）

- `DEPLOY_HOST = '<deploy-host>'`、`DEPLOY_USER = 'dev'`（提交 a8a6a30）
- 阶段：后端构建 → 前端构建 → 数据库迁移 → 部署后端 → 部署前端 → 健康检查

### 3.6 部署机侧（详见 deploy-server-setup.md）

- 目录 `/data/xquant/{server,web,uploads}`，属主：`server/uploads` 为 `xquant:xquant`，`web` 为 `dev:xquant`（tar 解压需要）
- systemd 单元 `/etc/systemd/system/xquant-server.service`（User=xquant，EnvironmentFile=/etc/xquant/xquant.env）
- Nginx 站点 `/etc/nginx/conf.d/xquant.conf`（/api 反代 8080、/uploads 直读、SPA 回退）

## 4. 日常使用

### 4.1 标准发布流程

1. 本地改代码 → `git push origin master`
2. Jenkins 打开 `xquant-pipeline` → **Build with Parameters** → 构建（首次构建后参数入口才出现）
3. 约 45 秒完成，Post 阶段输出 `部署完成: http://<deploy-host>/`
4. 浏览器验证站点，`admin / XQuant@Init2026` 登录

### 4.2 构建参数说明

| 参数 | 默认 | 说明 |
|---|---|---|
| `RUN_DB_MIGRATE` | true | 是否执行数据库增量脚本（已执行过的版本自动跳过） |
| `TARGET_VERSION` | 空 | 只执行指定版本，如 `RTDX_V.26.12.0_01`；留空=全部未执行版本 |
| `SKIP_TESTS` | false | 跳过后端测试 |

### 4.3 新增数据库版本（后续开发常用）

1. 后端资源目录新建 `xquant-server/src/main/resources/sql/RTDX_V.<年>.<月>.<序号>_<月内序号>/`
2. 里面放 `DDL/*.sql`（先执行）和 `DML/*.sql`（后执行，按文件名排序）
3. push 后在 Jenkins 点构建，迁移阶段自动执行并记录到 `schema_version` 表

### 4.4 回滚后端

部署后端阶段每次会把旧 jar 备份为 `xquant-server.jar.bak`：

```bash
ssh dev@<deploy-host>
cd /data/xquant/server
cp xquant-server.jar.bak xquant-server.jar
sudo systemctl restart xquant-server
```

### 4.5 常用日志

```bash
# Jenkins（<jenkins-host>）
tail -f /var/log/jenkins/jenkins.log

# 后端服务（<deploy-host>）
sudo journalctl -u xquant-server -f

# Nginx / MySQL（<deploy-host>）
tail -f /var/log/nginx/error.log
tail -f /var/log/mysql/error.log
```

## 5. 上线验证记录（2026-12-01 · 构建 #4）

| 验证项 | 结果 |
|---|---|
| 各阶段耗时 | Checkout 0.9s → 后端 7s → 前端 21s → 迁移 2s → 部署后端 2s → 部署前端 2s → 健康检查 6s |
| xquant-server 服务 | active，监听 :8080 |
| 后端健康 | `{"status":"UP"}` |
| 前端 | `GET /` → 200（index.html + assets） |
| 数据库 | `schema_version` 含 `RTDX_V.26.12.0_01`，8 张表 |
| 登录接口 | admin 登录返回 JWT |

## 6. 排坑记录（踩过的坑）

| 现象 | 原因 | 解决 |
|---|---|---|
| `No such DSL method 'sshagent'` | 缺 SSH Agent 插件 | 插件管理安装 SSH Agent，热加载生效 |
| 配置页报 `No ED25519 host key is known for gitee.com` | 构建以 `jenkins` 用户跑，其 known_hosts 没有 gitee.com | `ssh-keyscan gitee.com` 写入 `/var/lib/jenkins/.ssh/known_hosts` |
| 部署前端 `tar: Cannot utime/chmod: Operation not permitted` | `/data/xquant/web` 属主 xquant，dev 解压时改不了目录元数据 | `chown -R dev:xquant /data/xquant/web` |
| 迁移阶段 `connect to host <deploy-host>: No route to host` | Jenkinsfile 还是占位符 <deploy-host>/deploy | 改为 `<deploy-host>`/`dev` 并 push（a8a6a30） |
| 改了 jenkis 用户的镜像但构建仍然慢 | 构建用户是 `jenkins` 不是 `jenkis` | 镜像配置放 `/var/lib/jenkins/` 下 |
| 本机 Windows 下 ssh/scp 偶发 exit 127 | Git Bash 自带 MSYS ssh 失效 | 用 `C:/Windows/System32/OpenSSH/ssh.exe`（已配 `~/.ssh/your_key` 密钥免密） |

## 7. 凭据安全备注

- 本次打通过程中，部署私钥与 Gitee 私钥均曾在实验沟通中明文传递，仅限内网实验环境使用
- 上生产前建议：轮换两把密钥、Gitee 改用只读部署公钥、Jenkins 凭据重新录入
- Gitee / Jenkins 账号密码不写入任何仓库文件（本仓库也不存在明文密码文件）

## 8. 可选增强（尚未配置）

1. **push 自动触发**：Jenkins 装 Gitee 插件 → 任务里勾 `Gitee webhook` 触发器 → Gitee 仓库设置 Webhook 指向 Jenkins 生成的 URL（注意任务改名会变 URL，先定名再配）
2. **构建失败通知**：邮件/钉钉插件
3. **多分支流水线**：改为 Multibranch Pipeline，功能分支自动出任务
