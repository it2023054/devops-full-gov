pipeline {
    agent any

    options {
        disableConcurrentBuilds()
    }

    parameters {
        booleanParam(name: 'BUILD_ALL', defaultValue: false, description: 'Build every service')
    }

    environment {
        REGISTRY = 'ghcr.io'
        IMAGE_OWNER = 'it2023054'
        GHCR_CREDENTIALS = 'ghcr'
    }

    stages {
        stage('Services') {
            matrix {
                axes {
                    axis {
                        name 'SERVICE'
                        values 'my-city-gov', 'noc-gov', 'noc-sms'
                    }
                }
                when {
                    anyOf {
                        expression { params.BUILD_ALL }
                        expression { currentBuild.number == 1 }
                        changeset "${SERVICE}/**"
                        changeset "Jenkinsfile"
                    }
                }
                stages {
                    stage('Test') {
                        steps {
                            sh 'docker build --target test "$SERVICE"'
                        }
                    }
                    stage('Build image') {
                        steps {
                            sh 'docker build -t "$REGISTRY/$IMAGE_OWNER/$SERVICE:$GIT_COMMIT" "$SERVICE"'
                        }
                    }
                    stage('Push image') {
                        steps {
                            withCredentials([
                                usernamePassword(
                                    credentialsId: "${GHCR_CREDENTIALS}",
                                    usernameVariable: 'GHCR_USER',
                                    passwordVariable: 'GHCR_TOKEN'
                                )
                            ]) {
                                sh '''
                                    IMAGE="$REGISTRY/$IMAGE_OWNER/$SERVICE"
                                    echo "$GHCR_TOKEN" | docker login "$REGISTRY" -u "$GHCR_USER" --password-stdin
                                    docker push "$IMAGE:$GIT_COMMIT"
                                    docker tag "$IMAGE:$GIT_COMMIT" "$IMAGE:latest"
                                    docker push "$IMAGE:latest"
                                '''
                            }
                        }
                    }
                }
            }
        }
    }

    post {
        always {
            sh 'docker logout "$REGISTRY"'
        }
    }
}
