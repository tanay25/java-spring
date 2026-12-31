pipeline {
    agent any

    environment {
        DOCKER_IMAGE = 'tanay25/employee-app'
        DOCKER_CREDENTIALS = 'dockerhub'
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build and Test') {
            steps {
                sh 'mvn -B clean verify'
            }
        }

        stage('Build Docker Image') {
            steps {
                sh 'docker build -t $DOCKER_IMAGE:$BUILD_NUMBER .'
            }
        }

        stage('Push Docker Image') {
            steps {
                withCredentials([usernamePassword(
                    credentialsId: 'dockerhub',
                    usernameVariable: 'DOCKER_USER',
                    passwordVariable: 'DOCKER_PASS'
                )]) {
                    sh '''
                        set +x
                        echo "$DOCKER_PASS" | docker login -u "$DOCKER_USER" --password-stdin
                        docker push "$DOCKER_IMAGE:$BUILD_NUMBER"
                        docker logout
                    '''
                }
            }
        }

        stage('Deploy to Kubernetes') {
            steps {
                sh '''
                    kubectl get nodes
                    kubectl set image deployment/employee-deployment employee-container=$DOCKER_IMAGE:$BUILD_NUMBER                       --dry-run=client -o yaml | kubectl apply -f -
                    kubectl rollout status deployment/employee-deployment --timeout=180s
                '''
            }
        }
    }

    post {
        success { echo 'Application deployed successfully.' }
        failure { echo 'Pipeline failed. Review Console Output.' }
    }
}
