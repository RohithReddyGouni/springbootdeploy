# Multi-stage build: smaller final image (no JDK, no Maven cache in the runtime layer).

# STAGE 1 — compile the fat JAR inside a reproducible build environment.
FROM maven:3.9-eclipse-temurin-17-alpine AS build
# All paths below are inside this stage’s filesystem.
WORKDIR /app

# Copy only the POM first so Docker can cache the dependency download layer when POM is unchanged.
COPY pom.xml .
# Pre-download dependencies (speeds rebuilds when only source changes).
RUN mvn -q -B dependency:go-offline

# Now add sources and produce target/*.jar.
COPY src src
RUN mvn -q -B package -DskipTests

# STAGE 2 — run only the JRE and the packaged artifact (smaller attack surface and image size).
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# Non-root user: if the container is compromised, the process is not root on the host.
RUN addgroup -S spring && adduser -S spring -G spring
USER spring:spring

# Copy the executable JAR from the build stage (name is versioned; glob picks one jar).
COPY --from=build /app/target/*.jar app.jar

# Document which port the process listens on (ECS/ALB mapping uses this as a hint).
EXPOSE 8080

# Default profile inside the container; override in ECS task definition with prod/staging per environment.
ENV SPRING_PROFILES_ACTIVE=prod

# Process 1: Java runs the fat jar; JVM receives container memory/CPU limits from Docker/ECS.
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
