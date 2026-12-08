# syntax=docker/dockerfile:1
# Application image (ticket #30, ADR 0012, 0015). Build context: the repository root, filtered by .dockerignore.
#   docker build --file backend/Dockerfile --tag ephemere-app .
# Base images are official Eclipse Temurin images, pinned by tag and digest.

# --- Stage 1: build the jar with the full JDK -----------------------------------------------
FROM eclipse-temurin:25.0.5_8-jdk-alpine@sha256:c7c3d0bdf7f2bbc5a05a6712ed334d198360105634ea9adf76fca94f381b1e3f AS build
WORKDIR /build
# The OpenAPI generator reads ../contracts/openapi.yaml from backend/.
COPY contracts/openapi.yaml contracts/openapi.yaml
COPY backend/ backend/
WORKDIR /build/backend
# Tests need Docker (Testcontainers): they run in the back-verify CI job, not here.
RUN --mount=type=cache,target=/root/.m2 \
    ./mvnw --batch-mode --no-transfer-progress -DskipTests package \
 && cp target/ephemere-backend-*.jar /build/app.jar

# --- Stage 2: run with the JRE only, as an unprivileged user -------------------------------
FROM eclipse-temurin:25.0.5_8-jre-alpine@sha256:e1898fd6a11fc965a994d8ace186fd3585aeb636cf8f05f47a723fcfee0b0918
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
