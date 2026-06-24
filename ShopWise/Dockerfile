# Stage 1: Build the application using Maven
FROM maven:3.9.6-eclipse-temurin-21 AS build
WORKDIR /app

# Copy the pom.xml file to download dependencies first (improves build caching)
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy source code and build executable jar
COPY src ./src
RUN mvn clean package -DskipTests

# Stage 2: Run the application
FROM eclipse-temurin:21-jre-jammy
WORKDIR /app

# Copy the packaged jar from builder stage
COPY --from=build /app/target/*.jar app.jar

# Expose server port
EXPOSE 8080

# Configure execution entrypoint
ENTRYPOINT ["java", "-jar", "app.jar"]
