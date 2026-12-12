
FROM maven:3.9.12-eclipse-temurin-21 AS build

WORKDIR /app

COPY pom.xml .
COPY src ./src

RUN mvn clean package -DskipTests

FROM eclipse-temurin:21-jre

WORKDIR /app

COPY --from=build /app/target/stockflow-1.0.0.jar app.jar

EXPOSE 7070

ENTRYPOINT ["java", "-jar", "app.jar"]
