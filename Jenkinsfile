
pipeline {
    agent any

    environment {
        DOCKER_IMAGE = 'tanay25/employee-app'
        DOCKER_CREDENTIALS = 'dockerhub'
        KUBECONFIG_CREDENTIALS = 'kubeconfig'
        DEPLOYMENT_NAME = 'employee-deployment'
        CONTAINER_NAME = 'employee-container'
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
                sh '''
                    docker build -t $DOCKER_IMAGE:$BUILD_NUMBER .
                    docker tag $DOCKER_IMAGE:$BUILD_NUMBER $DOCKER_IMAGE:latest
                '''
            }
        }

        stage('Push Docker Image') {
            steps {
                withCredentials([
                    usernamePassword(
                        credentialsId: 'dockerhub',
                        usernameVariable: 'DOCKER_USER',
                        passwordVariable: 'DOCKER_PASS'
                    )
                ]) {
                    sh '''
                        set +x
                        echo "$DOCKER_PASS" | docker login \
                            -u "$DOCKER_USER" --password-stdin

                        docker push $DOCKER_IMAGE:$BUILD_NUMBER
                        docker push $DOCKER_IMAGE:latest

                        docker logout
                    '''
                }
            }
        }

        stage('Deploy to Kubernetes') {
            steps {
                withCredentials([
                    file(
                        credentialsId: 'kubeconfig',
                        variable: 'KUBECONFIG_FILE'
                    )
                ]) {
                    sh '''
                        export KUBECONFIG="$KUBECONFIG_FILE"

                        echo "Checking Kubernetes connection..."

                        kubectl cluster-info
                        kubectl get nodes

                        echo "Updating application..."

                        kubectl set image deployment/$DEPLOYMENT_NAME \
                            $CONTAINER_NAME=$DOCKER_IMAGE:$BUILD_NUMBER

                        echo "Waiting for deployment..."

                        kubectl rollout status deployment/$DEPLOYMENT_NAME \
                            --timeout=180s

                        echo "Checking pods..."

                        kubectl get pods
                    '''
                }
            }
        }
    }

    post {
        success {
            echo 'Application deployed successfully!'
        }

        failure {
            echo 'Pipeline failed. Check Console Output.'
        }

        always {
            echo 'Pipeline execution completed.'
        }
    }
}
