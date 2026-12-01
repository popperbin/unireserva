# UniReserva

Prototipo académico de gestión de recursos y reservas universitarias (Arquitectura de Software Empresarial).

Aplicación **Java 21 de consola** con arquitectura hexagonal simplificada, persistencia relacional en **PostgreSQL mediante JDBC puro** (sin ORM ni frameworks de aplicación), CQRS básico, inyección por constructor y patrones GoF **Observer** y **Facade**.

| Integrante | Área |
|---|---|
| Mateo Avellaneda | Arquitectura, contratos, reservas, historial, reportes, auditoría y documentación |
| Nicolain de Castro | Persistencia PostgreSQL/JDBC, usuarios, recursos, consola, notificaciones y patrones |

## Requisitos

- **JDK 21** (Maven no se instala: `mvnw` / `mvnw.cmd` lo descargan automáticamente).
- **PostgreSQL** (versión 15 o superior, en ejecución local en el puerto `5432` o equivalente).
- **Git**.

## Configuración de PostgreSQL desde cero

1. Instala PostgreSQL (por ejemplo en Windows con el instalador oficial o `winget install PostgreSQL.PostgreSQL`) y asegúrate de que el servicio esté iniciado.
2. Crea el usuario y la base de datos `unireserva` con `psql` (conectado como `postgres`):

```sql
CREATE USER unireserva WITH PASSWORD 'tu_clave_local';
CREATE DATABASE unireserva OWNER unireserva;
```

3. *(Opcional)* Aplica manualmente el script del esquema para verificarlo desde `psql`:

```powershell
psql -h localhost -p 5432 -U unireserva -d unireserva -f src\main\resources\sql\schema.sql
```

> Al arrancar la aplicación (`Main`), `InicializadorEsquemaPostgres` ejecuta [`src/main/resources/sql/schema.sql`](src/main/resources/sql/schema.sql) de forma idempotente (`CREATE TABLE IF NOT EXISTS`), y `DatosDemo` carga los usuarios y recursos iniciales solo si no existen previamente.

4. Configura las variables de entorno de conexión (toma como referencia [`.env.example`](.env.example); **no guardes contraseñas reales en el repositorio**):

Windows (PowerShell):

```powershell
$env:UNIRESERVA_DB_URL = "jdbc:postgresql://localhost:5432/unireserva"
$env:UNIRESERVA_DB_USER = "unireserva"
$env:UNIRESERVA_DB_PASSWORD = "tu_clave_local"
```

Linux o macOS:

```bash
export UNIRESERVA_DB_URL="jdbc:postgresql://localhost:5432/unireserva"
export UNIRESERVA_DB_USER="unireserva"
export UNIRESERVA_DB_PASSWORD="tu_clave_local"
```

## Compilar, probar y ejecutar

Windows (PowerShell), desde la raíz del repositorio:

```powershell
.\mvnw.cmd test                                     # pruebas unitarias (adaptadores en memoria)
.\mvnw.cmd verify                                   # pruebas unitarias + integracion real con PostgreSQL + JAR
java -jar target\unireserva-0.1.0-SNAPSHOT.jar      # ejecuta la aplicacion contra PostgreSQL
```

Linux o macOS:

```bash
./mvnw test
./mvnw verify
java -jar target/unireserva-0.1.0-SNAPSHOT.jar
```

Si `.\mvnw.cmd -v` no muestra Java 21, ver la [guía de incorporación](docs/incorporacion.md).

## Estructura

```text
.github/workflows/ci.yml                  CI con contenedor PostgreSQL real
.env.example                              Variables de entorno de ejemplo (sin secretos)
src/main/resources/sql/schema.sql         Esquema relacional (5 tablas, FK, CHECK, indices y GiST)
src/main/java/com/unireserva/
  Main.java                               Arranque y composicion de objetos con PostgreSQL
  domain/                                 Entidades inmutables, enums y reglas propias
  application/                            Puertos (incl. Transaccion), comandos, consultas, Observer y Facade
  infrastructure/
    postgresql/                           Adaptadores JDBC, transacciones e inicializador de esquema
    memoria/                              Adaptadores en memoria reservados para pruebas unitarias
  consola/                                Menus de consola e inicializacion idempotente de demo
src/test/java/                            Pruebas unitarias (*Tests) y de integracion PostgreSQL (*IT)
```

Colaboración: [CONTRIBUTING.md](CONTRIBUTING.md) · Asistentes de IA: [AGENTS.md](AGENTS.md)
