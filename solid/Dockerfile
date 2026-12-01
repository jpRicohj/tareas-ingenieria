# syntax=docker/dockerfile:1

FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /src

COPY pom.xml ./
RUN mvn -B -q dependency:go-offline

COPY src ./src
RUN mvn -B -q package -DskipTests

# Lombok y JUnit solo se usan en compilación/pruebas; el runtime es Java puro.
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /src/target/classes ./classes

ENTRYPOINT ["java", "-cp", "/app/classes"]
CMD ["mx.fi.solid.Solid"]
