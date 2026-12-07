# UniReserva

Prototipo académico de gestión de recursos y reservas universitarias (Arquitectura de Software Empresarial).

Aplicación **Java 21 de consola** con arquitectura hexagonal simplificada, persistencia relacional en **PostgreSQL mediante JDBC puro** (sin ORM ni frameworks de aplicación), CQRS básico, inyección por constructor y patrones GoF **Observer** y **Facade**.

Incluye usuarios y roles, recursos, reservas, aprobación, rechazo, cancelación, finalización, control de disponibilidad y conflictos, historial, avisos y cuatro reportes. Los datos se conservan al cerrar la consola.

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
2. Crea **dos bases de datos y dos usuarios separados** con `psql` (conectado como `postgres`). Usa `unireserva` para la aplicación y `unireserva_test` para las pruebas de integración. Si ya existen, utiliza la configuración de esas bases.

```sql
CREATE USER unireserva WITH PASSWORD 'tu_clave_local';
CREATE USER unireserva_test WITH PASSWORD 'tu_clave_local_de_pruebas';
CREATE DATABASE unireserva OWNER unireserva;
CREATE DATABASE unireserva_test OWNER unireserva_test;
REVOKE CONNECT ON DATABASE unireserva FROM PUBLIC;
REVOKE CONNECT ON DATABASE unireserva_test FROM PUBLIC;
```

> `PersistenciaPostgresIT` exige las tres variables `UNIRESERVA_TEST_DB_*`. Antes de inicializar el esquema o ejecutar `TRUNCATE TABLE`, verifica en la misma conexión que tanto la base como el usuario sean `unireserva_test` y que difieran de la configuración operativa. La limpieza se limita a las cinco tablas del esquema `public`.

3. *(Opcional)* Aplica manualmente el script del esquema sobre `unireserva` para verificarlo desde `psql`:

```powershell
psql -h localhost -p 5432 -U unireserva -d unireserva -f src\main\resources\sql\schema.sql
```

> Al arrancar la aplicación (`Main`), `InicializadorEsquemaPostgres` ejecuta [`src/main/resources/sql/schema.sql`](src/main/resources/sql/schema.sql) de forma idempotente (`CREATE TABLE IF NOT EXISTS`), y `DatosDemo` siembra los usuarios y recursos iniciales solo cuando las tablas están vacías (modificar o renombrar un recurso no recrea los datos originales al reiniciar).

4. Para ejecutar `Main` desde NetBeans o desde la terminal, copia [`.env.example`](.env.example) a `.env` en la raíz del proyecto y completa `UNIRESERVA_DB_PASSWORD` con la contraseña del usuario de PostgreSQL. Usa texto UTF-8 y escribe los valores directamente después de `=`. Git ignora `.env`. En el IDE, usa Java 21, el directorio de trabajo del proyecto y la clase `com.unireserva.Main`.

También puedes configurar la conexión en la terminal. Las propiedades de Java tienen prioridad sobre las variables de entorno, y las variables tienen prioridad sobre `.env`. Las pruebas de integración requieren su propia configuración en el entorno.

Windows (PowerShell):

```powershell
$env:UNIRESERVA_DB_URL = "jdbc:postgresql://localhost:5432/unireserva"
$env:UNIRESERVA_DB_USER = "unireserva"
$env:UNIRESERVA_DB_PASSWORD = "tu_clave_local"

$env:UNIRESERVA_TEST_DB_URL = "jdbc:postgresql://localhost:5432/unireserva_test"
$env:UNIRESERVA_TEST_DB_USER = "unireserva_test"
$env:UNIRESERVA_TEST_DB_PASSWORD = "tu_clave_local_de_pruebas"
```

Linux o macOS:

```bash
export UNIRESERVA_DB_URL="jdbc:postgresql://localhost:5432/unireserva"
export UNIRESERVA_DB_USER="unireserva"
export UNIRESERVA_DB_PASSWORD="tu_clave_local"

export UNIRESERVA_TEST_DB_URL="jdbc:postgresql://localhost:5432/unireserva_test"
export UNIRESERVA_TEST_DB_USER="unireserva_test"
export UNIRESERVA_TEST_DB_PASSWORD="tu_clave_local_de_pruebas"
```

## Compilar, probar y ejecutar

Windows (PowerShell), desde la raíz del repositorio:

```powershell
.\mvnw.cmd test                                     # pruebas unitarias (adaptadores en memoria)
.\mvnw.cmd package                                  # pruebas unitarias + JAR ejecutable
java -jar target\unireserva-0.1.0-SNAPSHOT.jar       # ejecuta la aplicacion contra unireserva (operativa)
.\mvnw.cmd verify                                   # pruebas unitarias + integracion en unireserva_test + JAR
```

Linux o macOS:

```bash
./mvnw test
./mvnw package
java -jar target/unireserva-0.1.0-SNAPSHOT.jar
./mvnw verify
```

Si `.\mvnw.cmd -v` no muestra Java 21, ver la [guía de incorporación](docs/incorporacion.md).

## Demostración y verificación

Material de sustentación del PR #14: [informe final](docs/informe-final.md), [diagramas](docs/diagramas.md) y [guion de demostración con dos sesiones](docs/demo/guion.md). Los tres usan como referencia el mismo commit de implementación, `5004ec8`.

En una base recién inicializada, el usuario 1 es la administradora, el 2 es el responsable y los usuarios 3 y 4 son solicitantes. En el menú principal, 1 abre usuarios y recursos, 2 abre reservas y reportes, 3 cambia de usuario y 0 sale. Los servicios aplican los permisos del rol.

Para demostrar los conflictos de horario, crea dos solicitudes pendientes y solapadas para el mismo recurso como solicitante. Cambia al responsable, aprueba la primera e intenta aprobar la segunda. Comprueba que la segunda permanece `PENDIENTE` y consulta el historial de la primera. Vuelve al solicitante para ver el aviso. Cierra el JAR, vuelve a iniciarlo con la misma configuración y consulta las reservas guardadas.

La utilización se expresa en horas de reservas `FINALIZADAS`. El reporte de recursos más solicitados cuenta reservas de cualquier estado. El apartado 17 del informe documenta los diez casos de aceptación comprobados con PostgreSQL. `PersistenciaPostgresIT` también los verifica.

## Estructura

```text
.github/workflows/ci.yml                  CI con PostgreSQL 17 (base operativa y base de pruebas separadas)
.env.example                              Variables de entorno de ejemplo (operativa y pruebas, sin secretos)
src/main/resources/sql/schema.sql         Esquema relacional (5 tablas, FK, CHECK, indices y GiST)
src/main/java/com/unireserva/
  Main.java                               Arranque y composicion de objetos con PostgreSQL
  domain/                                 Entidades inmutables, enums y reglas propias
  application/                            Puertos (Transaccion), PersistenciaException, comandos, consultas, Observer y Facade
  infrastructure/
    postgresql/                           Adaptadores JDBC, configuracion separada, transacciones e inicializador
    memoria/                              Adaptadores en memoria reservados para pruebas unitarias
  consola/                                Menus de consola (manejo seguro de errores) e inicializacion demo
src/test/java/                            Pruebas unitarias (*Tests) y de integracion PostgreSQL (*IT)
```

Colaboración: [CONTRIBUTING.md](CONTRIBUTING.md) · Asistentes de IA: [AGENTS.md](AGENTS.md)
