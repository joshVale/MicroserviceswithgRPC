FROM openjdk:17-jdk-slim

WORKDIR /app

# Copy the fat jar
COPY order-service/target/order-service-1.0.0.jar order-service.jar

# Expose ports
EXPOSE 8082 9092

# Run the application
CMD ["java", "-jar", "order-service.jar"]