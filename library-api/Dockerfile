# Build:  ./mvnw -pl library-api -am package   then   docker build -t library-api library-api
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY target/library-api-1.0.0-SNAPSHOT.jar app.jar
EXPOSE 8080
USER 1000
ENTRYPOINT ["java", "-jar", "app.jar"]
