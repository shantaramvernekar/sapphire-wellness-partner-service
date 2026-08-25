# Multi-stage Dockerfile for B2B Onboarding API with OpenTelemetry
# Build with: docker build --build-arg OTEL_VERSION=1.32.0 -t wellness-api:latest .

# Stage 1: Build the application
FROM maven:3.9.6-eclipse-temurin-17 AS build

# Set working directory
WORKDIR /app

# Copy pom.xml and download dependencies (cached layer)
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy source code
COPY src ./src

# Build the application (skip tests for faster builds)
RUN mvn clean package -DskipTests

# Stage 2: Create the runtime image
FROM eclipse-temurin:17-jre

# Set working directory
WORKDIR /app

# Install curl for downloading OpenTelemetry agent
RUN apt-get update && apt-get install -y curl && rm -rf /var/lib/apt/lists/*

# OpenTelemetry version as build argument (default to latest stable)
ARG OTEL_VERSION=2.13.3

# Download OpenTelemetry Java agent
RUN curl -fL -o /app/opentelemetry-javaagent.jar \
    https://github.com/open-telemetry/opentelemetry-java-instrumentation/releases/download/v${OTEL_VERSION}/opentelemetry-javaagent.jar

# Create a non-root user for security
RUN groupadd -r spring && useradd -r -g spring spring

# Copy the JAR file from build stage
COPY --from=build /app/target/*.jar app.jar

# Change ownership to non-root user
RUN chown spring:spring app.jar opentelemetry-javaagent.jar

# Switch to non-root user
USER spring:spring

# Expose the application port
EXPOSE 8085

# Health check using curl
HEALTHCHECK --interval=30s --timeout=3s --start-period=60s --retries=3 \
  CMD curl -f http://localhost:8085/actuator/health || exit 1

# Set JVM options for containerized environment
ENV JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0 -XX:InitialRAMPercentage=50.0"

# Run the application with OpenTelemetry agent
# All OTEL configuration should be provided via environment variables at runtime
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -javaagent:opentelemetry-javaagent.jar -jar app.jar"]
