# ISII-2026B — guía de ejecución

Repositorio con cinco proyectos independientes de la materia. Cada uno vive en
su carpeta y se ejecuta de forma distinta: dos son aplicaciones web con Docker,
dos son programas de consola y uno es una aplicación de escritorio JavaFX.

Esta guía documenta **dónde está cada proyecto, cómo se ejecuta y cómo se usa**.

## Mapa rápido

| Proyecto | Ruta | Tipo | Cómo se ejecuta | URL / salida |
|---|---|---|---|---|
| `todo-app` | `todo-app/` + `todo-app-infra/` | Web JSF + MySQL | `cd todo-app-infra && docker compose up -d --build` | http://localhost:8080/todo-app/ |
| `rest-app` | `rest-app/` | API REST Jakarta EE | `docker compose --profile web up -d --build rest-app` | http://localhost:8081/rest-app/api/ |
| `patrones` | `patrones/` | Consola (Java 26) | `./patrones/run.sh` | Texto en la terminal |
| `solid` | `solid/` | Consola (Java 21) | `./solid/run.sh` | Texto en la terminal |
| `FlyTree` | `FlyTree/` | Escritorio JavaFX | `cd FlyTree && ./mvnw javafx:run` | Ventana gráfica |

## Requisitos

- **Docker con el plugin Compose v2** para `todo-app` y `rest-app`:

  ```bash
  docker compose version
  ```

  En Arch/CachyOS: `sudo pacman -S docker-compose`.

- **Nada más** para `patrones`, `solid` y `FlyTree`: no hace falta instalar Java
  ni Maven. Cada proyecto trae su Maven Wrapper (`mvnw`) y `tools/jdkw` descarga
  el JDK que necesite.

- Para `FlyTree` sí necesitas una sesión gráfica (X11/Wayland).

## Wrapper de Java (`tools/jdkw`)

Descarga un JDK de Adoptium a una caché local y ejecuta un comando con él. No
requiere `sudo` ni instala nada en `/usr/lib/jvm`.

```bash
./tools/jdkw 26 java -version
./tools/jdkw 21 ./mvnw -v
```

- Caché: `${XDG_CACHE_HOME:-$HOME/.cache}/jdkw/jdk-<versión>/`.
- La primera vez descarga (~150 MB); después reutiliza.
- Variables: `JDKW_HOME` (ubicación de la caché) y `JDKW_IMAGE_TYPE`
  (`jdk` o `jre`).

Los `run.sh` de `patrones` y `solid` ya lo usan por ti.

---

## 1. `todo-app` — aplicación web completa

**Rutas**

```text
todo-app/                       # código Java/Maven (WAR)
todo-app-infra/                 # Docker Compose, MySQL, Payara, scripts
todo-app-infra/.env             # credenciales locales (no se versiona)
todo-app-infra/db/schema.sql    # tablas usuarios y todos
todo-app-infra/db/seed.sql      # datos iniciales
```

**Qué es:** lista de tareas multiusuario con registro, login, sesión, i18n y
persistencia en MySQL. Arquitectura por capas: `web` (JSF) → `service` →
`repository` (JPA) → MySQL.

**Cómo se ejecuta**

```bash
cd todo-app-infra
docker compose up -d --build
docker compose logs -f payara     # ver compilación, datasource y deploy
```

No hace falta Maven en el host: la imagen de Payara compila el WAR, instala el
driver JDBC, crea el datasource `jdbc/TodoDS` y despliega la aplicación.

> El contexto de build es la carpeta padre, así que `todo-app/` y
> `todo-app-infra/` deben estar como carpetas hermanas (como en este repo).

**Cómo se usa**

1. Abre http://localhost:8080/todo-app/ → redirige a `login.xhtml`.
2. Pulsa **Registrarse** y crea una cuenta (nombre, usuario, contraseña y
   confirmación).
3. Al registrarte entras directo a `todos.xhtml`.
4. En **Nueva tarea** escribe una descripción y pulsa **Agregar**.
5. En cada tarea pendiente puedes **Editar**, **Eliminar** o marcarla como
   **Atendida**; las atendidas se pueden **Reabrir** o eliminar.
6. Puedes cambiar el idioma (español, inglés, francés) desde la barra superior.
7. `http://localhost:8080/todo-app/users.xhtml` muestra la lista de usuarios
   registrados (requiere sesión).

**URLs y puertos**

| Qué | URL |
|---|---|
| Aplicación | http://localhost:8080/todo-app/ |
| Consola Payara | http://localhost:4848 (`admin` / `admin`) |
| MySQL desde el host | `localhost:3307` |
| MySQL desde Payara | `mysql:3306` |

**Credenciales**

- Consola Payara: `admin` / `admin` (valor por defecto de la imagen; el
  `PAYARA_ADMIN_PASSWORD` del `.env` **no** se aplica).
- MySQL: usuario, contraseña y base están en `todo-app-infra/.env`
  (`MYSQL_USER`, `MYSQL_PASSWORD`, `MYSQL_DATABASE`).
- Usuarios de la aplicación: no hay precargados; se crean desde el registro.
  Las contraseñas se guardan con BCrypt en `usuarios.password_hash`.

**Comandos útiles**

```bash
cd todo-app-infra

docker compose ps                 # estado de mysql y payara
docker compose logs --tail=100 mysql
docker compose down               # detener (conserva datos)
docker compose down -v            # detener y borrar la base de datos
docker compose up -d --build      # reconstruir tras cambiar código o .env
```

Probar el datasource desde Payara:

```bash
docker exec todo-payara /opt/payara/appserver/bin/asadmin \
  --user admin --passwordfile /opt/payara/passwordFile \
  ping-connection-pool TodoPool
```

Ver las tablas:

```bash
docker exec todo-mysql sh -c \
  'mysql -u"$MYSQL_USER" -p"$MYSQL_PASSWORD" "$MYSQL_DATABASE" -e "SHOW TABLES;"'
```

---

## 2. `rest-app` — API REST (Jakarta EE 11)

**Ruta:** `rest-app/`

**Qué es:** API REST de práctica sobre Payara 7 (Jakarta EE 11). No usa base de
datos: los usuarios viven en memoria y se pierden al reiniciar el contenedor.

**Cómo se ejecuta**

```bash
# desde la raíz del repo
docker compose --profile web up -d --build rest-app
```

El WAR se compila dentro de Docker (`rest-app.war`) y Payara lo despliega
automáticamente.

**Endpoints**

Base: `http://localhost:8081/rest-app/api`

| Método | Ruta | Qué hace |
|---|---|---|
| `GET` | `/jee` | Ping: `ping Jakarta EE` |
| `POST` | `/jee` | Ping por POST: `ping Jakarta EE - POST` |
| `GET` | `/jee/hello/{nombre}/{paterno}` | Saludo por path: `Hola Ana - Pérez` |
| `GET` | `/jee/hi?nombre=...&paterno=...` | Saludo por query |
| `POST` | `/jee/hi` | Saludo por formulario (`nombre`) |
| `GET` | `/users/all` | Lista de usuarios (JSON/XML) |
| `POST` | `/users/add` | Agrega un usuario (`{"nombre":"Ana"}`) |
| `GET` | `/users/{id}` | Busca un usuario por id |

**Ejemplos con `curl`**

```bash
# ping
curl http://localhost:8081/rest-app/api/jee

# saludo por path
curl http://localhost:8081/rest-app/api/jee/hello/Ana/Perez

# listar (al inicio devuelve [])
curl http://localhost:8081/rest-app/api/users/all

# agregar
curl -X POST -H 'Content-Type: application/json' \
  -d '{"nombre":"Ana"}' \
  http://localhost:8081/rest-app/api/users/add

# buscar (usa el id devuelto por el alta)
curl http://localhost:8081/rest-app/api/users/<id>
```

**Detener**

```bash
docker compose --profile web down
```

> El contenedor se llama `isii-rest-app` y publica `127.0.0.1:8081`. No expone
> la consola de Payara.

---

## 3. `patrones` — demos de patrones de diseño (Java 26)

**Ruta:** `patrones/`

**Qué es:** ejemplos ejecutables de patrones creacionales, estructurales y de
comportamiento. Son demostraciones: **imprimen en consola**, no hacen operaciones
reales (no hay base de datos ni red).

**Cómo se ejecuta**

```bash
# desde la raíz del repo
./patrones/run.sh
```

La primera vez descarga un JDK 26 en caché y compila con `mvnw`; las siguientes
reutilizan todo. El `main` por defecto es `mx.fi.patrones.Patrones` (Singleton):

```text
idioma: es
idioma: en
```

**Otros demos**

```bash
./patrones/run.sh <clase-principal>
```

| Categoría | Clase | Patrón |
|---|---|---|
| Creacional | `mx.fi.patrones.creacional.abstracfactory.Cliente` | Abstract Factory |
| Creacional | `mx.fi.patrones.creacional.builder.Cliente` | Builder |
| Creacional | `mx.fi.patrones.creacional.builder.moderno.Client` | Builder (moderno) |
| Creacional | `mx.fi.patrones.creacional.prototipo.Cliente` | Prototype |
| Creacional | `mx.fi.patrones.Patrones` | Singleton |
| Estructural | `mx.fi.patrones.estructural.adapter.Cliente` | Adapter |
| Estructural | `mx.fi.patrones.estructural.bridge.Client` | Bridge |
| Estructural | `mx.fi.patrones.estructural.composite.Cliente` | Composite |
| Estructural | `mx.fi.patrones.estructural.decorador.Cliente` | Decorator |
| Estructural | `mx.fi.patrones.estructural.facade.Cliente` | Facade |
| Estructural | `mx.fi.patrones.estructural.fly.Main` | Flyweight |
| Estructural | `mx.fi.patrones.estructural.proxy.Cliente` | Proxy |
| Comportamiento | `mx.fi.patrones.comportamiento.chain.Cliente` | Chain of Responsibility |
| Comportamiento | `mx.fi.patrones.comportamiento.command.Cliente` | Command |
| Comportamiento | `mx.fi.patrones.comportamiento.interprete.Cliente` | Interpreter |
| Comportamiento | `mx.fi.patrones.comportamiento.iterador.Cliente` | Iterator |
| Comportamiento | `mx.fi.patrones.comportamiento.mediador.Cliente` | Mediator |
| Comportamiento | `mx.fi.patrones.comportamiento.memento.Cliente` | Memento |
| Comportamiento | `mx.fi.patrones.comportamiento.observer.Cliente` | Observer |
| Comportamiento | `mx.fi.patrones.comportamiento.state.Cliente` | State |
| Comportamiento | `mx.fi.patrones.comportamiento.strategy.Cliente` | Strategy |
| Comportamiento | `mx.fi.patrones.comportamiento.tm.Cliente` | Template Method |
| Comportamiento | `mx.fi.patrones.comportamiento.visitor.Cliente` | Visitor |

Ejemplo:

```bash
./patrones/run.sh mx.fi.patrones.estructural.fly.Main
```

**Cómo se usa:** no tiene interfaz ni estado que conservar; ejecutas un demo y
lees la salida. Para ver otro patrón, cambia la clase principal.

---

## 4. `solid` — demos de principios SOLID (Java 21)

**Ruta:** `solid/`

**Qué es:** ejemplos ejecutables de los principios SOLID. Igual que `patrones`,
solo imprimen en consola.

**Cómo se ejecuta**

```bash
./solid/run.sh
```

Descarga un JDK 21 en caché, compila con `mvnw` y ejecuta el `main` por defecto
(`mx.fi.solid.Solid`), que demuestra **SRP + OCP**:

```text
abrir conexion
ejecutar insert
cerrar conexion
validar correo
enviar mail
mx.fi.solid.oc.ReportePdfService.genereReporte()
```

**Otro demo (LSP):**

```bash
./solid/run.sh mx.fi.solid.l.Cliente
```

Salida: el pato come y vuela; el pingüino solo come (no se le obliga a volar).

| Clase | Principio que demuestra |
|---|---|
| `mx.fi.solid.Solid` | SRP (separar responsabilidades) + OCP (reportes intercambiables) |
| `mx.fi.solid.l.Cliente` | LSP (el pingüino no implementa `volar`) |

**Cómo se usa:** ejecutas y lees la salida; no guarda estado ni requiere
configuración.

---

## 5. `FlyTree` — aplicación de escritorio (JavaFX)

**Ruta:** `FlyTree/`

**Qué es:** visualización del patrón **Flyweight**. Genera un bosque de hasta
5000 árboles y comparte los tipos (`Pino`, `Roble`, `Sauce`) para no duplicar
sus datos.

**Cómo se ejecuta**

```bash
cd FlyTree
./mvnw javafx:run
```

Si no tienes Java 21 instalado, usa el wrapper:

```bash
cd FlyTree
../tools/jdkw 21 ./mvnw javafx:run
```

**Cómo se usa**

1. Ajusta **Cantidad** (1–5000; por defecto 100).
2. Pulsa **Generar bosque** para dibujar los árboles.
3. Pulsa **Limpiar** para vaciar el canvas.
4. La barra inferior muestra: árboles dibujados, flyweights creados y los tipos
   disponibles.

**Notas**

- No está dockerizado: es una app gráfica, no un servicio web.
- Si la ventana no aparece en Wayland: `GDK_BACKEND=x11 ./mvnw javafx:run`.
- En Windows usa `mvnw.cmd javafx:run` (requiere un JDK 21 instalado).

---

## Estructura del repositorio

```text
ISII-2026B/
├── README.md                        # esta guía
├── docker-compose.yml               # rest-app (perfil web)
├── .dockerignore                    # contexto de build de todo-app
├── tools/
│   └── jdkw                         # descarga/ejecuta un JDK sin instalarlo
│
├── todo-app/                        # código de la app web (WAR)
│   ├── pom.xml
│   ├── mvnw
│   └── src/main/{java,webapp}/
├── todo-app-infra/                  # infraestructura de todo-app
│   ├── docker-compose.yml           # MySQL + Payara automático
│   ├── .env                         # credenciales locales (no versionado)
│   ├── db/{schema.sql,seed.sql}
│   ├── docker/payara/
│   │   ├── Dockerfile               # compila el WAR y prepara Payara
│   │   └── init_0_datasource.sh     # crea TodoPool / jdbc/TodoDS
│   └── scripts/                     # flujo manual de depuración
│
├── rest-app/                        # API REST
│   ├── Dockerfile
│   ├── mvnw
│   └── src/main/java/mx/fi/isii/rest/app/
│
├── patrones/                        # consola Java 26
│   ├── run.sh                       # JDK 26 vía jdkw + mvnw
│   ├── Dockerfile                   # alternativa: compilar en Docker
│   └── src/main/java/mx/fi/patrones/
│
├── solid/                           # consola Java 21
│   ├── run.sh                       # JDK 21 vía jdkw + mvnw
│   ├── Dockerfile                   # alternativa: compilar en Docker
│   └── src/main/java/mx/fi/solid/
│
└── FlyTree/                         # escritorio JavaFX
    ├── mvnw
    └── src/main/java/mx/fi/flytree/
```

---

## Resumen de comandos

```bash
# --- todo-app (MySQL + Payara) ---
cd todo-app-infra
docker compose up -d --build
docker compose logs -f payara
# http://localhost:8080/todo-app/
docker compose down          # o `down -v` para borrar la base

# --- rest-app (API en Payara 7) ---
cd ..
docker compose --profile web up -d --build rest-app
# http://localhost:8081/rest-app/api/jee
docker compose --profile web down

# --- patrones (consola, Java 26) ---
./patrones/run.sh
./patrones/run.sh mx.fi.patrones.estructural.fly.Main

# --- solid (consola, Java 21) ---
./solid/run.sh
./solid/run.sh mx.fi.solid.l.Cliente

# --- FlyTree (escritorio, JavaFX) ---
cd FlyTree
./mvnw javafx:run
```

## Problemas comunes

| Síntoma | Causa / solución |
|---|---|
| `docker compose: command not found` | Instala el plugin v2: `sudo pacman -S docker-compose`. |
| El puerto 8080, 8081, 3307 o 4848 está ocupado | Detén el proceso o cambia el puerto en el Compose/`.env`. |
| `todo-app` no conecta a MySQL | Espera a que MySQL esté `healthy`; revisa `docker compose logs payara`. |
| Cambié credenciales en `.env` y no aplican | Recrea: `docker compose down && docker compose up -d --build`. |
| Los usuarios de `rest-app` desaparecen | Es en memoria; se pierden al reiniciar el contenedor. |
| La primera ejecución de `run.sh` tarda | Descarga el JDK y las dependencias; luego queda en caché. |
| `FlyTree` no abre ventana en Wayland | Prueba `GDK_BACKEND=x11 ./mvnw javafx:run`. |
| Los scripts manuales de Payara fallan con la contraseña del `.env` | La consola usa `admin`/`admin`, no `PAYARA_ADMIN_PASSWORD`. |
