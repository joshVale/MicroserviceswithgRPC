#!/bin/bash

echo "Building microservices with gRPC..."

# Build proto module first
echo "Building proto module..."
cd proto
mvn clean install -DskipTests
cd ..

# Build user service
echo "Building user service..."
cd user-service
mvn clean package -DskipTests
cd ..

# Build order service
echo "Building order service..."
cd order-service
mvn clean package -DskipTests
cd ..

echo "Build completed successfully!"
echo "You can now run: docker-compose up --build"
