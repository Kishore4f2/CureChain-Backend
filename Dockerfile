# ─────────────────────────────────────────────────────────────────────────────
# Stage 1 — Build
# Uses the full Maven + JDK image to compile and package the application.
# The compiled JAR is the ONLY artifact passed to Stage 2.
# ─────────────────────────────────────────────────────────────────────────────
FROM eclipse-temurin:21-jdk-alpine AS build

WORKDIR /app

# Copy Maven wrapper and POM first — Docker caches this layer.
# Dependencies are only re-downloaded when pom.xml changes.
COPY mvnw .
COPY .mvn .mvn
COPY pom.xml .

# Download dependencies into the cache layer
RUN ./mvnw dependency:go-offline -B

# Copy source and build the JAR (skip tests — run tests in CI pipeline)
COPY src src
RUN ./mvnw clean package -DskipTests -B

# ─────────────────────────────────────────────────────────────────────────────
# Stage 2 — Runtime
# Minimal JRE-only image — no build tools, much smaller attack surface.
# Final image size: ~180 MB vs ~600 MB single-stage.
# ─────────────────────────────────────────────────────────────────────────────
FROM eclipse-temurin:21-jre-alpine AS runtime

# Security: run as non-root user
RUN addgroup -S curechain && adduser -S curechain -G curechain
USER curechain

WORKDIR /app

# Copy only the built JAR from the build stage
COPY --from=build /app/target/*.jar app.jar

# Expose the application port
EXPOSE 8080

# JVM tuning for containerised environments:
#   - UseContainerSupport:     respect Docker CPU/memory limits
#   - MaxRAMPercentage:        use 75% of container RAM for heap
#   - ExitOnOutOfMemoryError:  fail fast instead of degrading silently
ENTRYPOINT ["java", \
    "-XX:+UseContainerSupport", \
    "-XX:MaxRAMPercentage=75.0", \
    "-XX:+ExitOnOutOfMemoryError", \
    "-jar", "app.jar"]
