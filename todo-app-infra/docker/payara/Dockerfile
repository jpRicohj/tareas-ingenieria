# syntax=docker/dockerfile:1

# ---------------------------------------------------------------------------
# Etapa 1: compilar el WAR de todo-app
# ---------------------------------------------------------------------------
FROM maven:3.9.9-eclipse-temurin-17 AS app-build
WORKDIR /src

COPY todo-app/pom.xml ./
RUN mvn -B -q dependency:go-offline

COPY todo-app/src ./src
RUN mvn -B -q package -DskipTests

# ---------------------------------------------------------------------------
# Etapa 2: bajar el conector MySQL
# ---------------------------------------------------------------------------
FROM maven:3.9.9-eclipse-temurin-17 AS jdbc-driver
ARG MYSQL_CONNECTOR_VERSION=9.4.0
RUN mvn -B -q dependency:get -Dartifact=com.mysql:mysql-connector-j:${MYSQL_CONNECTOR_VERSION}

# ---------------------------------------------------------------------------
# Etapa 3: Payara 6 con el driver, el WAR y la configuración del datasource
# ---------------------------------------------------------------------------
FROM payara/server-full:6.2025.11-jdk17

ARG MYSQL_CONNECTOR_VERSION=9.4.0

USER root

# Driver JDBC en el dominio (mismo lugar que usaba la versión anterior).
COPY --from=jdbc-driver \
     /root/.m2/repository/com/mysql/mysql-connector-j/${MYSQL_CONNECTOR_VERSION}/mysql-connector-j-${MYSQL_CONNECTOR_VERSION}.jar \
     /opt/payara/appserver/glassfish/domains/domain1/lib/mysql-connector-j.jar

# El WAR se copia a DEPLOY_DIR; el entrypoint de Payara lo despliega solo.
COPY --from=app-build /src/target/todo-app.war \
     /opt/payara/deployments/todo-app.war

# init_0 corre antes de init_1 (el que genera los comandos de deploy), así que
# los comandos del datasource quedan antes del deploy en el archivo final.
COPY todo-app-infra/docker/payara/init_0_datasource.sh \
     /opt/payara/scripts/init_0_datasource.sh

RUN chown payara:payara \
        /opt/payara/appserver/glassfish/domains/domain1/lib/mysql-connector-j.jar \
        /opt/payara/deployments/todo-app.war \
        /opt/payara/scripts/init_0_datasource.sh \
    && chmod +x /opt/payara/scripts/init_0_datasource.sh

USER payara
EXPOSE 8080 8181 4848 9009
