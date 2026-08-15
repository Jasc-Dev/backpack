# Multi-stage build for the Spring Boot API.
# Build from the repo root:  docker build -f deploy/docker/api.Dockerfile -t backpack-api .

FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build
COPY api/pom.xml .
# Cache dependency resolution separately from source changes.
RUN mvn -B dependency:go-offline
COPY api/src ./src
RUN mvn -B package -DskipTests

FROM eclipse-temurin:21-jre-jammy
WORKDIR /app
RUN useradd --system --create-home appuser
COPY --from=build /build/target/api-*.jar app.jar
USER appuser
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
