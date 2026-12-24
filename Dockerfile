# syntax=docker/dockerfile:1

# --- Build stage: compile and package with Gradle + JDK 21 ---
FROM gradle:8.10.2-jdk21 AS build
WORKDIR /home/gradle/src
# Copy build scripts first for better layer caching.
COPY settings.gradle.kts build.gradle.kts ./
COPY gradle ./gradle
# Warm the dependency cache (best-effort; ignore failure if sources absent).
RUN gradle dependencies --no-daemon || true
COPY src ./src
RUN gradle bootJar --no-daemon

# --- Runtime stage: slim JRE, non-root user ---
FROM eclipse-temurin:21-jre AS runtime
WORKDIR /app
# Create a non-root user to run the app.
RUN groupadd --system app && useradd --system --gid app --home /app app
COPY --from=build /home/gradle/src/build/libs/*.jar app.jar
USER app
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
