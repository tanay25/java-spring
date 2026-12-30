# Java + Docker + Kubernetes + Jenkins Employee API

A training project using Java 17, Spring Boot, Maven, Docker, Kubernetes (Minikube) and Jenkins.

## Prerequisites
- Ubuntu machine or EC2 instance
- Java 17 JDK, Maven, Git, Docker
- Minikube and kubectl
- Docker Hub account
- Jenkins with Pipeline and Git plugins

## 1. Build and run locally
```bash
mvn clean verify
java -jar target/employee-app-1.0.0.jar
```
Test:
```bash
curl http://localhost:8080/employees
curl http://localhost:8080/employees/health
curl http://localhost:8080/employees/message
curl http://localhost:8080/employees/1
```

## 2. Build and run Docker
```bash
docker build -t employee-app:v1 .
docker run --rm -p 8080:8080 employee-app:v1
```

## 3. Push to Docker Hub
Replace `YOUR_DOCKERHUB_USERNAME` with your Docker Hub username:
```bash
docker login
docker tag employee-app:v1 YOUR_DOCKERHUB_USERNAME/employee-app:v1
docker push YOUR_DOCKERHUB_USERNAME/employee-app:v1
```
Update `k8s/deployment.yaml` image to that image and tag.

## 4. Deploy to Minikube
```bash
minikube start --driver=docker
kubectl apply -f k8s/deployment.yaml
kubectl apply -f k8s/service.yaml
kubectl get pods
kubectl get svc
minikube service employee-service --url
```

## 5. Jenkins setup
1. Install Jenkins and required Java runtime for your Jenkins release (current Jenkins releases require Java 21 or later; the app itself uses Java 17).
2. Ensure the Jenkins agent has Maven, Docker CLI/daemon access, kubectl, and access to the Kubernetes cluster.
3. Add a Jenkins credential of type **Username with password**, ID `dockerhub-creds`, using a Docker Hub access token as the password.
4. Replace `YOUR_DOCKERHUB_USERNAME` in the Jenkinsfile and `k8s/deployment.yaml`.
5. Push this repository to GitHub.
6. Create a Pipeline job, choose **Pipeline script from SCM**, select Git, enter the repository URL and branch `main`, and set Script Path to `Jenkinsfile`.
7. Ensure the deployment exists before the first pipeline deployment, or add the initial `kubectl apply -f k8s/` step to the pipeline.
8. Run the job.

## Important Jenkins/Kubernetes note
The Jenkins agent must be able to reach the Kubernetes API server. A Minikube kubeconfig copied from another user's environment may contain certificate or endpoint paths that are not accessible to Jenkins. For a real setup, configure a dedicated Jenkins agent and least-privilege Kubernetes service account. Avoid exposing the Docker daemon or Jenkins publicly.

## API endpoints
- `GET /employees`
- `GET /employees/{id}`
- `POST /employees` (JSON request body)
- `GET /employees/health`
- `GET /employees/message`

Example POST:
```bash
curl -X POST http://localhost:8080/employees \
  -H 'Content-Type: application/json' \
  -d '{"id":3,"name":"Amit","department":"Finance"}'
```

## Notes
This is a learning project. Employee data is held in memory and resets when the application restarts. It is not production-ready and does not include authentication or a persistent database.
