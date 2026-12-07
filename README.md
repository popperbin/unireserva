# UniReserva

Prototipo académico de gestión de recursos y reservas universitarias (Arquitectura de Software Empresarial).

Aplicación **Java 21 de consola** con arquitectura hexagonal simplificada, persistencia relacional en **PostgreSQL mediante JDBC puro** (sin ORM ni frameworks de aplicación), CQRS básico, inyección por constructor y patrones GoF **Observer** y **Facade**.

Incluye usuarios y roles, recursos, reservas, aprobación, rechazo, cancelación, finalización, control de disponibilidad y conflictos, historial, avisos y cuatro reportes. Los datos se conservan al cerrar la consola.

| Integrante | Área |
|---|---|
| Mateo Avellaneda | Arquitectura, contratos, reservas, historial, reportes, auditoría y documentación |
| Nicolain de Castro | Persistencia PostgreSQL/JDBC, usuarios, recursos, consola, notificaciones y patrones |

El [informe académico](docs/informe-final.md) explica las reglas, el diseño y la verificación. El [paquete de entrega](entrega-final/) reúne los formatos de lectura, la presentación y las matrices. En el [ensayo con Sala Taller](evidencia/entrega-final/), tres solicitudes terminaron como finalizada, rechazada y aprobada.

## Requisitos

- **JDK 21** (Maven no se instala: `mvnw` / `mvnw.cmd` lo descargan automáticamente).
- **PostgreSQL** (versión 15 o superior, en ejecución local en el puerto `5432` o equivalente).
- **Git**.

## Configuración de PostgreSQL desde cero

1. Inicia tu servidor PostgreSQL. Si aún no tienes uno, [instala PostgreSQL](https://www.postgresql.org/download/). El servidor debe ofrecer la extensión [`btree_gist`](https://www.postgresql.org/docs/17/btree-gist.html).
2. Si ya tienes una base dedicada a UniReserva y su usuario, pasa al paso 3. Si necesitas crearlos, conecta `psql` o pgAdmin a la base `postgres` con una cuenta administradora y ejecuta estas sentencias por separado. Cambia la contraseña de ejemplo por una propia.

```sql
CREATE USER unireserva WITH PASSWORD 'tu_clave_local';
CREATE DATABASE unireserva OWNER unireserva;
REVOKE CONNECT ON DATABASE unireserva FROM PUBLIC;
```

3. Copia [`.env.example`](.env.example) a `.env` en la raíz del repositorio y completa `UNIRESERVA_DB_URL`, `UNIRESERVA_DB_USER` y `UNIRESERVA_DB_PASSWORD` con los datos de tu servidor. Puedes cambiar el host, el puerto, el nombre de la base y el usuario. Usa texto UTF-8 y escribe los valores sin comillas después de `=`. Git ignora `.env`.
4. Desde VS Code, abre la carpeta que contiene `pom.xml` y selecciona **Run Java** en `src/main/java/com/unireserva/Main.java`. En otro IDE, usa el directorio de trabajo del proyecto y la clase `com.unireserva.Main`. También puedes ejecutar el JAR desde la raíz con los comandos de abajo.

Al conectarse, UniReserva aplica [`schema.sql`](src/main/resources/sql/schema.sql) y carga los datos de demostración si las tablas están vacías. El usuario de la aplicación necesita permiso para crear las tablas y, si todavía falta, instalar `btree_gist`. Las propiedades de Java tienen prioridad sobre las variables de entorno, y las variables tienen prioridad sobre `.env`.

## Configuración de las pruebas de integración

Este paso se requiere para `mvnw verify`. La aplicación usa su base operativa y `mvnw test` ejecuta las pruebas unitarias en memoria.

```sql
CREATE USER unireserva_test WITH PASSWORD 'tu_clave_local_de_pruebas';
CREATE DATABASE unireserva_test OWNER unireserva_test;
REVOKE CONNECT ON DATABASE unireserva_test FROM PUBLIC;
```

`PersistenciaPostgresIT` verifica que la conexión use la base y el usuario `unireserva_test` antes de limpiar sus cinco tablas. Exporta las tres variables de prueba en la terminal que ejecutará Maven.

Windows (PowerShell):

```powershell
$env:UNIRESERVA_TEST_DB_URL = "jdbc:postgresql://localhost:5432/unireserva_test"
$env:UNIRESERVA_TEST_DB_USER = "unireserva_test"
$env:UNIRESERVA_TEST_DB_PASSWORD = "tu_clave_local_de_pruebas"
```

Linux o macOS:

```bash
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

Entrega académica: [informe y presentación](entrega-final/README.md), [cinco ADR](docs/decisiones.md), [diagramas](docs/diagramas.md) y [guía de exposición](docs/demo/sustentacion.md).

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
