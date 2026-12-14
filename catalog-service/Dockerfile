# Stage 1: Build the application JAR
FROM maven:3.9-eclipse-temurin-21-alpine AS build
WORKDIR /workspace

COPY pom.xml ./
COPY catalog-service/pom.xml ./catalog-service/
COPY rating-service/pom.xml ./rating-service/
RUN mvn -pl catalog-service -am dependency:go-offline -B

COPY catalog-service/src ./catalog-service/src
RUN mvn -pl catalog-service -am clean package -DskipTests -B

# Stage 2: Runtime image
#FROM eclipse-temurin:21-jre-alpine
FROM eclipse-temurin:21-jdk-alpine
WORKDIR /app

COPY --from=build /workspace/catalog-service/target/*-*.jar /app/app.jar

EXPOSE 8081

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
