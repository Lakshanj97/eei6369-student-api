# syntax=docker/dockerfile:1
# Multi-stage build: stage 1 compiles the app with full build tools, stage 2
# contains only a JRE and the jar, so the final image is small and has no build tools.

# ---------- Stage 1: build ----------
# Official Maven image with Eclipse Temurin JDK 17 (needed to compile).
FROM maven:3.9-eclipse-temurin-17 AS build

# All following commands run inside /build.
WORKDIR /build

# Layer caching: copy only the build definition + Maven wrapper first.
# This layer (and the dependency download below) is reused as long as
# pom.xml does not change, even when the source code changes.
COPY pom.xml mvnw ./
COPY .mvn .mvn
RUN chmod +x mvnw && ./mvnw -B -q dependency:go-offline

# Now copy the source code and build the jar.
# Tests are skipped here because they already run in the CI pipeline.
COPY src src
RUN ./mvnw -B -q package -DskipTests

# ---------- Stage 2: runtime ----------
# Minimal official Eclipse Temurin 17 JRE on Alpine Linux (small, few packages).
FROM eclipse-temurin:17.0.1_12-jre-alpine

# Create an unprivileged system group and user with fixed ID 10001:
# -S system account, -D no password, -H no home directory, -s /sbin/nologin no shell.
RUN addgroup -S -g 10001 app \
 && adduser -S -D -H -u 10001 -G app -s /sbin/nologin app

WORKDIR /app

# Copy ONLY the built jar from the build stage, owned by the app user.
# Source code, Maven and the JDK stay behind in stage 1.
COPY --from=build --chown=10001:10001 /build/target/app.jar /app/app.jar

# Run as the non-root user from here on (numeric ID so Kubernetes/ECS can verify it).
USER 10001

# Document the port the Spring Boot app listens on.
EXPOSE 8080

# Docker marks the container unhealthy if /actuator/health stops answering 200.
# BusyBox wget is already included in Alpine, so no extra tools are installed.
HEALTHCHECK --interval=30s --timeout=5s --start-period=60s --retries=3 \
  CMD wget -q -O /dev/null http://localhost:8080/actuator/health || exit 1

# Exec form (JSON array): java runs as PID 1 and receives stop signals directly.
# MaxRAMPercentage=75 lets the JVM heap use 75% of the container's memory
# (about 768 MiB on a 1 GiB EC2 instance), leaving room for the OS and non-heap memory.
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "/app/app.jar"]
