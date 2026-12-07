# UniReserva | Registro técnico histórico del ensayo

El [informe académico compartido](https://docs.google.com/document/d/1v1jjAtZVMeFgL8J0I3Xqz27Gxh6wwQcu5zQDGrinKbE/edit) contiene la revisión de entrega. Este registro conserva la ejecución anterior identificada debajo.

## 1. Portada

**Sistema empresarial de gestión de recursos y reservas universitarias**

Mateo Avellaneda y Nicolain de Castro

Arquitectura de Software Empresarial · Ingeniería en Informática · Universidad de Caldas

**Versión 1.1 · 6 de diciembre de 2026**

Referencia técnica: [PR #14, commit `5004ec8`](https://github.com/popperbin/unireserva/commit/5004ec8609b0338feaaced7eeec690d2e8f629af).

## 2. Introducción

UniReserva centraliza solicitudes, disponibilidad y decisiones sobre recursos compartidos de una universidad hipotética. El prototipo es una aplicación de consola en Java 21 con arquitectura hexagonal simplificada y persistencia relacional mediante JDBC. La versión 1.0 correspondía al prototipo en memoria (`8821e23`). Esta revisión documenta el esquema y los adaptadores introducidos en el PR #11 y la configuración de arranque del PR #14.

## 3. Contexto y descripción del problema

Las solicitudes dispersas entre llamadas, mensajes y hojas de cálculo dificultan saber qué recurso está disponible, quién tomó una decisión y cómo se utilizó un espacio. En el escenario académico, administración mantiene recursos y usuarios, los solicitantes registran necesidades y los responsables resuelven solicitudes. Una fuente común permite consultar estados y reconstruir las decisiones.

## 4. Objetivos

**General.** Implementar y documentar un prototipo que gestione reservas, aplique reglas verificables y conserve las decisiones para seguimiento.

**Específicos.** Asignar responsabilidades por rol, controlar disponibilidad y transiciones, registrar historial y avisos, generar cuatro reportes, justificar la arquitectura y comprobar el flujo mediante pruebas reproducibles.

## 5. Alcance funcional

| Rol | Operaciones principales |
|---|---|
| Administrador | Registrar y consultar usuarios, asignar roles y registrar, modificar y cambiar de estado los recursos. |
| Solicitante | Consultar recursos disponibles, crear reservas y consultar o cancelar las propias. Consultar sus avisos. |
| Responsable | Consultar solicitudes y aprobar, rechazar o finalizar reservas. |

El sistema permite consultar reservas por estado, usuario o recurso, aplicando las restricciones de acceso del actor. Los reportes de reservas por estado y por usuario, horas de reservas finalizadas y recursos más solicitados se ofrecen a administrador y responsable. La consola selecciona un actor por ID para simular el rol. Los avisos quedan almacenados y se consultan en la consola.

## 6. Reglas de negocio

1. La reserva referencia a un usuario y a un recurso existentes, exige motivo y termina después de su inicio.
2. Los comandos validan que el usuario esté activo y tenga el rol requerido. El solicitante solo consulta y cancela sus reservas.
3. Crear y aprobar requieren un recurso disponible. Las solicitudes pendientes pueden solaparse. La aprobación comprueba reservas aprobadas del mismo recurso usando el intervalo semiabierto `[inicio, fin)`, que admite turnos consecutivos.
4. Una reserva nace `PENDIENTE`. Puede pasar a `APROBADA`, `RECHAZADA` o `CANCELADA`. Una aprobada puede pasar a `CANCELADA` o `FINALIZADA`. Rechazada, cancelada y finalizada son terminales.
5. Cada transición registra actor, momento, estado anterior y nuevo. Aprobar, rechazar y cancelar generan avisos. Finalizar registra historial. La creación inicial se registra como solicitud pendiente.
6. Los reportes usan los datos registrados. La utilización suma horas de reservas finalizadas y la demanda cuenta solicitudes de cualquier estado.

## 7. Arquitectura seleccionada

La arquitectura hexagonal separa el dominio y la aplicación de sus adaptadores. `domain` contiene los cinco modelos, sus estados y reglas locales. `application` define los puertos, los comandos, las consultas y la coordinación de reservas. `consola` traduce entradas y muestra resultados. `infrastructure.postgresql` implementa el acceso JDBC y la unidad transaccional. `Main` inicializa el esquema y ensambla los servicios por constructor. Los adaptadores de `infrastructure.memoria` permiten ejecutar las pruebas unitarias.

## 8. Justificación arquitectónica

Separar los puertos del almacenamiento permitió pasar de memoria a PostgreSQL conservando los servicios, los menús y las reglas del dominio. La aplicación obtuvo un puerto `Transaccion` para coordinar escrituras que deben confirmarse juntas. El costo es mantener el esquema, la configuración local y las pruebas de integración. Un eventual paso a una interfaz web requeriría un adaptador de entrada, identidad de usuario autenticada y revisión de la concurrencia. Una integración asíncrona requeriría contratos de eventos y un mecanismo de publicación duradera después de confirmar la transacción.

## 9. Decisiones de diseño y arquitectura

| Tipo | Decisión | Motivo y efecto |
|---|---|---|
| Diseño 1 | Entidades como `record` inmutables | Un cambio de estado construye una nueva instancia y deja el estado anterior disponible para el historial. |
| Diseño 2 | Transiciones en `EstadoReserva` y `Reserva.cambiarA` | La regla de transición se aplica de forma consistente desde todos los comandos. |
| Diseño 3 | Intervalos `[inicio, fin)` | Las reservas consecutivas se permiten. El dominio y la restricción SQL comparten el criterio. |
| Arquitectura 1 | Hexagonal simplificada | La lógica se prueba independientemente de la consola y de JDBC. |
| Arquitectura 2 | Puertos Repository, inyección por constructor y PostgreSQL | Los datos sobreviven al reinicio. Una transacción cubre la actualización de reserva, historial y aviso. |
| Arquitectura 3 | CQRS básico con un almacenamiento compartido | Comandos y consultas tienen responsabilidades separadas y consultan el mismo estado persistente. |

## 10. Patrones aplicados

| Patrón | Problema y participantes | Ventaja y costo |
|---|---|---|
| Repository | Cuatro interfaces encapsulan usuarios, recursos, reservas con historial y avisos. Los adaptadores PostgreSQL implementan dichas interfaces. | Los servicios quedan aislados de SQL. Se mantienen mapeos y contratos. |
| Dependency Injection | `Main` instancia repositorios, acceso, validador y observadores, y los entrega a los servicios por constructor. | Permite usar dobles y repositorios en memoria. La composición explícita requiere mantener el ensamblaje. |
| CQRS básico | `UsuarioComandos`, `RecursoComandos` y `ReservaFacade` ejecutan acciones. `UsuarioConsultas`, `RecursoConsultas`, `ReservaConsultas` y `ReporteConsultas` leen. | Evita mezclar una consulta con cambios de estado. Aparecen clases separadas para operaciones afines. |
| Facade, estructural | `MenuReservas` delega en `ReservaFacade` la coordinación de permisos, recurso, disponibilidad, transición y guardado. | Un punto de entrada ordena el caso de uso. Las reglas individuales siguen en sus colaboradores. |
| Observer, comportamiento | `CambioEstado` se publica mediante `PublicadorReserva`. `RegistroHistorial` se ejecuta primero y `NotificadorReserva` aplica la política de avisos. | Los comandos comparten los efectos de cada transición. Un fallo que se propaga revierte la unidad de trabajo JDBC. |

## 11. Atributos de calidad

| Atributo | Riesgo | Decisión y escenario de evaluación |
|---|---|---|
| Autorización | Un solicitante decide sobre una reserva. | `ControlAcceso` aplica permisos en los servicios. P08 verifica el rechazo de una aprobación intentada por el solicitante. |
| Trazabilidad | Se pierde el actor o la transición. | Historial con clave foránea y escritura dentro de la transacción. P09 consulta el actor y el cambio. La integración comprueba el rollback cuando falla un observador. |
| Mantenibilidad | El cambio de almacenamiento obliga a modificar las reglas. | Los puertos separan el núcleo de JDBC. Se puede comprobar la dirección de dependencias con `jdeps` y comparar los adaptadores de memoria y JDBC. |
| Testeabilidad | La verificación requiere operar cada caso a mano. | Constructor e interfaces para las pruebas unitarias. Failsafe ejecuta la integración en una base separada. `verify` comprueba ambas suites. |

## 12. Diagramas C4

El [catálogo de diagramas](diagramas.md) contiene el contexto con los tres actores, los contenedores JAR y PostgreSQL, y los componentes del JAR agrupados por responsabilidad. La base está dentro de la frontera de la solución y se conecta por JDBC.

## 13. Modelo 4+1

| Vista | Aplicación a UniReserva |
|---|---|
| Lógica | Usuario, Recurso, Reserva, HistorialReserva y Notificación representan el caso de negocio y sus relaciones. |
| Desarrollo | Paquetes `domain`, `application`, `consola` e `infrastructure`. `Main` reúne adaptadores y servicios. |
| Procesos | La consola procesa un comando y espera su respuesta. Aprobar usa una conexión transaccional y observadores síncronos. |
| Física | Una máquina de demostración ejecuta el JAR en Java 21 y una instancia local de PostgreSQL por TCP. |
| Escenarios (+1) | Una solicitud se aprueba y una segunda solicitud solapada permanece pendiente. Tras reiniciar el JAR, el historial sigue disponible. |

## 14. Diagramas UML y entidad–relación

El [catálogo de diagramas](diagramas.md) contiene casos de uso, clases, secuencias de creación y aprobación, ER y despliegue. El diagrama de componentes reutiliza el nivel de componentes del C4. El ER toma las claves y cardinalidades del [esquema SQL](../src/main/resources/sql/schema.sql). La secuencia de aprobación incluye la frontera transaccional, el evento y el rollback cuando se propaga un fallo.

## 15. ADR

### ADR 001 · Arquitectura hexagonal simplificada

**Contexto.** Las reglas deben ser demostrables con consola y pruebas de servicio. **Decisión.** Organizar el código mediante puertos y adaptadores. **Alternativas.** Arquitectura en capas o Clean Architecture. **Consecuencias positivas.** Aísla dependencias y permite cambiar la persistencia. **Consecuencias negativas.** Requiere contratos y composición explícita. **Estado.** Aceptado y vigente.

### ADR 002 · Persistencia relacional y Repository

**Contexto.** La versión base validó el comportamiento con colecciones. La revisión busca conservar decisiones entre sesiones y guardar en conjunto la transición y sus efectos. **Decisión.** Usar PostgreSQL/JDBC para la ejecución y adaptadores en memoria para pruebas unitarias. La aplicación delimita transacciones mediante `Transaccion`. **Alternativas.** Conservar memoria, usar una base embebida o incorporar un ORM. **Consecuencias positivas.** Durabilidad, claves foráneas, restricción GiST sobre aprobaciones solapadas y rollback. **Consecuencias negativas.** PostgreSQL con `btree_gist`, configuración local y mantenimiento del esquema. La concurrencia de transiciones sobre una misma fila requiere una verificación específica. **Estado.** Aceptado e implementado en PR #11. PR #14 ajusta el arranque.

### ADR 003 · Facade y Observer

**Contexto.** La aprobación combina varios controles y cada transición tiene efectos comunes. **Decisión.** Encapsular los comandos en Facade y publicar cambios a observadores síncronos. **Alternativas.** Repetir las llamadas en cada menú o publicar de forma asíncrona. **Consecuencias positivas.** Coordinación central, historial y avisos reutilizables. **Consecuencias negativas.** Los observadores deben mantener el orden y su fallo afecta la transacción. **Estado.** Aceptado y vigente.

## 16. TOGAF ADM simplificado

**Alineación.** Administración, solicitantes y responsables comparten un registro para reducir conflictos y reconstruir decisiones. El escenario AS-IS combina mensajes y hojas de cálculo. El TO-BE registra solicitudes, valida disponibilidad, deja historial y permite generar reportes sobre datos persistentes.

| Brecha | Situación actual → objetivo | Acción |
|---|---|---|
| Registro disperso | Solicitudes aisladas → entrada con datos consistentes | Capturar usuario, recurso, motivo y horario en el mismo sistema. |
| Conflictos | Comprobación manual → aprobación controlada | Validar disponibilidad y solapamiento, con restricción relacional adicional. |
| Trazabilidad | Decisiones difíciles de recuperar → transiciones consultables | Guardar fecha, actor, estados y avisos. |
| Seguimiento | Conteos manuales → reportes repetibles | Calcular estados, usuarios, utilización y demanda desde los datos registrados. |

**Indicadores propuestos.** Tiempo promedio desde creación hasta primera aprobación (minutos por solicitud aprobada), solicitudes atendidas (reservas distintas aprobadas o rechazadas por periodo) y recursos disponibles (disponibles / registrados × 100). Los indicadores son fórmulas de seguimiento para la organización.

**Hoja de ruta.** 1. Prototipo en consola con memoria, completado en la base. 2. Persistencia relacional, integridad y arranque configurable, implementados en la versión de referencia. 3. Autenticación y permisos avanzados, propuestos. 4. Integración con correo y calendario e indicadores institucionales, propuesta.

## 17. Pruebas y evidencias

La verificación local del 6 de diciembre de 2026 usó Windows, JDK 21 y PostgreSQL 17.12. `mvnw.cmd clean verify` obtuvo **56 pruebas unitarias y 8 de integración aprobadas**, con cero fallos, errores u omisiones. Se usaron bases separadas para integración y demostración. Los diez casos se repitieron con el JAR. La matriz registra la ejecución de `5004ec8`.

| Caso | Operación y entrada | Resultado esperado | Resultado observado | Estado |
|---|---|---|---|---|
| P01 | Registrar a Elena Demo como solicitante con actor 1 | Usuario creado con ID | Usuario registrado, ID 5 | Aprobada |
| P02 | Registrar Laboratorio Demo como laboratorio con actor 1 | Recurso creado con ID | Recurso registrado, ID 6 | Aprobada |
| P03 | Actor 3 solicita Sala 101, 08:00–10:00 | Nueva reserva pendiente | Reserva 1 `PENDIENTE` | Aprobada |
| P04 | Sala 101, 10:00–09:00 | Error de fecha | Fin rechazado. La solicitud válida siguiente recibió ID 2. | Aprobada |
| P05 | Actor 2 aprueba la reserva 1 | Estado `APROBADA` | Aprobación visible en consulta | Aprobada |
| P06 | Actor 2 intenta aprobar reserva 2, 09:00–11:00, misma sala | Conflicto. Reserva 2 sigue pendiente. | Reserva 1 `APROBADA`, reserva 2 `PENDIENTE` | Aprobada |
| P07 | Actor 3 solicita el recurso 5 en mantenimiento | Recurso rechazado | Error de mantenimiento para Portatil 12 | Aprobada |
| P08 | Actor 3 intenta aprobar la reserva 1 | Operación denegada | El permiso fue denegado. Actor 2 pudo aprobar después. | Aprobada |
| P09 | Consultar historial de la reserva 1 y avisos de actor 3 | Actor, fecha y transición visibles | `PENDIENTE → APROBADA` por el usuario 2 y avisos de aprobación y rechazo | Aprobada |
| P10 | Finalizar reserva 1 y rechazar reserva 2, consultar cuatro reportes | 1 finalizada, 1 rechazada, 2 solicitudes y 2 h en Sala 101 | Coincidieron los cuatro reportes | Aprobada |

Al volver a ejecutar el JAR se recuperaron reservas, transiciones, avisos y los registros creados durante P01 y P02. Se verificó el arranque con `.env` válido y el código 1 con una conexión inválida. El [guion de demostración](demo/guion.md) reproduce el escenario central y el reinicio. El [registro de ambas sesiones](../evidencia/pr-14/demostracion.txt) permite contrastar los resultados. Las [capturas del PR #11](../evidencia/pr-11/) documentan la implementación JDBC anterior al ajuste de arranque.

## 18. Conclusiones

La migración conserva las reglas y el flujo de consola de la versión base. PostgreSQL añade durabilidad y una segunda barrera para los solapamientos. La demostración permite recorrer de extremo a extremo la solicitud, la decisión, el historial y la lectura después del reinicio. La evolución hacia despliegues multiusuario requiere autenticación real y comprobar las transiciones concurrentes sobre una misma reserva.

### Referencias

- Brown, S. Modelo C4 para visualizar arquitectura de software.
- Cockburn, A. (2005). Arquitectura hexagonal: Ports and Adapters.
- Fowler, M. (2004, 2011). Dependency Injection, Repository y CQRS.
- Gamma, E., Helm, R., Johnson, R. y Vlissides, J. (1995). *Design Patterns*. Addison-Wesley.
- The Open Group. (2022). *The TOGAF Standard*, 10.ª edición.
- Universidad de Caldas. *Proyecto final integrador de Arquitectura de Software Empresarial*.
