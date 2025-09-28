# Multi-stage Docker build for AccuWeather Test Automation
FROM openjdk:11-jdk-slim as builder

# Install Maven
RUN apt-get update && apt-get install -y maven && rm -rf /var/lib/apt/lists/*

# Set working directory
WORKDIR /app

# Copy pom.xml and download dependencies
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy source code
COPY src ./src

# Build the application
RUN mvn clean package -DskipTests

# Runtime stage
FROM openjdk:11-jre-slim

# Install required packages
RUN apt-get update && \
    apt-get install -y \
    curl \
    unzip \
    && rm -rf /var/lib/apt/lists/*

# Install Node.js and Appium
RUN curl -fsSL https://deb.nodesource.com/setup_18.x | bash - && \
    apt-get install -y nodejs && \
    npm install -g appium@2.0.0 && \
    appium driver install uiautomator2

# Set working directory
WORKDIR /app

# Copy built application
COPY --from=builder /app/target/test-automation-1.0.0.jar app.jar

# Create directories for reports and screenshots
RUN mkdir -p /app/reports /app/screenshots

# Expose ports
EXPOSE 8080 4723 4724

# Set environment variables
ENV JAVA_OPTS="-Xmx1024m -Xms512m"
ENV APP_PORT=8080
ENV APPIUM_PORT=4723

# Health check
HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
    CMD curl -f http://localhost:8080/actuator/health || exit 1

# Start script
COPY docker-entrypoint.sh /usr/local/bin/
RUN chmod +x /usr/local/bin/docker-entrypoint.sh

ENTRYPOINT ["/usr/local/bin/docker-entrypoint.sh"]
