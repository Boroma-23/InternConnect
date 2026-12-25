# Multi-stage production image for the Spring Boot API.
FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /workspace
COPY pom.xml .
COPY src ./src
RUN mkdir -p /root/.m2 && printf '%s\\n' '<settings><mirrors><mirror><id>google-maven-central</id><name>Google Maven Central mirror</name><url>https://maven-central.storage-download.googleapis.com/maven2</url><mirrorOf>central</mirrorOf></mirror></mirrors></settings>' > /root/.m2/settings.xml && for attempt in 1 2 3 4 5; do mvn -s /root/.m2/settings.xml -B -DskipTests package && exit 0; echo "Maven mirror request failed (attempt ${attempt}/5); retrying shortly..."; sleep $((attempt * 15)); done; exit 1

FROM eclipse-temurin:17-jre
WORKDIR /app
RUN useradd --system --uid 10001 --create-home appuser
COPY --from=build /workspace/target/internconnect-backend-1.0.0.jar /app/app.jar
ENV SERVER_PORT=8080
EXPOSE 8080
USER appuser
ENTRYPOINT ["java","-XX:MaxRAMPercentage=75.0","-Djava.security.egd=file:/dev/./urandom","-jar","/app/app.jar"]
