# Multi-stage production image for the Spring Boot API.
FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /workspace
COPY pom.xml .
COPY src ./src
RUN for attempt in 1 2 3 4 5; do mvn -B -DskipTests package && exit 0; echo "Maven Central request failed (attempt ${attempt}/5); retrying shortly..."; sleep $((attempt * 15)); done; exit 1

FROM eclipse-temurin:17-jre
WORKDIR /app
RUN useradd --system --uid 10001 --create-home appuser
COPY --from=build /workspace/target/internconnect-backend-1.0.0.jar /app/app.jar
ENV SERVER_PORT=8080
EXPOSE 8080
USER appuser
ENTRYPOINT ["java","-XX:MaxRAMPercentage=75.0","-Djava.security.egd=file:/dev/./urandom","-jar","/app/app.jar"]
