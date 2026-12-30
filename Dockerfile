FROM eclipse-temurin:25-jre
WORKDIR /app
COPY target/employee-app-1.0.0.jar app.jar
EXPOSE 9090
ENTRYPOINT ["java", "-jar", "app.jar"]
