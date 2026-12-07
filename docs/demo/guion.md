# Demostración y sustentación de UniReserva

El ensayo final de Sala Taller se reproduce con [estas entradas](../../evidencia/entrega-final/reproduccion/instrucciones.md). Véase la [guía por diapositiva](sustentacion.md). El recorrido de Sala 101 que sigue es histórico.

**Versión de referencia:** [PR #14 · `ea14710`](https://github.com/popperbin/unireserva/commit/ea14710ce4caa86ea7b8861c490f8f86785b1118).

Material de apoyo: [informe académico compartido](https://docs.google.com/document/d/1v1jjAtZVMeFgL8J0I3Xqz27Gxh6wwQcu5zQDGrinKbE/edit) y [diagramas](../diagramas.md).

## Preparación

1. Usa la revisión de entrega de main y ejecuta los comandos desde la raíz del proyecto. Comprueba que el código fuente y el `pom.xml` coinciden con la revisión auditada.

   ```powershell
   git diff --exit-code ea14710ce4caa86ea7b8861c490f8f86785b1118 -- src pom.xml .env.example .mvn mvnw mvnw.cmd
   java -version
   ```

2. Sigue el [README](../../README.md#configuración-de-postgresql-desde-cero) para preparar PostgreSQL. Usa una base de demostración vacía, por ejemplo `unireserva_demo`, propiedad del usuario operativo. La base de integración `unireserva_test` es separada. Cada nuevo ensayo automatizado necesita una base de demostración nueva o sin datos previos.
3. Copia `.env.example` a `.env` en la raíz y configura la URL de la base de demostración, el usuario y su contraseña. El primer arranque crea el esquema y los datos de demostración. Usa la misma configuración para ambos arranques. Verifica que las variables de entorno de esa terminal, si están definidas, apuntan a la misma base.
4. Compila con `.\mvnw.cmd package` en PowerShell o `./mvnw package` en Bash. Para reproducir también las pruebas de integración, configura `UNIRESERVA_TEST_DB_*` como indica el README y ejecuta `verify`.

## Reparto de la sustentación

| Tiempo orientativo | Integrante | Contenido |
|---|---|---|
| 0–4 min | Mateo | Problema, actores, reglas de roles y de horarios. C4 de contexto y contenedores. |
| 4–8 min | Nicolain | Adaptadores JDBC, `Main` y configuración del PR #14. ER, ADR 002 y costo de operar PostgreSQL. |
| 8–12 min | Mateo | Flujo de aprobación en Facade, CQRS y protección por GiST. Autorización y trazabilidad con P08 y P09. |
| 12–15 min | Nicolain | Observer, rollback, mantenibilidad y testeabilidad. TOGAF, indicadores propuestos y alcance de la evolución. |
| 15–20 min | Ambos | Demo por roles, reinicio del JAR, resultados de pruebas y conclusión. |

## Primer arranque · Decidir una reserva

Arranca el JAR con `java -jar target/unireserva-0.1.0-SNAPSHOT.jar`. En una base nueva aparecen, entre otros, el responsable 2, la solicitante 3 y la Sala 101 con ID 1. Toma los IDs que se impriman si haces la demostración manual sobre otros datos.

| Paso | Entrada | Evidencia esperada |
|---|---|---|
| 1 | Solicitante 3 → menú 2 → opción 1. Recurso 1, `2026-12-02 08:00` a `2026-12-02 10:00`, motivo «Clase de redes». | Reserva 1 `PENDIENTE`. |
| 2 | Repite con el mismo recurso de `2026-12-02 09:00` a `2026-12-02 11:00`, motivo «Tutoria solapada». | Reserva 2 `PENDIENTE`. Las solicitudes pendientes pueden solaparse. |
| 3 | Como solicitante, opción 2 y reserva 1. | La aprobación se deniega por rol. |
| 4 | Opción 0 para volver, 3 para cambiar al responsable 2, menú 2. Aprueba la reserva 1 con opción 2. Intenta aprobar la 2 y consulta con opción 6. | Reserva 1 `APROBADA`, reserva 2 `PENDIENTE`. Se muestra el mensaje de conflicto. |
| 5 | Opción 10, reserva 1. Luego opción 3, reserva 2, para rechazarla expresamente. Opción 5, reserva 1, para finalizarla. Opción 12, reportes. | Historial con `PENDIENTE → APROBADA` y usuario 2. Reportes con 1 finalizada, 1 rechazada, Sala 101 con 2 solicitudes y 2 h de uso. |
| 6 | Vuelve al menú principal, cambia al solicitante 3, abre menú 2 y opción 11. Sal con 0 y 0. | Avisos de aprobación y rechazo. La consola termina con «Hasta luego». |

Las fechas son datos del escenario. La regla comprueba el orden y el solapamiento de los intervalos.

## Segundo arranque · Recuperar lo registrado

Vuelve a ejecutar el JAR con la misma conexión. Como solicitante 3, usa menú 2 y opción 6 para ver las reservas, opción 10 e ID 1 para ver su historial, y opción 11 para consultar avisos. Deben aparecer los estados `FINALIZADA` y `RECHAZADA`, las transiciones previas y los dos avisos. Sal con 0 y 0.

## Repetir con entradas preparadas

Los archivos [sesión 1](sesion-1.txt) y [sesión 2](sesion-2.txt) usan los IDs y fechas de una base vacía. Ejecuta los dos comandos por separado para mostrar que son dos procesos Java.

PowerShell:

```powershell
Get-Content docs/demo/sesion-1.txt | java -jar target/unireserva-0.1.0-SNAPSHOT.jar
Get-Content docs/demo/sesion-2.txt | java -jar target/unireserva-0.1.0-SNAPSHOT.jar
```

Bash:

```bash
java -jar target/unireserva-0.1.0-SNAPSHOT.jar < docs/demo/sesion-1.txt
java -jar target/unireserva-0.1.0-SNAPSHOT.jar < docs/demo/sesion-2.txt
```

### Puntos para defender

- **Dos barreras contra solapamientos.** La aplicación explica el conflicto al usuario. PostgreSQL garantiza la exclusión por recurso para intervalos de reservas aprobadas. Dos turnos consecutivos son válidos.
- **Transacción y Observer.** Al aprobar, se guarda el nuevo estado y se publica el evento dentro de la unidad de trabajo. Historial y aviso se confirman juntos. La integración fuerza un fallo de observador y verifica el rollback.
- **Reportes.** Los roles administrador y responsable los consultan. El conteo de solicitudes incluye todos los estados y la utilización cuenta las horas finalizadas.
- **Identidad y alcance.** Elegir el ID simula el actor. Los casos probados cubren roles, sesión secuencial y persistencia tras reinicio. La autenticación real y la validación de transiciones concurrentes sobre la misma reserva quedan para evolución.

## Preguntas para intercambiar durante el ensayo

| Pregunta | Respuesta que se puede mostrar en el código |
|---|---|
| ¿Qué se cambió al migrar a PostgreSQL? | Main conecta repositorios JDBC y una transacción. Comparen el paquete domain entre 8821e23 y ea14710. Los estados y el cálculo del solapamiento siguen en las mismas clases. |
| ¿Cómo se relacionan Repository e inyección de dependencias? | ReservaFacade recibe el puerto ReservaRepository por constructor. Main elige la implementación. La prueba unitaria puede entregar un repositorio en memoria. |
| ¿Por qué hablamos de CQRS básico? | ReservaFacade cambia una reserva y ReporteConsultas lee los datos para calcular resultados. Comparten almacenamiento y tienen responsabilidades distintas. |
| ¿Qué aportan Facade y Observer al aprobar? | El menú invoca una operación. La fachada comprueba permisos y disponibilidad, guarda y publica el cambio. RegistroHistorial y NotificadorReserva reaccionan al mismo evento. |
| ¿Qué pasa si falla un observador? | La transacción JDBC se revierte. En PersistenciaPostgresIT se comprueba el estado de la reserva y de sus registros asociados tras el fallo. |
| ¿Qué impide guardar datos incoherentes? | Las claves foráneas vinculan usuarios, recursos y reservas. Una exclusión GiST impide intervalos aprobados superpuestos para un recurso. El extremo final abierto permite turnos consecutivos. |
| ¿Qué limitación importa al desplegar? | La consola simula identidad mediante un ID. La autenticación y el control general de transiciones concurrentes sobre una misma reserva requieren trabajo adicional. |

Para el recorrido extendido del PR #12, usen otra base de demostración vacía y [sus 122 entradas](entrada-extendida.txt). Mateo opera las solicitudes y Nicolain sigue la fachada. Intercambien roles para explicar los permisos, la cancelación y los reportes. El [recorrido histórico por las clases](https://github.com/popperbin/unireserva/pull/12/files) conserva la explicación de la versión en memoria.
