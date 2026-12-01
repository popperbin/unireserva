# UniReserva

Prototipo de consola para administrar recursos universitarios, solicitar reservas, decidir su aprobación y consultar su uso. Ejecuta Java 21 en un solo proceso y conserva los datos en memoria hasta salir.

## Ejecutar

Desde la raíz del repositorio, con JDK 21 activo, ejecuta en PowerShell los siguientes comandos. El Wrapper descarga Maven y los artefactos de compilación en el primer uso.

```powershell
.\mvnw.cmd verify
java -jar target\unireserva-0.1.0-SNAPSHOT.jar
```

En Linux o macOS usa `./mvnw verify` y `java -jar target/unireserva-0.1.0-SNAPSHOT.jar`. Si el Wrapper selecciona otra versión de Java en Windows, consulta la [guía de incorporación](docs/incorporacion.md).

## Demostración por consola

Al iniciar, escribe el ID del actor. El menú principal ofrece usuarios y recursos (1), reservas y reportes (2), cambiar de usuario (3) y salir (0). En los submenús, 0 vuelve al principal. Cambia de actor dentro de la misma ejecución para conservar las solicitudes.

| ID inicial | Actor | Operaciones para demostrar |
|---|---|---|
| 1 | Ana, administradora | Registra usuarios y recursos, asigna roles, modifica recursos y cambia su disponibilidad. |
| 2 | Raul, responsable | Aprueba, rechaza y finaliza. Consulta reservas, historial y los cuatro reportes. |
| 3 y 4 | Sofia y Lucas, solicitantes | Crean solicitudes, consultan las propias, cancelan y ven sus avisos. |

Para reproducir la demostración completa desde una sesión nueva del JAR, ejecuta uno de estos comandos. La [entrada de la demostración](docs/demo/entrada.txt) contiene una respuesta por línea.

```powershell
Get-Content docs/demo/entrada.txt | java -jar target/unireserva-0.1.0-SNAPSHOT.jar
```

```bash
java -jar target/unireserva-0.1.0-SNAPSHOT.jar < docs/demo/entrada.txt
```

| Líneas de entrada | Qué mostrar |
|---|---|
| 1–30 | Ana registra a Lina (ID 5), le asigna el rol solicitante y registra la sala 6. La modifica, la inactiva y comprueba la lista de disponibles antes y después de reactivarla. |
| 31–67 | Sofia prueba una fecha final anterior al inicio, un recurso en mantenimiento y una aprobación sin permiso. Crea tres solicitudes de Sala Taller (08–10, 09–11, 10–12) y una tutoría en Sala 101. |
| 68–81 | Lucas comprueba que su lista está vacía, intenta consultar reservas e historial ajenos y crea su seminario. |
| 82–103 | Raul aprueba la primera solicitud. El cruce impide aprobar la segunda, que sigue pendiente. Aprueba la consecutiva, rechaza expresamente la segunda, finaliza la primera y consulta historial y filtros. |
| 104–112 | Sofia cancela la tutoría y consulta los avisos de aprobación, rechazo y cancelación. |
| 113–122 | Raul intenta reaprobar la tutoría cancelada, lista las cinco reservas y abre los reportes. Queda una en cada estado. Sofia suma cuatro solicitudes y Lucas una. Sala Taller tiene tres solicitudes y dos horas de utilización. |

## Código y pruebas

`Main.armar` conecta los menús con servicios de `application` y repositorios en `infrastructure/memoria`. Las entidades y las reglas de fechas y transiciones están en `domain`. Las pruebas de JUnit están en `src/test/java`. El recorrido para explicar una aprobación y repartir la sustentación entre Mateo Avellaneda y Nicolain de Castro se encuentra en el [diseño mínimo, sección 10](docs/diseno-minimo.md#10-verificación-y-lectura-del-código).

La versión integrada en `main` (`8821e23`) pasó 53 pruebas con cero fallos, errores y omitidas. La demostración local reprodujo los diez casos del enunciado. [Compilación, pruebas y arranque del JAR en GitHub Actions](https://github.com/popperbin/unireserva/actions/runs/46664899292)

[Cómo colaborar](CONTRIBUTING.md) · [Instrucciones para asistentes](AGENTS.md)
