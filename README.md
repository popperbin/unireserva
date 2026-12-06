# UniReserva

Prototipo académico de gestión de recursos y reservas universitarias (Arquitectura de Software Empresarial).

Aplicación **Java 21 de consola**, sin frameworks ni base de datos. Los datos viven en memoria y se pierden al cerrar el programa.

El prototipo funcional está integrado en `main`. Incluye usuarios y roles, recursos, reservas, aprobación/rechazo/cancelación/finalización, control de disponibilidad y conflictos, historial, avisos y cuatro reportes. Arquitectura hexagonal simplificada, Repository, DI manual por constructor, CQRS básico, Facade y Observer.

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

Al iniciar, introduce el identificador de un usuario de demostración: 1 (administradora), 2 (responsable), 3 o 4 (solicitantes). En el menú principal, 1 abre usuarios y recursos, 2 abre reservas y reportes, 3 cambia de usuario y 0 sale. Los servicios aplican los permisos del rol.

Para demostrar los conflictos de horario, crea dos solicitudes pendientes y solapadas para el mismo recurso como solicitante. Cambia al usuario responsable, aprueba la primera e intenta aprobar la segunda. Comprueba que la segunda permanece `PENDIENTE` y consulta el historial de la primera. Vuelve al usuario solicitante para ver el aviso de aprobación.

- [Código funcional de referencia](https://github.com/popperbin/unireserva/commit/8821e2335827a24ad5568d74a26e2643f84e8eca).
- La [CI del código integrado](https://github.com/popperbin/unireserva/actions/runs/46664899292) completó la verificación. La ejecución local de `mvnw.cmd -B verify` sobre `8821e23` pasó las 53 pruebas con cero fallos, errores u omisiones.
- El apartado 17 del informe académico describe las diez pruebas de aceptación, sus resultados y las capturas de la ejecución por consola.

La demostración se ejecuta en una sola JVM con usuarios ficticios y datos en memoria. La utilización se expresa en horas de reservas FINALIZADAS; los recursos más solicitados incluyen cualquier estado.
