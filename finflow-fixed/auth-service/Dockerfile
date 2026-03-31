# FIX: Use eclipse-temurin (actively maintained) instead of deprecated openjdk image
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY target/auth-service-1.0.0.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]
