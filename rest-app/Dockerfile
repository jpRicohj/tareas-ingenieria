# syntax=docker/dockerfile:1

# Etapa 1: compilar el WAR con Java 25 (Payara 7 corre sobre JDK 25).
# El pom usa ${maven.compiler.release} pero no define la propiedad, por eso
# se pasa -Dmaven.compiler.release=21 explícitamente.
FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /src

COPY pom.xml ./
RUN mvn -B -q dependency:go-offline

COPY src ./src
RUN mvn -B -q package -DskipTests -Dmaven.compiler.release=21

# Etapa 2: Payara 7 (Jakarta EE 11). El WAR se copia al autodeploy del dominio.
FROM payara/server-full:7.2026.11-jdk25
COPY --from=build /src/target/rest-app.war \
     /opt/payara/appserver/glassfish/domains/domain1/autodeploy/rest-app.war

EXPOSE 8080 8181 4848
