# syntax=docker/dockerfile:1
# Application image (ticket #30, ADR 0012, 0015). Build context: the repository root, filtered by .dockerignore.
#   docker build --file backend/Dockerfile --tag ephemere-app .
# Base images are official Docker Hub images, pinned by tag and digest, and updated by Dependabot.

# --- Stage 1: build the jar with the full JDK -----------------------------------------------
# Official Maven image (https://hub.docker.com/_/maven), with the Maven version of the wrapper
# (.mvn/wrapper/maven-wrapper.properties): building never downloads Maven, so a rate limit of
# Maven Central on its distribution cannot break the build (ticket #89). ApplicationImageTests
# checks the version match. Its JDK only compiles: the runtime image below ships its own JRE.
FROM maven:3.9.16-eclipse-temurin-25-alpine@sha256:781f1da87cd3d142e66e47cc149c4582a652fb7f574648206d1e956170c0dc90 AS build
WORKDIR /build
# The OpenAPI generator reads ../contracts/openapi.yaml from backend/.
COPY contracts/openapi.yaml contracts/openapi.yaml
COPY backend/ backend/
WORKDIR /build/backend
# Tests need Docker (Testcontainers): they run in the back-verify CI job, not here.
RUN --mount=type=cache,target=/root/.m2 \
    mvn --batch-mode --no-transfer-progress -DskipTests package \
 && cp target/ephemere-backend-*.jar /build/app.jar

# --- Stage 2: run with the JRE only, as an unprivileged user -------------------------------
FROM eclipse-temurin:27.0.1.1_4-jre-alpine@sha256:51f686a5322c0b762dff27e8e94b4b6582d7e71321d3a23b1f3c53b4078aabc5
RUN addgroup -S -g 10001 ephemere \
 && adduser -S -u 10001 -G ephemere -H -s /sbin/nologin ephemere
WORKDIR /app
# Owned by root: the application can read its jar, never modify it.
COPY --from=build /build/app.jar app.jar
USER 10001:10001
EXPOSE 8080
HEALTHCHECK --interval=10s --timeout=3s --start-period=60s --retries=5 \
  CMD wget -qO- http://127.0.0.1:8080/actuator/health | grep -q '"status":"UP"' || exit 1
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "/app/app.jar"]
