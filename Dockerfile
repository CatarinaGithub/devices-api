# Multi-stage build for optimal image size and security
FROM eclipse-temurin:21-jdk-alpine AS builder

WORKDIR /workspace/app

COPY pom.xml .
COPY .mvn/ .mvn/
COPY mvnw .
COPY src src

RUN chmod +x mvnw

# Download dependencies (cached layer if pom.xml doesn't change)
RUN ./mvnw dependency:go-offline -B
RUN ./mvnw clean package

# Production stage
FROM eclipse-temurin:21-jre-alpine AS production

# Create non-root user for security
RUN addgroup -g 1001 -S appuser && \
    adduser -S appuser -u 1001 -G appuser

WORKDIR /workspace/app

COPY --from=builder /app/target/*.jar app.jar
RUN chown -R appuser:appuser /app

USER appuser

HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
CMD wget --no-verbose --tries=1 --spider http://localhost:8080/actuator/health || exit 1

EXPOSE 8080

ENV JAVA_OPTS="-XX:+UseContainerSupport \
     -XX:MaxRAMPercentage=75.0 \
     -XX:+UseG1GC \
     -XX:+UseStringDeduplication \
     -Djava.security.egd=file:/dev/./urandom \
     -Djava.awt.headless=true"

# Run the application
ENTRYPOINT java \
    -Djava.security.egd=file:/dev/./urandom \
    -Ddd.logs.injection=true \
    -cp /app:/app/lib/* \
     com.catarina.devices.devices_api.DevicesApiApplication