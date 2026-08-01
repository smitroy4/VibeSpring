FROM eclipse-temurin:${javaVersion}-jre-alpine
WORKDIR /app
COPY target/*.jar app.jar
EXPOSE ${serverPort}
ENTRYPOINT ["java", "-jar", "app.jar"]
