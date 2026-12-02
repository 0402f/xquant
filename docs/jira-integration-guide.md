# Jira × Jenkins 对接指南（Xquant）

> 状态：**2026-12-02 已打通并验证**（构建 #21 双向回写成功）
> 适用环境：Jira Cloud 站点 `<your-site>.atlassian.net`（空间 Xquant，Key=`XQUAN`）+ Jenkins `<jenkins-host>:8080`（任务 `xquant-dev`）

## 1. 打通后的效果

提交信息带工单号（如 `XQUAN-1`）→ push 到 Gitee → Jenkins 约 3 分钟内自动构建部署 → **构建记录与部署记录自动出现在该工单的「开发」页签**。

验证证据（构建 #21，2026-12-02 05:58 UTC，提交 39aca42）：

```
[ATLASSIAN CLOUD PLUGIN] jiraSendBuildInfo(<your-site>.atlassian.net):
  SUCCESS_BUILD_ACCEPTED ... buildNumber=21, issueKeys=["XQUAN-1"]
[ATLASSIAN CLOUD PLUGIN] jiraSendDeploymentInfo(<your-site>.atlassian.net):
  SUCCESS_DEPLOYMENT_ACCEPTED ... environmentId='xquant-test', deploymentSequenceNumber=21
部署完成: http://<deploy-host>/
```

## 2. 架构 / 链路

```
开发者 push（提交信息含 XQUAN-12 之类的工单号）
        │
        ▼
Gitee 仓库 0402f/xquant
        │  Jenkins pollSCM（H/3，约每 3 分钟轮询 master；
        │  内网 Jenkins 收不到 Gitee 云端 webhook，故用轮询）
        ▼
Jenkins <jenkins-host>:8080（任务 xquant-dev）
  1. 构建后端 Maven → 2. 构建前端 npm → 3. 数据库迁移（可选）
  4. 部署到测试服 <deploy-host> → 5. 健康检查
  6. post.always：
     · 从「上次成功构建..HEAD」的提交信息提取工单号（正则 [A-Z][A-Z0-9]+-\d+）
     · jiraSendBuildInfo    branch: <工单号>
     · jiraSendDeploymentInfo issueKeys: <工单号>（仅 test 模式）
        │  HTTPS 出网（JWT 签名；Secret 只在 Jenkins 凭据库）
        ▼
Jira Cloud 应用「Jenkins for Jira (Official)」的 webhook
        ▼
工单 XQUAN-… →「开发」页签：Builds 构建卡片 + Deployments 部署卡片
```

## 3. 做了哪些配置（一次性搭建记录）

### 3.1 Jira 侧

1. 注册 **Jira Cloud 免费版**站点 `https://<your-site>.atlassian.net`
   - 拼写注意：`<your-site>`，中间有 **g**。曾误写成 `<your-site>`，该子域不存在，插件会报 `FAILURE_SITE_NOT_FOUND`
2. 创建空间 **Xquant**（Scrum 模板、团队管理、开放访问），Key 最终为 **XQUAN**
3. 创建版本（如 `V.26.12.0_02`）。约定：**Jira 版本名 = Git tag 名**（如 `v26.12.0`），工单通过「修复版本」字段关联版本，发版时在版本页点「发布」
4. 安装市场应用 **Jenkins for Jira (Official)**，向导页得到三个值：
   - Site name：`<your-site>.atlassian.net`
   - Webhook URL：复制到 Jenkins 插件配置（只填在 Jenkins，不写入文档）
   - Secret：**只**存入 Jenkins 凭据 `jira-webhook-secret`（Secret text），不入库、不写文档/笔记
   - 向导页最后一步「Finish」在**首次成功回写之后**再点

### 3.2 Jenkins 侧

1. 安装插件 **atlassian-jira-software-cloud**（当前 2.0.5）
2. `Manage Jenkins → Atlassian Jira Software Cloud` 全局配置：
   - Site = `<your-site>.atlassian.net`
   - Webhook URL = Jira 向导页复制值
   - Credentials = `jira-webhook-secret`
   - Debug logging 开启（排障期；稳定后可关）
   - 配置持久化在 `/var/lib/jenkins/atl-jsw-global-configuration.xml`（注意文件名是配置 id，不是类名）
3. 流水线 `Jenkinsfile` 的 `post.always` 完成工单号提取与回写（见第 4 节）

### 3.3 网络链路修复（本次打通的关键排坑）

**现象**：site、Webhook、Secret 全部正确，插件仍报 `FAILURE_SITE_NOT_FOUND: Jira site ... cant be found`。

**根因**：插件每次回写前必须先 `GET https://<site>/_edge/tenant_info` 解析 cloudId（CloudIdResolver 无缓存，每次构建都请求），而插件 2.0.5 的 HTTP 超时**硬编码 5 秒**。境内服务器到 Atlassian CloudFront 默认边缘 IP（13.227.180.4）抖动严重——实测 10 次请求 7 次超时/极慢（成功的也要 2~3.7s），5 秒内拿不到响应就误报"站点找不到"。

**处置**：压测多个 CloudFront 边缘 IP 后，把最快最稳的一台钉进 Jenkins 服务器的 `/etc/hosts`：

```
<edge-ip> <your-site>.atlassian.net # xquant-jira-edge-pin
```

压测对照（每次连续 10 发，`curl --resolve ... /_edge/tenant_info --max-time 5`）：

| 边缘 IP | 成功率 | 成功平均耗时 |
|---|---|---|
| **<edge-ip>（已钉）** | **10/10** | **1.31s** |
| 13.32.157.22 | 10/10 | 2.18s |
| 13.227.180.51 | 5/10 | 2.36s |
| 13.227.180.4（默认解析） | 3/10 | 3.67s |

钉完后重启 Jenkins（清 JVM DNS 缓存），构建 #21 回写成功。

**注意事项**：
- CloudFront IP 会轮换。日后回写再报 `FAILURE_SITE_NOT_FOUND`，按 §6 重新测速换一个 IP 即可；删掉这行也会恢复自动解析。
- HTTPS 按域名校验证书，钉 IP 不影响安全性。
- 升级插件到 2.0.15 **无助于**此问题：其新增重试只覆盖「收到 HTTP 5xx 响应」的情况，超时异常直接抛出（javap 核实过），故维持 2.0.5。

### 3.4 git 插件变更集回归的绕行

git 插件 5.11.0 在本环境变更集（changeSet）偶发为空（`git rev-list --no-walk` 回归），因此工单号**不依赖变更集**，由流水线直接从提交信息提取并显式传参（`branch` 参数仅用于插件内部提取，不会展示在 Jira）。

## 4. 日常操作（如何使用）

### 4.1 提工单

Jira → 空间 Xquant → 创建（故事 / 缺陷 / Bug 等）→ 记住工单号 `XQUAN-N`；要进版本的在「修复版本」里选版本。

### 4.2 写提交（关键：带工单号）

```
fix(xquant): 修复首页轮播图闪屏 XQUAN-12
feat(xquant): 博客支持按标签筛选 XQUAN-13
```

- 工单号格式 `KEY-数字`，出现在提交信息任意位置即可（正则会忽略紧贴在字母数字后的片段）
- 一次提交可带多个工单号
- 不带工单号的提交：构建照常跑，仅跳过 Jira 回写（日志提示"提交信息中未找到 Jira 工单号"）

### 4.3 触发构建

- **自动**：push 到 master 后约 3 分钟内 pollSCM 拉取并触发
- **手动**：Jenkins → `xquant-dev` → Build with Parameters（`RUN_MODE=test` 等参数见任务页）
- **release 模式**：只归档发版产物并打 tag，不上报 Jira 部署（发版收据是 Git tag 与 Jira 版本）

### 4.4 查看回写结果

Jira → 工单 `XQUAN-N` →「开发」页签：

- **Builds**：任务名、构建号、成功/失败状态、点链接可跳回 Jenkins 构建页
- **Deployments**：环境 `test`（testing）、部署序号、状态、时间

## 5. 故障排查速查表

| 现象 | 可能原因 | 处置 |
|---|---|---|
| 回写报 `FAILURE_SITE_NOT_FOUND` | ①tenant_info 超时（网络抖动）②站点域名拼错 | 先确认拼写 `<your-site>`；再 `curl --max-time 5 https://<your-site>.atlassian.net/_edge/tenant_info` 测钉的 IP 是否连通，不通则按 §6 换 IP |
| 构建日志"提交信息中未找到 Jira 工单号" | 提交信息没带号，或两次成功构建之间的提交都没带号 | 按 §4.2 格式提交 |
| 开发页签看不到记录 | 插件配置失效 / 凭据失效 / 构建未成功 | 看构建日志 `[ATLASSIAN CLOUD PLUGIN]` 行；确认凭据 `jira-webhook-secret` 有效；开启 Debug logging |
| Jenkins 重启后插件配置丢失 | 配置曾只在内存未落盘 | 检查 `/var/lib/jenkins/atl-jsw-global-configuration.xml`；在 UI 重新 Save 一次 |
| push 后久不自动构建 | 轮询周期未到 / Jenkins 到 Gitee 的 SSH 异常 | 等 3 分钟或手动触发；检查 Jenkins SCM 轮询日志 |

## 6. 边缘 IP 重新测速（换 IP 时用）

在 Jenkins 服务器（<jenkins-host>）上执行，逐个候选 IP 连发 10 次：

```bash
S=<your-site>.atlassian.net
for IP in <候选IP1> <候选IP2>; do
  ok=0
  for i in $(seq 10); do
    c=$(curl -s --resolve "$S:443:$IP" -o /dev/null -w '%{http_code}' --max-time 5 "https://$S/_edge/tenant_info")
    [ "$c" = "200" ] && ok=$((ok+1))
  done
  echo "IP=$IP ok=$ok/10"
done
```

选成功率最高的一台更新 `/etc/hosts` 中 `xquant-jira-edge-pin` 那一行（`sudo` 编辑），然后 `sudo systemctl restart jenkins` 清 DNS 缓存。

## 7. 关键文件与凭据清单

| 项 | 位置 |
|---|---|
| 流水线定义（含 Jira 回写） | 仓库 [Jenkinsfile](../Jenkinsfile) 的 `post.always` |
| Jenkins 插件全局配置 | `/var/lib/jenkins/atl-jsw-global-configuration.xml`（<jenkins-host>） |
| Jira webhook 凭据 | Jenkins 凭据 `jira-webhook-secret`（Secret text，值只在凭据库） |
| 边缘 IP 固定 | `/etc/hosts`（<jenkins-host>），标记 `# xquant-jira-edge-pin` |
| CI/CD 完整手册 | [cicd-complete-guide.md](cicd-complete-guide.md) |
| Jenkins / 部署服务器搭建 | [jenkins-server-setup.md](jenkins-server-setup.md) / [deploy-server-setup.md](deploy-server-setup.md) |

## 8. 验证记录

- **2026-12-02 05:58 UTC，构建 #21**（提交 39aca42，提交信息含 XQUAN-1）：
  - 工单号提取：`XQUAN-1` ✅
  - 构建信息回写：`SUCCESS_BUILD_ACCEPTED`（buildNumber=21）✅
  - 部署信息回写：`SUCCESS_DEPLOYMENT_ACCEPTED`（environment=xquant-test，deploymentSequenceNumber=21）✅
  - 测试服部署与健康检查：`部署完成: http://<deploy-host>/` ✅
