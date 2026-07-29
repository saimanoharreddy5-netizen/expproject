# Multi-stage build:
# Stage 1 (build): uses Maven + JDK to compile and package
# Stage 2 (run):   uses only JRE (smaller image, no build tools)

# ── Stage 1: Build ──────────────────────────────────────────────────────────
FROM maven:3.9.6-eclipse-temurin-17 AS build
WORKDIR /app

# Copy parent POM first (layer caching: if pom.xml unchanged, this layer is cached)
COPY pom.xml .
COPY user-service/pom.xml user-service/

# Download dependencies (cached layer if pom.xml unchanged)
RUN mvn dependency:go-offline -pl user-service -am -q

# Copy source and build
COPY user-service/src user-service/src
RUN mvn package -pl user-service -am -DskipTests -q

# ── Stage 2: Run ─────────────────────────────────────────────────────────────
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# Create non-root user for security
RUN addgroup -S appgroup && adduser -S appuser -G appgroup
USER appuser

COPY --from=build /app/user-service/target/*.jar app.jar

EXPOSE 8081

ENTRYPOINT ["java", "-jar", "app.jar"]
