
# Stage 1: Build the Spring Boot application
FROM maven:3.9-eclipse-temurin-17 AS build

WORKDIR /app

# Copy Maven wrapper and configuration
COPY .mvn .mvn
COPY mvnw .
COPY pom.xml .

# Give Maven wrapper execution permission
RUN chmod +x mvnw

# Download dependencies
RUN ./mvnw -B dependency:go-offline

# Copy application source code
COPY src ./src

# Build the application
RUN ./mvnw -B clean package -DskipTests

# Stage 2: Run the application
FROM eclipse-temurin:17-jre

WORKDIR /app

# Create an unprivileged application user
RUN groupadd --system appgroup && \
    useradd --system --gid appgroup --uid 10001 appuser

# Copy the generated Spring Boot JAR
COPY --from=build /app/target/demo-0.0.1-SNAPSHOT.jar app.jar

# Run as non-root user
USER 10001

# Application port
EXPOSE 8080

# Start Spring Boot
ENTRYPOINT ["java", "-jar", "app.jar"]
