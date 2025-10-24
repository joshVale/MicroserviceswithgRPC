FROM openjdk:17-jdk-slim

WORKDIR /app

# Copy the fat jar
COPY user-service/target/user-service-1.0.0.jar user-service.jar

# Expose ports
EXPOSE 8081 9091

# Run the application
CMD ["java", "-jar", "user-service.jar"]