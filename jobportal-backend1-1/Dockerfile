# Dockerfile

# Base image
FROM openjdk:17-jdk-slim

# Working directory
WORKDIR /app

# Copy jar built by Maven
COPY target/*.jar app.jar

# Expose port
EXPOSE 8082

# Run the application
ENTRYPOINT ["java","-jar","/app.jar"]
