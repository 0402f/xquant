# XQuant Jenkins 构建服务器手册

> 服务器：`<jenkins-host>`（Ubuntu 24.04.5 LTS，主机名 jenkis-vm）
> 操作日期：2026-12-01 · apt 源已统一为阿里云镜像 `https://mirrors.aliyun.com/ubuntu/`

## 1. 服务器访问

| 项 | 值 |
|---|---|
| SSH | `ssh jenkis@<jenkins-host>`，端口 22 |
| 普通用户 | `jenkis` / `<jenkins-password>`（可 sudo，密码同上） |
| root | 密码 `<root-password>`（SSH 直登禁用，经 `jenkis` + `sudo` 提权） |
| Jenkins | `http://<jenkins-host>:8080`，版本 2.580.3，`JENKINS_HOME=/var/lib/jenkins` |

## 2. 本次安装/变更清单（2026-12-01）

| 项 | 内容 |
|---|---|
| Maven | 3.8.7（apt 安装，用于后端 `mvn package`） |
| Node.js | v22.20.0（npmmirror 二进制包，用于前端 Vite 构建） |
| npm | 10.9.3（随 Node 附带） |
| npm 镜像 | `https://registry.npmmirror.com`（jenkis 用户的 `~/.npmrc`） |
| Maven 镜像 | 阿里云 central 镜像（`/home/jenkis/.m2/settings.xml`） |
| apt 源 | 由官方源统一替换为阿里云源 |
| SSH 密钥 | 运维公钥 `your-key` 已加入 `/home/jenkis/.ssh/authorized_keys` |

## 3. 安装目录速查

| 软件 | 版本 | 可执行文件 | 安装目录 | 说明 |
|---|---|---|---|---|
| OpenJDK | 21.0.13.1 | `/usr/bin/java` | `/usr/lib/jvm/java-21-openjdk-amd64` | Jenkins 本体与 Maven 构建共用 |
| Maven | 3.8.7 | `/usr/bin/mvn` | apt 管理（配置 `/etc/maven/`） | 全局镜像在用户级 `~/.m2/settings.xml` |
| Node.js | v22.20.0 | `/usr/local/bin/node` | `/opt/node-v22.20.0-linux-x64` | `/usr/local/node` 为 symlink，升级只需换链接 |
| npm / npx | 10.9.3 | `/usr/local/bin/npm`、`/usr/local/bin/npx` | 随 Node | — |
| Jenkins | 2.580.3 | `/usr/share/java/jenkins.war` | `JENKINS_HOME=/var/lib/jenkins` | systemd 服务名 `jenkins`，端口 8080 |

## 4. 镜像配置文件

**Maven**（`/home/jenkis/.m2/settings.xml`）：

```xml
<settings xmlns="http://maven.apache.org/SETTINGS/1.0.0">
  <mirrors>
    <mirror>
      <id>aliyun</id>
      <mirrorOf>central</mirrorOf>
      <name>Aliyun Central</name>
      <url>https://maven.aliyun.com/repository/public</url>
    </mirror>
  </mirrors>
</settings>
```

**npm**（`/home/jenkis/.npmrc`，由 `npm config set registry https://registry.npmmirror.com` 生成）。

修改后验证：

```bash
mvn -v | head -1                       # Apache Maven 3.8.7
node -v && npm -v                      # v22.20.0 / 10.9.3
npm config get registry                # https://registry.npmmirror.com
```

## 5. 从本机（Windows）连接

本机密钥 `~/.ssh/your_key` 已授权登录本服务器（`~/.ssh/config` 亦已配置 Host 块）。
注意：本机 Git Bash 自带的 MSYS `ssh` 会偶发静默失效（exit 127），**请使用 Windows 自带 OpenSSH**：

```powershell
& "C:\Windows\System32\OpenSSH\ssh.exe" -i C:\Users\<you>\.ssh\your_key jenkis@<jenkins-host>
```

单纯密码登录（保底）：`ssh jenkis@<jenkins-host>`，密码 `<jenkins-password>`。

## 6. 服务与日常命令

```bash
sudo systemctl status jenkins          # Jenkins 状态
sudo systemctl restart jenkins         # 重启 Jenkins
tail -f /var/log/jenkins/jenkins.log   # 查看日志（或 journalctl -u jenkins -f）
ls /var/lib/jenkins/workspace          # 构建工作区
sudo apt-get update && sudo apt-get install -y <pkg>   # 装新工具（源已是阿里云）
```

Node 升级方式（换版本时）：下载新版本解压到 `/opt/` 后，把 `/usr/local/node` 指向新目录即可，`/usr/local/bin` 的链接无需改动。

## 7. 构建链路剩余配置（在 Jenkins 界面完成）

流水线需要的凭据与任务配置见仓库 `docs/deploy-server-setup.md` 第 6 节及项目对话记录，概要：

1. 凭据 `deploy-ssh-key`（SSH 私钥，用户名 `dev`，用于部署到 <deploy-host>）
2. 凭据 `mysql-password`（Secret text，值 `change-me`）
3. 凭据 `git-ssh-key`（Gitee 仓库拉取用）
4. 新建 Pipeline 任务，指向 `https://github.com/0402f/xquant.git`，脚本路径 `Jenkinsfile`

## 8. Jira Cloud 回写（2026-12-02 接入）

将构建与部署结果回写到 Jira 工单的「开发」页签。

| 项 | 值 |
|---|---|
| Jira 站点 | `https://<your-site>.atlassian.net`（空间 `Xquant`，Key `XQUAN`） |
| Jira 侧应用 | Jenkins for Jira (Official)，连接名 `xquant-jenkins` |
| Jenkins 插件 | Atlassian Jira Software Cloud（`atlassian-jira-software-cloud`） |
| Jenkins 凭据 | `jira-webhook-secret`（Secret text，Jira 向导生成的 Secret） |
| 站点配置 | Manage Jenkins → Atlassian Jira Software Cloud：site=`<your-site>.atlassian.net` + webhook URL + 上述凭据 |

流水线行为（`Jenkinsfile` 的 post.always）：

- 从「上次成功构建..HEAD」的提交信息中提取工单号（正则 `[A-Z][A-Z0-9]+-\d+`）；
  找到工单号才回写，否则跳过并输出提示日志
- `jiraSendBuildInfo branch: <工单号>`：构建结束上报构建结果
  （`branch` 参数在插件内部仅用于提取工单号，不会展示在 Jira）
- `jiraSendDeploymentInfo environmentId: 'xquant-test', environmentName: 'test', environmentType: 'testing', issueKeys: <工单号>`：test 模式部署后上报测试环境部署事件（release 模式只归档不部署，不上报）

团队约定：**提交信息带上工单号**（如 `fix(xquant): 修复登录超时 XQUAN-12`）。

已知问题与对策：git 插件 5.11.0 存在变更集（changeSet）偶发为空的回归，构建日志中表现为 `git rev-list --no-walk <旧提交>` 且 Jenkins 界面看不到变更列表。因此工单号**不依赖 changeSet**，而是由流水线直接读 `git log` 提取并显式传给插件，规避该问题。

注意：任务已启用 Poll SCM（`H/3`，约每 3 分钟轮询 master），推送后自动触发构建并回写 Jira。内网 Jenkins 无法接收 Gitee 云端 webhook，故用轮询替代。
