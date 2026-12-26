// ============================================================
// XQuant Jenkins 流水线 v2（传统部署：jar + systemd + nginx）
//
// 两种运行模式（RUN_MODE）:
//   test    = 构建 + 迁移数据库 + 部署到测试环境 + 健康检查
//   release = 跑测试、构建、自动生成版本号并打 git tag 推送到远端仓库、
//             打包归档到 <deploy-host>:/data/releases/xquant/<版本>/
//             （不部署、不动数据库；开发无需自己打 tag）
//
// 版本号规则（自动计算，无需人工介入）:
//   v<yy.MM>.<当月序号>，如 v26.12.0、v26.12.1；新月份从 .0 重新开始。
//   tag 由流水线在归档成功后推送，代表"该版本已完整归档"。
//
// 依赖凭据（Jenkins 全局）:
//   deploy-ssh-key        部署服务器 SSH 私钥（dev@<deploy-host>）
//   mysql-password        部署服务器 MySQL xquant 账号密码
//   git-ssh-key           Git 仓库读写密钥（拉取 tags、推送版本 tag）
//
// Jira 回写（可选，需在 Jenkins 配置 Atlassian Jira Software Cloud 站点连接）:
//   提交信息带工单号（如 XQUAN-1）时，构建结果与测试环境部署记录
//   自动回写到对应 Jira 工单的开发页签。
//   注意：git 插件 5.11 存在变更集偶发为空的回归，因此工单号不依赖 changeSet，
//   而是从「上次成功构建..HEAD」的提交信息中直接提取（见 post.always）。
// 使用前请按实际环境修改下方 environment 中的 DEPLOY_HOST / DEPLOY_USER
// 以及 sshagent / withCredentials 中的凭据 ID。
// ============================================================
pipeline {
    agent any

    options {
        timestamps()
        disableConcurrentBuilds()
        buildDiscarder(logRotator(numToKeepStr: '20'))
    }

    // 内网 Jenkins 无法接收云端 webhook，用轮询检测 master 变更自动构建；
    // 由变更触发的构建才会生成 changeSet（Jira 回写依赖它提取工单号）。
    triggers {
        pollSCM('H/3 * * * *')
    }

    parameters {
        choice(name: 'RUN_MODE', choices: ['test', 'release'],
               description: 'test = 构建并部署到测试环境；release = 只打包归档并自动打版本 tag（不部署、不动数据库）')
        choice(name: 'BUILD_TARGET', choices: ['全部', '仅后端', '仅前端'],
               description: '构建范围')
        booleanParam(name: 'SKIP_TESTS', defaultValue: false,
               description: '跳过后端测试（仅 test 模式有效；release 模式强制执行测试）')
        booleanParam(name: 'RUN_DB_MIGRATE', defaultValue: true,
               description: '部署前执行数据库增量脚本（仅 test 模式有效，已执行过的版本会自动跳过）')
        string(name: 'TARGET_VERSION', defaultValue: '',
               description: '只执行指定版本 SQL（仅 test 模式有效，如 RTDX_V.26.12.0_01，留空 = 全部未执行版本）')
    }

    environment {
        DEPLOY_HOST  = '<deploy-host>'
        DEPLOY_USER  = 'dev'
        SERVER_HOME  = '/data/xquant/server'
        WEB_HOME     = '/data/xquant/web'
        UPLOAD_HOME  = '/data/xquant/uploads'
        RELEASE_HOME = '/data/releases/xquant'

        IS_RELEASE     = "${params.RUN_MODE == 'release' ? '1' : '0'}"
        BUILD_BACKEND  = "${params.BUILD_TARGET != '仅前端' ? '1' : '0'}"
        BUILD_FRONTEND = "${params.BUILD_TARGET != '仅后端' ? '1' : '0'}"
        RUN_TESTS      = "${params.RUN_MODE == 'release' || !params.SKIP_TESTS ? '1' : '0'}"
    }

    stages {
        stage('后端构建') {
            when { expression { env.BUILD_BACKEND == '1' } }
            steps {
                dir('xquant-server') {
                    sh "mvn -B clean package ${env.RUN_TESTS == '1' ? '' : '-DskipTests'}"
                }
            }
        }

        stage('前端构建') {
            when { expression { env.BUILD_FRONTEND == '1' } }
            steps {
                dir('xquant-web') {
                    sh 'npm ci || npm install'
                    sh 'npm run build'
                }
            }
        }

        stage('数据库迁移') {
            when { expression { env.IS_RELEASE == '0' && params.RUN_DB_MIGRATE } }
            steps {
                withCredentials([string(credentialsId: 'mysql-password', variable: 'MYSQL_PWD_CRED')]) {
                    sshagent(credentials: ['deploy-ssh-key']) {
                        sh '''
                            tar czf /tmp/xquant-migrate.tar.gz scripts xquant-server/src/main/resources/sql
                            ssh -o StrictHostKeyChecking=no "${DEPLOY_USER}@${DEPLOY_HOST}" \
                                "rm -rf /tmp/xquant-migrate-tmp && mkdir -p /tmp/xquant-migrate-tmp"
                            scp -o StrictHostKeyChecking=no /tmp/xquant-migrate.tar.gz "${DEPLOY_USER}@${DEPLOY_HOST}:/tmp/"
                            ssh -o StrictHostKeyChecking=no "${DEPLOY_USER}@${DEPLOY_HOST}" \
                                "tar xzf /tmp/xquant-migrate.tar.gz -C /tmp/xquant-migrate-tmp"
                            ssh -o StrictHostKeyChecking=no "${DEPLOY_USER}@${DEPLOY_HOST}" \
                                "cd /tmp/xquant-migrate-tmp && MYSQL_HOST=127.0.0.1 MYSQL_USER=xquant MYSQL_PASSWORD='${MYSQL_PWD_CRED}' bash scripts/migrate.sh ${TARGET_VERSION}"
                        '''
                    }
                }
            }
        }

        stage('部署后端') {
            when { expression { env.IS_RELEASE == '0' && env.BUILD_BACKEND == '1' } }
            steps {
                sshagent(credentials: ['deploy-ssh-key']) {
                    sh '''
                        ssh -o StrictHostKeyChecking=no "${DEPLOY_USER}@${DEPLOY_HOST}" \
                            "mkdir -p ${SERVER_HOME} ${UPLOAD_HOME} && \
                             [ -f ${SERVER_HOME}/xquant-server.jar ] && \
                             cp ${SERVER_HOME}/xquant-server.jar ${SERVER_HOME}/xquant-server.jar.bak || true"
                        scp -o StrictHostKeyChecking=no xquant-server/target/xquant-server.jar \
                            "${DEPLOY_USER}@${DEPLOY_HOST}:${SERVER_HOME}/xquant-server.jar.new"
                        ssh -o StrictHostKeyChecking=no "${DEPLOY_USER}@${DEPLOY_HOST}" \
                            "mv ${SERVER_HOME}/xquant-server.jar.new ${SERVER_HOME}/xquant-server.jar && \
                             sudo systemctl restart xquant-server"
                    '''
                }
            }
        }

        stage('部署前端') {
            when { expression { env.IS_RELEASE == '0' && env.BUILD_FRONTEND == '1' } }
            steps {
                sshagent(credentials: ['deploy-ssh-key']) {
                    sh '''
                        cd xquant-web && tar czf /tmp/xquant-web-dist.tar.gz -C dist .
                        ssh -o StrictHostKeyChecking=no "${DEPLOY_USER}@${DEPLOY_HOST}" "mkdir -p ${WEB_HOME}"
                        scp -o StrictHostKeyChecking=no /tmp/xquant-web-dist.tar.gz "${DEPLOY_USER}@${DEPLOY_HOST}:/tmp/"
                        ssh -o StrictHostKeyChecking=no "${DEPLOY_USER}@${DEPLOY_HOST}" \
                            "tar xzf /tmp/xquant-web-dist.tar.gz -C ${WEB_HOME} && rm -f /tmp/xquant-web-dist.tar.gz"
                        ssh -o StrictHostKeyChecking=no "${DEPLOY_USER}@${DEPLOY_HOST}" "sudo systemctl reload nginx || sudo systemctl start nginx"
                    '''
                }
            }
        }

        stage('健康检查') {
            when { expression { env.IS_RELEASE == '0' } }
            steps {
                sshagent(credentials: ['deploy-ssh-key']) {
                    sh '''
                        if [ "${BUILD_BACKEND}" = "1" ]; then
                            for i in $(seq 1 10); do
                                if ssh -o StrictHostKeyChecking=no "${DEPLOY_USER}@${DEPLOY_HOST}" \
                                    "curl -sf http://127.0.0.1:8080/actuator/health"; then
                                    echo "后端服务健康"
                                    exit 0
                                fi
                                echo "第 $i 次检查未就绪，5 秒后重试…"
                                sleep 5
                            done
                            echo "健康检查失败" && exit 1
                        else
                            ssh -o StrictHostKeyChecking=no "${DEPLOY_USER}@${DEPLOY_HOST}" \
                                "curl -sf -o /dev/null -w '前端页面 HTTP %{http_code}\\n' http://127.0.0.1/"
                        fi
                    '''
                }
            }
        }

        // ---------------- release 专属阶段 ----------------

        stage('计算版本号') {
            when { expression { env.IS_RELEASE == '1' } }
            steps {
                sshagent(credentials: ['git-ssh-key']) {
                    script {
                        env.RELEASE_TAG = sh(script: '''
                            set -e
                            git fetch --tags --force origin >/dev/null 2>&1 || true
                            YM=$(date +%y.%m)
                            LATEST=$(git tag -l "v${YM}.*" --sort=-v:refname | head -n1)
                            if [ -z "$LATEST" ]; then
                                SEQ=0
                            else
                                SEQ=$(( ${LATEST##*.} + 1 ))
                            fi
                            NEW_TAG="v${YM}.${SEQ}"
                            if [ -n "$(git ls-remote --tags origin "refs/tags/${NEW_TAG}")" ]; then
                                echo "[ERROR] 版本标签已存在: ${NEW_TAG}" >&2
                                exit 1
                            fi
                            echo "$NEW_TAG"
                        ''', returnStdout: true).trim()
                        env.GIT_FULL_SHA = sh(script: 'git rev-parse HEAD', returnStdout: true).trim()
                        currentBuild.description = "release ${env.RELEASE_TAG}"
                        echo "本次发布版本号: ${env.RELEASE_TAG} (commit ${env.GIT_FULL_SHA})"
                    }
                }
            }
        }

        stage('打包归档') {
            when { expression { env.IS_RELEASE == '1' } }
            steps {
                sshagent(credentials: ['deploy-ssh-key']) {
                    sh '''
                        set -e
                        REL_DIR="release-out/${RELEASE_TAG}"
                        rm -rf release-out
                        mkdir -p "$REL_DIR"

                        if [ "${BUILD_BACKEND}" = "1" ]; then
                            cp xquant-server/target/xquant-server.jar "$REL_DIR/"
                        fi
                        if [ "${BUILD_FRONTEND}" = "1" ]; then
                            tar czf "$REL_DIR/xquant-web.tar.gz" -C xquant-web/dist .
                        fi
                        cp -r xquant-server/src/main/resources/sql "$REL_DIR/sql"

                        cat > "$REL_DIR/BUILD_INFO.txt" <<EOF
项目:         xquant
版本号:       ${RELEASE_TAG}
构建号:       ${BUILD_NUMBER}
构建模式:     release
构建目标:     ${BUILD_TARGET}
分支:         ${GIT_BRANCH}
提交:         ${GIT_FULL_SHA}
构建时间:     $(date '+%Y-%m-%d %H:%M:%S %Z')
Jenkins 任务: ${JOB_NAME} #${BUILD_NUMBER}
EOF

                        (cd "$REL_DIR" && find . -type f ! -name 'sha256sum.txt' -print0 \
                            | sort -z | xargs -0 sha256sum > sha256sum.txt)

                        ssh -o StrictHostKeyChecking=no "${DEPLOY_USER}@${DEPLOY_HOST}" \
                            "mkdir -p ${RELEASE_HOME}/${RELEASE_TAG}"
                        scp -o StrictHostKeyChecking=no -r release-out/${RELEASE_TAG}/* \
                            "${DEPLOY_USER}@${DEPLOY_HOST}:${RELEASE_HOME}/${RELEASE_TAG}/"
                        echo "归档完成: ${DEPLOY_HOST}:${RELEASE_HOME}/${RELEASE_TAG}/"
                    '''
                }
                archiveArtifacts artifacts: 'release-out/**', fingerprint: true
            }
        }

        stage('推送版本标签') {
            when { expression { env.IS_RELEASE == '1' } }
            steps {
                sshagent(credentials: ['git-ssh-key']) {
                    sh '''
                        set -e
                        git config user.name "jenkins-ci"
                        git config user.email "jenkins-ci@xquant.local"
                        git tag -a "${RELEASE_TAG}" -m "xquant release ${RELEASE_TAG} (Jenkins build #${BUILD_NUMBER}, commit ${GIT_FULL_SHA})"
                        git push origin "refs/tags/${RELEASE_TAG}"
                        echo "版本标签已推送: ${RELEASE_TAG}"
                    '''
                }
            }
        }
    }

    post {
        always {
            script {
                // git 插件 5.11 的变更集偶发为空（rev-list 回归），
                // 改为从本次构建涉及的提交信息中直接提取 Jira 工单号（约定如 XQUAN-1）
                def issueKeys = []
                try {
                    def lastBuilt = env.GIT_PREVIOUS_SUCCESSFUL_COMMIT
                    def logRange = lastBuilt ? "${lastBuilt}..${env.GIT_COMMIT}" : '-1'
                    def commits = sh(script: "git log ${logRange} --pretty=%B", returnStdout: true).trim()
                    def matcher = commits =~ /(?<![A-Za-z0-9])[A-Z][A-Z0-9]+-\d+/
                    while (matcher.find()) {
                        issueKeys << matcher.group()
                    }
                    issueKeys = issueKeys.unique()
                } catch (Exception e) {
                    echo "提取 Jira 工单号失败：${e.message}"
                }

                if (issueKeys) {
                    echo "本次构建关联 Jira 工单：${issueKeys.join(', ')}"
                    // branch 参数仅用于插件提取工单号（不展示在 Jira），直接传入工单号即可关联
                    jiraSendBuildInfo branch: issueKeys.join(' ')
                    // 测试模式的部署结果回写 Jira（release 模式只归档不部署，不上报部署）
                    if (env.IS_RELEASE == '0') {
                        jiraSendDeploymentInfo environmentId: 'xquant-test',
                                               environmentName: 'test',
                                               environmentType: 'testing',
                                               issueKeys: issueKeys
                    }
                } else {
                    echo '提交信息中未找到 Jira 工单号，跳过 Jira 回写'
                }
            }
        }
        success {
            script {
                if (env.IS_RELEASE == '1') {
                    echo "发布归档完成: ${DEPLOY_HOST}:${RELEASE_HOME}/${env.RELEASE_TAG}/（版本 tag 已推送远端仓库）"
                } else {
                    echo "部署完成: http://${DEPLOY_HOST}/"
                }
            }
        }
        failure {
            echo '流水线失败，请查看对应 Stage 日志'
        }
    }
}
