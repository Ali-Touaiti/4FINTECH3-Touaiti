pipeline {
    agent any
    options {
        skipDefaultCheckout(true)
        disableConcurrentBuilds()
        timeout(time: 40, unit: 'MINUTES')
    }
    triggers { pollSCM('H/5 * * * *') }
    environment {
        IMAGE = 'alitouaiti/touaitiali-4fintech3-appgestiondesprojets-backend'
        WEB_IMAGE = 'alitouaiti/touaitiali-4fintech3-appgestiondesprojets-frontend'
        CI = 'true'
        NG_CLI_ANALYTICS = 'false'
    }
    stages {
        stage('Checkout') {
            steps {
                checkout scm
                script { env.REVISION = sh(script: 'git rev-parse HEAD', returnStdout: true).trim() }
            }
        }
        stage('Spring Boot') {
            steps {
                dir('backend') {
                    withCredentials([usernamePassword(credentialsId: 'app-db-credentials',
                        usernameVariable: 'DB_USERNAME', passwordVariable: 'DB_PASSWORD')]) {
                        sh 'mvn -B clean verify -Dspring.jpa.hibernate.ddl-auto=none'
                    }
                }
            }
            post { always { junit 'backend/target/surefire-reports/*.xml' } }
        }
        stage('Angular') {
            steps {
                dir('frontend') {
                    sh 'npm ci --no-audit --no-fund && npm test -- --watch=false && npm run build'
                }
            }
        }
        stage('SonarQube') {
            steps {
                dir('backend') {
                    withSonarQubeEnv('SonarQube') {
                        sh '''
                            set +x
                            export SONAR_TOKEN="$SONAR_AUTH_TOKEN"
                            mvn -B org.sonarsource.scanner.maven:sonar-maven-plugin:5.9.0.7382:sonar -Dsonar.projectKey=app-gestion-projets -Dsonar.qualitygate.wait=true -Dsonar.qualitygate.timeout=240
                        '''
                    }
                }
            }
        }
        stage('Docker Build') {
            steps {
                sh '''
                    set -eu
                    docker build --label org.opencontainers.image.revision="$REVISION" -t "$IMAGE:$REVISION" backend
                    docker build --label org.opencontainers.image.revision="$REVISION" -t "$WEB_IMAGE:$REVISION" frontend
                '''
            }
        }
        stage('Docker Hub') {
            steps {
                withCredentials([usernamePassword(credentialsId: 'dockerhub-credentials',
                    usernameVariable: 'HUB_USER', passwordVariable: 'HUB_PASSWORD')]) {
                    sh '''
                        set +x
                        set -eu
                        DOCKER_CONFIG="$(mktemp -d)"
                        export DOCKER_CONFIG
                        trap 'docker logout >/dev/null 2>&1 || true; rm -f "$DOCKER_CONFIG/config.json"; rmdir "$DOCKER_CONFIG"' EXIT
                        printf '%s' "$HUB_PASSWORD" | docker login -u "$HUB_USER" --password-stdin
                        for repo in "$WEB_IMAGE" "$IMAGE"; do docker push "$repo:$REVISION"; done
                        for repo in "$WEB_IMAGE" "$IMAGE"; do
                            docker tag "$repo:$REVISION" "$repo:latest"
                            docker push "$repo:latest"
                        done
                        docker tag "$IMAGE:$REVISION" "$IMAGE:1.0"
                        docker push "$IMAGE:1.0"
                    '''
                }
            }
        }
        stage('Deploy Minikube') {
            steps {
                withCredentials([file(credentialsId: 'esprit-kubeconfig', variable: 'KUBECONFIG')]) {
                    sh 'sh ci/deploy.sh'
                }
            }
        }
    }
    post {
        always {
            emailext(
                to: '$DEFAULT_RECIPIENTS',
                subject: "[${currentBuild.currentResult}] ${env.JOB_NAME} #${env.BUILD_NUMBER}",
                body: "Build result: ${currentBuild.currentResult}\nConsole: ${env.BUILD_URL}console\n",
                mimeType: 'text/plain'
            )
        }
    }
}
