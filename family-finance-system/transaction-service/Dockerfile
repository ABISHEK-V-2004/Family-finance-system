# Build the whole reactor first: mvn clean package -DskipTests (from repo root)
# This Dockerfile just packages the already-built jar for transaction-service.
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
