# syntax=docker/dockerfile:1

# patrones declara maven.compiler.release=26, así que compila con JDK 26.
FROM maven:3.9-eclipse-temurin-26 AS build
WORKDIR /src

COPY pom.xml ./
RUN mvn -B -q dependency:go-offline

COPY src ./src
RUN mvn -B -q package -DskipTests

# Lombok es solo de compilación y no hay dependencias de runtime:
# basta con las clases compiladas.
FROM eclipse-temurin:26-jre
WORKDIR /app
COPY --from=build /src/target/classes ./classes

ENTRYPOINT ["java", "-cp", "/app/classes"]
CMD ["mx.fi.patrones.Patrones"]
