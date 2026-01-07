# Use Java 17 base image
FROM eclipse-temurin:17-jdk-alpine

# Set working directory
WORKDIR /app

# Copy Maven wrapper and pom.xml
COPY mvnw .
COPY mvnw.cmd .
COPY pom.xml .
COPY .mvn/ .mvn/

# Copy source code
COPY src/ src/

# Give execute permission to mvnw
RUN chmod +x mvnw

# Build the app
RUN ./mvnw clean package -DskipTests

# Expose port
EXPOSE 8082

# Run the jar
CMD ["java", "-jar", "target/jobportal-backend-0.0.1-SNAPSHOT.jar"]
