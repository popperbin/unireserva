# UniReserva

Prototipo académico de gestión de recursos y reservas universitarias (Arquitectura de Software Empresarial).

Aplicación **Java 21 de consola**, sin frameworks ni base de datos. Los datos viven en memoria y se pierden al cerrar el programa.

**Estado al 1 de diciembre de 2026: prototipo funcional integrado en `main` (`8821e23`).** Incluye usuarios y roles, recursos, reservas, aprobación/rechazo/cancelación/finalización, control de disponibilidad y conflictos, historial, avisos y cuatro reportes. Arquitectura hexagonal simplificada, Repository, DI manual por constructor, CQRS básico, Facade y Observer.

| Integrante | Área |
|---|---|
| Mateo Avellaneda | Arquitectura, contratos, reservas, historial, reportes e integración |
| Nicolain de Castro | Datos (ER), usuarios, recursos, consola, notificaciones, patrones y TOGAF |

## Ejecutar

Requisitos: Git y JDK 21. Maven no se instala: `mvnw` lo descarga la primera vez (necesita internet).

Windows (PowerShell), desde la raíz del repositorio:

```powershell
.\mvnw.cmd verify                                  # compila, prueba y empaqueta
java -jar target\unireserva-0.1.0-SNAPSHOT.jar     # inicia el menú interactivo
```

Linux o macOS:

```bash
./mvnw verify
java -jar target/unireserva-0.1.0-SNAPSHOT.jar
```

Si `.\mvnw.cmd -v` no muestra Java 21, ver la [guía de incorporación](docs/incorporacion.md).

## Estructura

```text
.github/workflows/ci.yml        Integración continua
.mvn/, mvnw, mvnw.cmd           Maven Wrapper
src/main/java/com/unireserva/
  Main.java                     Arranque y composición de objetos
  domain/                       Entidades, estados y reglas propias
  application/                  Puertos, comandos, consultas, Facade, Observer y validaciones
  infrastructure/memoria/       Cuatro adaptadores de repositorio
  consola/                      Menú (adaptador de entrada)
src/test/java/                  Pruebas JUnit
docs/diseno-minimo.md           Diseño ratificado, contratos y matriz histórica de requisitos
docs/incorporacion.md           Preparar el equipo
scripts/usar-jdk21.ps1          Activar JDK 21 en una terminal
pom.xml                         Compilación; única dependencia: JUnit (pruebas)
```

Colaboración: [CONTRIBUTING.md](CONTRIBUTING.md) · Asistentes de IA: [AGENTS.md](AGENTS.md)

## Demostración y verificación

El programa carga usuarios y recursos ficticios; el identificador selecciona al actor, no autentica su identidad. Usa 1 (administrador), 2 (responsable), 3 o 4 (solicitantes). Desde el menú principal, 1 abre usuarios y recursos, 2 abre reservas y reportes, 3 cambia de usuario y 0 sale. El sistema aplica permisos en los servicios. Para demostrar conflictos, crea dos solicitudes pendientes solapadas para el mismo recurso como solicitante, cambia al responsable, aprueba la primera e intenta aprobar la segunda. Comprueba que conserva PENDIENTE, consulta historial y cambia al solicitante para consultar sus avisos.

- [Código funcional de referencia](https://github.com/popperbin/unireserva/commit/8821e2335827a24ad5568d74a26e2643f84e8eca).
- [CI del PR #10](https://github.com/popperbin/unireserva/actions/runs/46034241029): 53 pruebas, 0 fallos, 0 errores, 0 omitidas, BUILD SUCCESS y prueba de arranque/cierre del JAR. Ejecución del 27/11/2026 sobre `d8f44a8`, merge de prueba de GitHub Actions para el PR #10 (head `53c9462`). `d8f44a8` y `8821e23` tienen el mismo [árbol Git](https://api.github.com/repos/popperbin/unireserva/git/trees/f0d6adda7a60868ccf7e7a4b10ef38b1038151b3). No equivale a una nueva ejecución Maven sobre el merge.
- Informe académico v1.0 (01/12/2026), apartado 17: registra diez pruebas de aceptación por consola sobre el JAR compilado desde el código integrado. [Paquete de evidencias](https://drive.google.com/file/d/16thIIWbJS__uiZFjrKrro6U1_DGED4FG/view) y [guía de sustentación](https://docs.google.com/document/d/1Wjg1M7iKvyFrNEzFsy0mbNXytvxEFhW8u9Dbt6SIZ7A/edit) (enlaces consignados en el informe; permisos sujetos a Drive).

**Límites:** aplicación secuencial de una sola JVM, datos volátiles, sin autenticación real, transacciones, servicios externos ni concurrencia multiusuario. Son decisiones del alcance académico. La utilización se expresa en horas de reservas FINALIZADAS; los recursos más solicitados incluyen cualquier estado. No se necesita script SQL.
