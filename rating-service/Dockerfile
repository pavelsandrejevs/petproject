# Stage 1: Build the application JAR
FROM maven:3.9-eclipse-temurin-21-alpine AS build
WORKDIR /workspace

COPY pom.xml ./
COPY catalog-service/pom.xml ./catalog-service/
COPY rating-service/pom.xml ./rating-service/
RUN mvn -pl rating-service -am dependency:go-offline -B

COPY rating-service/src ./rating-service/src
RUN mvn -pl rating-service -am clean package -DskipTests -B

# Stage 2: Runtime image
#FROM eclipse-temurin:21-jre-alpine
FROM eclipse-temurin:21-jdk-alpine
WORKDIR /app

COPY --from=build /workspace/rating-service/target/*-*.jar /app/app.jar

EXPOSE 8082

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
