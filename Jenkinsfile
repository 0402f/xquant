// ============================================================
// XQuant Jenkins 流水线（传统部署：jar + systemd + nginx）
//
// 使用前需要准备（在 Jenkins 中一次性配置）：
// 1. 凭据: deploy-ssh-key        —— 部署服务器 SSH 私钥（sshagent）
// 2. 凭据: mysql-password —— 部署服务器 MySQL 的 xquant 账号密码
// 3. 修改下方 environment 中的 DEPLOY_HOST / DEPLOY_USER 为真实值
// 4. 部署服务器需要: JDK17 运行时 + nginx + mysql 客户端
//    （构建在 Jenkins 端完成，服务器只运行产物）
// 5. deploy 用户 sudo 免密执行:
//    xquant-server 和 nginx 的 restart/reload 命令
// ============================================================
pipeline {
    agent any

    options {
        timestamps()
        disableConcurrentBuilds()
        buildDiscarder(logRotator(numToKeepStr: '10'))
    }

    parameters {
        booleanParam(name: 'RUN_DB_MIGRATE', defaultValue: true, description: '部署前执行数据库增量脚本（已执行过的版本会自动跳过）')
        string(name: 'TARGET_VERSION', defaultValue: '', description: '只执行指定版本 SQL（如 RTDX_V.26.12.0_01，留空 = 执行全部未执行版本）')
        booleanParam(name: 'SKIP_TESTS', defaultValue: false, description: '跳过后端测试')
    }

    environment {
        DEPLOY_HOST = '<deploy-host>'   // TODO: 部署服务器地址
        DEPLOY_USER = 'deploy'           // TODO: 部署服务器 SSH 用户
        SERVER_HOME = '/data/xquant/server'
        WEB_HOME    = '/data/xquant/web'
        UPLOAD_HOME = '/data/xquant/uploads'
    }

    stages {
        stage('后端构建') {
            steps {
                dir('xquant-server') {
                    sh "mvn -B clean package ${params.SKIP_TESTS ? '-DskipTests' : ''}"
                    stash name: 'server-jar', includes: 'target/xquant-server.jar'
                }
            }
        }

        stage('前端构建') {
            steps {
                dir('xquant-web') {
                    sh 'npm ci || npm install'
                    sh 'npm run build'
                    stash name: 'web-dist', includes: 'dist/**'
                }
            }
        }

        stage('数据库迁移') {
            when { expression { params.RUN_DB_MIGRATE } }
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
            steps {
                sshagent(credentials: ['deploy-ssh-key']) {
                    sh '''
                        for i in $(seq 1 10); do
                            if ssh -o StrictHostKeyChecking=no "${DEPLOY_USER}@${DEPLOY_HOST}" \
                                "curl -sf http://127.0.0.1:8080/actuator/health"; then
                                echo "服务健康"
                                exit 0
                            fi
                            echo "第 $i 次检查未就绪，5 秒后重试…"
                            sleep 5
                        done
                        echo "健康检查失败" && exit 1
                    '''
                }
            }
        }
    }

    post {
        success {
            echo "部署完成: http://${DEPLOY_HOST}/"
        }
        failure {
            echo '流水线失败，请查看对应 Stage 日志'
        }
    }
}
