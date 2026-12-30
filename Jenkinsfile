pipeline {
    agent any
    options {
        skipDefaultCheckout(true)
        disableConcurrentBuilds()
    }
    parameters {
        booleanParam(name: 'DEPLOY_LOCAL', defaultValue: false,
                     description: 'Mettre à jour le service Spring du projet Compose backend sur cet agent')
    }
    environment {
        IMAGE = 'alitouaiti/app-gestion-backend'
    }
    stages {
        stage('Checkout') {
            steps {
                git branch: 'devops-work', url: 'https://github.com/Ali-Touaiti/DevOps-AppGestionDesProjets.git'
                script { env.REVISION = sh(script: 'git rev-parse HEAD', returnStdout: true).trim() }
            }
        }
        stage('Build and Test') {
            steps {
                dir('backend') {
                    withCredentials([usernamePassword(credentialsId: 'app-db-credentials',
                        usernameVariable: 'DB_USERNAME', passwordVariable: 'DB_PASSWORD')]) {
                        sh 'mvn -B clean verify'
                    }
                }
            }
            post { always { junit 'backend/target/surefire-reports/*.xml' } }
        }
        stage('SonarQube Analysis') {
            steps {
                dir('backend') {
                    withSonarQubeEnv('SonarQube') {
                        sh '''
                            set +x
                            export SONAR_TOKEN="$SONAR_AUTH_TOKEN"
                            mvn -B org.sonarsource.scanner.maven:sonar-maven-plugin:5.9.0.7382:sonar -Dsonar.projectKey=app-gestion-projets
                        '''
                    }
                }
            }
        }
        stage('Docker Build') {
            steps {
                sh 'docker build --label org.opencontainers.image.revision=$REVISION -t "$IMAGE:$REVISION" -t "$IMAGE:1.0" -t "$IMAGE:latest" backend'
            }
        }
        stage('Docker Push') {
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
                        for tag in "$REVISION" 1.0 latest; do docker push "$IMAGE:$tag"; done
                    '''
                }
            }
        }
        stage('Deploy Spring') {
            when { expression { params.DEPLOY_LOCAL } }
            steps {
                withCredentials([file(credentialsId: 'backend-compose-env', variable: 'COMPOSE_ENV')]) {
                    sh '''
                        set +x
                        set -eu
                        export BACKEND_IMAGE="$IMAGE:$REVISION"
                        compose() { docker compose -p backend --env-file "$COMPOSE_ENV" -f backend/compose.yaml "$@"; }
                        compose config -q
                        test "$(compose ps -q db)" = "$(docker inspect -f '{{.Id}}' app-mysql)"
                        test "$(docker inspect -f '{{.State.Health.Status}}' app-mysql)" = healthy
                        compose up -d --no-deps --pull never backend
                        test "$(docker inspect -f '{{.Image}}' app-backend)" = "$(docker image inspect -f '{{.Id}}' "$BACKEND_IMAGE")"
                        for attempt in $(seq 1 60); do
                            if curl -fsS --max-time 3 localhost:8081/actuator/health | jq -e '.status=="UP"' >/dev/null; then
                                curl -fsS --max-time 5 localhost:8081/entreprise/all >/dev/null
                                exit 0
                            fi
                            sleep 2
                        done
                        exit 1
                    '''
                }
            }
        }
    }
}
