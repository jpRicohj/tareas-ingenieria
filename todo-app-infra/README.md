# TODO App Infraestructura

Repositorio de infraestructura local para **TODO App**: Docker Compose, Payara 6, MySQL 8.4, driver JDBC, esquema SQL y scripts administrativos.

Este repositorio se utiliza junto con el repositorio de código `todo-app`. Ambos deben estar clonados como carpetas hermanas: el `Dockerfile` compila el WAR desde `../todo-app`. La variable `APP_WORKSPACE_PATH` solo afecta al montaje de respaldo que usan los scripts manuales.

## Estructura de trabajo esperada

```text
workspace/
├── todo-app/          # Código Java/Maven; genera target/todo-app.war
└── todo-app-infra/    # Este repositorio
```

## Inicio rápido (automático)

La imagen de Payara compila el WAR, instala el driver JDBC, crea el datasource
`jdbc/TodoDS` y despliega la aplicación. **No necesitas Maven en el host ni
ejecutar los scripts a mano.**

Requisitos:

- Docker con el plugin Compose v2 (`docker compose version`).
- Haber clonado `todo-app` y `todo-app-infra` como carpetas hermanas, porque el
  contexto de build es el directorio padre que contiene ambas.

Pasos:

1. Crea y edita el archivo de entorno:

   ```bash
   cd todo-app-infra
   cp .env.example .env   # si aún no existe
   ```

   Cambia las contraseñas de ejemplo. No subas `.env` a GitHub.

2. Construye y levanta todo:

   ```bash
   docker compose up -d --build
   docker compose ps
   ```

3. Observa el arranque (compilación, datasource y deploy):

   ```bash
   docker compose logs -f payara
   ```

4. Abre la aplicación:

   - Aplicación: http://localhost:8080/todo-app/
   - Consola Payara: http://localhost:4848 (usuario/contraseña por defecto del contenedor: `admin` / `admin`)
   - MySQL desde el host: `localhost:3307`
   - MySQL desde Payara: `mysql:3306`

Qué ocurre dentro del contenedor:

1. La etapa Maven compila `../todo-app` y genera `todo-app.war`.
2. El WAR queda en `/opt/payara/deployments`.
3. `init_0_datasource.sh` genera los comandos de `TodoPool` y `jdbc/TodoDS`
   antes de que arranque el dominio.
4. El entrypoint de Payara ejecuta primero el datasource y luego despliega el
   WAR (en ese orden).

Si cambias credenciales en `.env`, recrea el contenedor para que se regenere la
configuración:

```bash
docker compose down
docker compose up -d --build
```

## Modo manual (scripts)

Los scripts se conservan como alternativa de depuración. Requieren JDK 17 y
Maven en el host. Además, el `asadmin` del contenedor usa por defecto
`admin`/`admin`; si tu `.env` tiene otro `PAYARA_ADMIN_PASSWORD`, ajústalo a
`admin` antes de usar este modo o cambia la contraseña del dominio.

```bash
./scripts/docker-configure-payara.sh
./scripts/docker-verify.sh
cd ../todo-app && mvn clean package -DskipTests && cd ../todo-app-infra
./scripts/deploy-app.sh
```

El despliegue automático ya no depende de estos scripts.

## Comandos útiles

```bash
docker compose ps
docker compose logs -f payara
docker compose logs -f mysql
docker compose restart payara
docker compose down
docker compose down -v  # ELIMINA también el volumen y los datos MySQL
```

Consulta [`docs/TUTORIAL.md`](docs/TUTORIAL.md) para el procedimiento completo y el orden solicitado: contenedores, esquema, datasource, aplicación y despliegue.
