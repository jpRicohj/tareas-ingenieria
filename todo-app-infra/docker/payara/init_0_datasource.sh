#!/bin/bash
#
# Genera los comandos de creación del datasource antes de que arranque Payara.
# El entrypoint de la imagen ejecuta los init_* en orden alfabético:
#   1. init_0_datasource.sh  -> escribe $POSTBOOT_COMMANDS
#   2. init_1_generate_deploy_commands.sh -> copia ese archivo y añade el deploy
# Por eso el datasource queda creado antes de desplegar el WAR.
#
# El marcador hace la configuración idempotente ante reinicios del mismo
# contenedor. Si cambias credenciales en .env, recrea el contenedor
# (docker compose down && docker compose up -d --build).
set -euo pipefail

MARKER=/opt/payara/config/.datasource-configured

if [[ -f "$MARKER" ]]; then
  echo "[init_0_datasource] Datasource ya configurado en este contenedor; se omite."
  exit 0
fi

: "${MYSQL_DATABASE:=todo_app}"
: "${MYSQL_USER:=todo_user}"
: "${MYSQL_PASSWORD:?MYSQL_PASSWORD debe estar definido}"

: "${POSTBOOT_COMMANDS:=/opt/payara/config/post-boot-commands.asadmin}"

echo "[init_0_datasource] Generando configuración de TodoPool → jdbc/TodoDS"

cat > "$POSTBOOT_COMMANDS" <<EOF
create-jdbc-connection-pool --datasourceclassname com.mysql.cj.jdbc.MysqlDataSource --restype javax.sql.DataSource --steadypoolsize 2 --maxpoolsize 20 --property=serverName=mysql:port=3306:databaseName=${MYSQL_DATABASE}:user=${MYSQL_USER}:password=${MYSQL_PASSWORD}:useSSL=false:allowPublicKeyRetrieval=true:connectionTimeZone=SERVER TodoPool
create-jdbc-resource --connectionpoolid TodoPool --target server jdbc/TodoDS
EOF

chmod 600 "$POSTBOOT_COMMANDS"
touch "$MARKER"
echo "[init_0_datasource] Listo."
