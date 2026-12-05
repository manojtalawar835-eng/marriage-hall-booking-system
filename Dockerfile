@'
FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/marriage-hall-booking-1.0.0.jar app.jar
EXPOSE 8080
CMD ["java", "-jar", "app.jar"]
'@ | Set-Content -Encoding UTF8 Dockerfile