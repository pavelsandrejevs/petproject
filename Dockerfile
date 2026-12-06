# Stage 1: Build the application JAR
FROM maven:3.9-eclipse-temurin-21-alpine AS build
WORKDIR /workspace

COPY pom.xml ./
RUN mvn dependency:go-offline -B

COPY src ./src
RUN mvn clean package -DskipTests -B

# Stage 2: Runtime image
#FROM eclipse-temurin:21-jre-alpine
FROM eclipse-temurin:21-jdk-alpine
WORKDIR /app

COPY --from=build /workspace/target/*.jar /app/petproject.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "petproject.jar"]
