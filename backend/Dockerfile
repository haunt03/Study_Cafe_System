# Stage 1: build JAR bằng Maven image (không phụ thuộc mvnw trên Windows)
FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -q -DskipTests package

# Stage 2: chạy bằng JRE
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/study-cafe-*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
