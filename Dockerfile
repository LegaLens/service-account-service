# Use an official OpenJDK runtime as a parent image
FROM openjdk:17-alpine

# Set the working directory inside the container
WORKDIR /app

RUN chmod 1777 /tmp

# Copy the Maven wrapper and pom.xml files
COPY mvnw ./
COPY pom.xml ./
COPY .mvn .mvn

RUN chmod +x mvnw

# Copy the source code
COPY src src

# Set environment variable for port
ENV SERVER_PORT=8080

# Package the application
RUN ./mvnw clean package -DskipTests

# Expose port 8080
EXPOSE 8080

# Run the Spring Boot application
CMD ["java", "-jar", "target/account-service-0.0.1-SNAPSHOT.jar"]
