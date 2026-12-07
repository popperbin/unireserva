# UniReserva: Sistema empresarial de gestión de recursos y reservas

Mateo Avellaneda y Nicolain de Castro

Ingeniería en Informática, Universidad de Caldas

Arquitectura de Software Empresarial

Santiago Bocanegra Gómez

7 de diciembre de 2026

## Resumen e índice de contenidos

En una universidad ficticia, dos grupos pueden solicitar la misma sala sin conocer las decisiones que ya se tomaron sobre ella. UniReserva reúne las solicitudes, comprueba los horarios antes de aprobar y conserva quién decidió cada cambio. El prototipo separa las reglas de reserva de la consola y del almacenamiento. En el ensayo con Sala Taller, el responsable aprobó dos turnos consecutivos y el sistema bloqueó el que invadía el primero. Al abrir la aplicación de nuevo se recuperaron las tres solicitudes, cuatro cambios de estado y tres avisos. La evaluación incluyó 56 pruebas unitarias, ocho de integración y diez casos de aceptación. Los resultados corresponden al entorno de demostración.

Palabras clave: arquitectura de software, gestión de reservas, recursos universitarios, trazabilidad.

2. Introducción

3. Contexto y descripción del problema

4. Objetivos

5. Alcance funcional

6. Reglas de negocio

7. Arquitectura seleccionada

8. Justificación arquitectónica

9. Decisiones de diseño y arquitectura

10. Patrones aplicados

11. Atributos de calidad

12. Diagramas C4

13. Modelo 4+1

14. Diagramas UML y entidad–relación

15. Registros de decisión arquitectónica (ADR)

16. Arquitectura empresarial con TOGAF ADM simplificado

17. Pruebas y evidencias

18. Conclusiones

Referencias

Anexos A–H. Diccionario de datos, esquema SQL, código Java, manual, pruebas, demostración, trazabilidad y glosario

Índice de figuras

1–3A. Contexto, contenedores, componentes y código (§12).

4–10. Casos de uso, clases, secuencias, entidad–relación y despliegue (§14).

11a–15b. Registro, validaciones, decisiones, historial y reportes (§17.4).

16. Persistencia después de reiniciar el JAR (§17.5).

E1. Resultado de Maven y prueba de rollback (anexo E).

F1–F3. Esquema, restricciones y datos de PostgreSQL (anexo F).

## 2. Introducción

Cuando la administración de una universidad recibe solicitudes por canales distintos, dos responsables pueden asignar la misma sala durante una franja común. UniReserva aborda ese problema en un escenario ficticio. Un solicitante registra el recurso, el motivo y el intervalo. Un responsable decide con información sobre las aprobaciones existentes. La administración mantiene el catálogo y consulta la utilización registrada. Para que estas tareas compartan reglas, el equipo organizó el software alrededor de un núcleo de negocio independiente de la consola y del almacenamiento. El prototipo inicial conservaba los datos en memoria durante una sesión. La versión entregada los guarda en PostgreSQL y los recupera al reiniciar. Los apartados 3–6 explican el proceso y sus reglas, los apartados 7–15 justifican y representan el diseño, y los apartados 16–18 relacionan las necesidades de la organización con las pruebas y sus resultados.

### Ficha técnica y evolución

El programa se distribuye como archivo Java ejecutable (JAR). La máquina virtual de Java (JVM) ejecuta la consola y los servicios en un proceso. Para construirlo se necesita el kit de desarrollo de Java (JDK) 21. El controlador Java Database Connectivity (JDBC) traduce las llamadas desde Java a operaciones en PostgreSQL, un gestor relacional que conserva los datos en tablas. Los adaptadores envían instrucciones del lenguaje SQL con parámetros separados de los valores introducidos por los usuarios. Maven Wrapper descarga la herramienta de construcción fijada para el proyecto. Surefire ejecuta las pruebas unitarias, Failsafe realiza las de integración y Shade empaqueta el programa con sus dependencias. El anexo D describe cómo preparar la base y ejecutar el archivo.

El equipo implementó primero las entidades y las reglas de fechas y estados. Probó las operaciones con repositorios en memoria, componentes que recuperan y guardan objetos durante una sesión. A continuación incorporó cuatro adaptadores de almacenamiento relacional y agrupó las escrituras de una decisión en una transacción, una unidad cuyos cambios se confirman o revierten en conjunto. La aplicación obtiene los parámetros de conexión de la configuración local y comunica los errores de arranque. El ensayo de aceptación comprobó que una decisión confirmada seguía disponible en una segunda ejecución (§17.5).

## 3. Contexto y descripción del problema

En una universidad ficticia existen salas, laboratorios, auditorios, equipos tecnológicos y otros recursos compartidos. El escenario reproduce el problema descrito en el enunciado (Proyecto final integrador, s. f., sección 1): solicitudes dispersas por llamadas, mensajes y hojas de cálculo; duplicidad de reservas, poca claridad de disponibilidad y dificultades para identificar quién decidió cada solicitud. No se afirma haber diagnosticado una institución real.

UniReserva busca centralizar usuarios, recursos y reservas, comprobar reglas antes de aprobar, conocer estados y producir reportes. Los actores principales son el administrador, el solicitante y el responsable de aprobar o rechazar solicitudes.

### Proceso organizacional y necesidades

En el escenario ficticio, el solicitante comunica el recurso y el intervalo necesario, el responsable comprueba disponibilidad y decide, y administración mantiene el catálogo de usuarios y recursos. Si las solicitudes se conservan en canales separados, una decisión puede ignorar una aprobación previa, no quedar asociada a su actor o dificultar el cálculo del uso. UniReserva convierte ese flujo en un registro centralizado de solicitudes y decisiones. Su beneficio esperado es reducir conflictos y mejorar seguimiento; no existen mediciones institucionales de ahorro ni evidencia de adopción en una universidad real.

## 4. Objetivos

Objetivo general: diseñar, documentar e implementar un prototipo funcional de gestión de recursos y reservas aplicando principios de arquitectura, patrones de diseño, atributos de calidad, modelado, decisiones arquitectónicas y alineación con las necesidades del negocio.

Objetivos específicos

1. Identificar actores, permisos y reglas y traducirlos en operaciones de catálogo y reservas.

2. Separar el núcleo de las tecnologías externas y documentar cómo colaboran los componentes mediante modelos y decisiones justificadas.

3. Verificar el control de horarios y la conservación de las decisiones mediante pruebas unitarias, de integración y de aceptación.

4. Relacionar los reportes y los indicadores propuestos con las necesidades de la organización ficticia.

### Relación entre objetivos y resultados

La autorización contrasta el rol del actor con la operación solicitada. El seguimiento vincula cada transición con una fecha y un actor, y la consulta reúne esa información en cuatro reportes. Los apartados 5 y 6 permiten evaluar el objetivo funcional, los apartados 7–15 documentan el diseño y el apartado 17 presenta resultados observables. El apartado 16 identifica las mediciones que exigiría una evaluación institucional posterior.

## 5. Alcance funcional

Usuarios: el administrador registra, consulta y asigna roles. La consola permite seleccionar un identificador; los servicios validan que el usuario exista, esté activo y tenga permiso. Es simulación, no autenticación.

Recursos: registrar, consultar disponibles, modificar información, cambiar estado y clasificar por tipo.

Estados: DISPONIBLE, INACTIVO y MANTENIMIENTO. El administrador gestiona los recursos; los tres roles consultan disponibilidad.

Reservas: el solicitante crea solicitudes con recurso, inicio, fin y motivo; consulta y cancela las propias. Administrador y responsable consultan según permisos; el responsable aprueba, rechaza y finaliza. Filtros por estado, usuario y recurso. Antes de aprobar, comprobar disponibilidad y evitar superposiciones con aprobadas del mismo recurso; permitir consecutivas.

Notificaciones: avisos internos al aprobar, rechazar y cancelar.

Historial: registrar cada transición con estado anterior/nuevo, fecha y actor. La creación no es una transición.

Reportes: conteos por estado y usuario, horas de reservas FINALIZADAS por recurso y recursos ordenados por número de solicitudes de cualquier estado.

Exclusiones: frontend, API, autenticación real, correo externo, exportaciones, horarios institucionales, reglas adicionales de cancelación/finalización, concurrencia multiusuario garantizada y microservicios. La ejecución de consola es secuencial. PostgreSQL conserva los datos al cerrar y reiniciar el JAR.

### 5.1 Matriz de permisos efectivos

Tabla 1

Permisos por operación y rol

| Operación | Administrador | Solicitante | Responsable |
|---|---|---|---|
| Registrar usuarios, asignar roles y consultar usuarios | Sí | No | No |
| Registrar, modificar y cambiar el estado de recursos | Sí | No | No |
| Consultar recursos y recursos disponibles | Sí | Sí | Sí |
| Crear una solicitud | No | Sí | No |
| Consultar y filtrar reservas e historiales | Todas | Solo propias | Todas |
| Aprobar, rechazar o finalizar | No | No | Sí |
| Cancelar una reserva | No | Solo propias¹ | No |
| Consultar avisos | Solo propios | Solo propios | Solo propios |
| Generar los cuatro reportes | Sí | No | Sí |

¹ El propietario puede cancelar una reserva pendiente o aprobada.

Todos los servicios verifican existencia y actividad del actor. El menú permite seleccionar un ID y mostrar opciones; la autorización se exige en la aplicación. La consulta de recursos disponibles filtra por estado DISPONIBLE, no representa un calendario de disponibilidad por intervalo.

### 5.2 Casos de uso principales

Las tablas 2 a 11 especifican los casos de uso principales del prototipo. Cada ficha distingue las condiciones de entrada, el flujo normal, las alternativas, el resultado y su trazabilidad. Los identificadores CU se conservan para relacionarlos con las reglas de negocio y las pruebas.

Tabla 2

CU-01. Gestionar usuarios

| Campo | Especificación |
|---|---|
| Objetivo | Mantener el catálogo de usuarios y sus roles. |
| Actor principal | Administrador activo. |
| Precondiciones | Actor existente y autorizado como administrador. |
| Disparador | El administrador selecciona registrar usuario. |
| Flujo principal | 1. Introduce nombre, correo y rol.<br>2. El servicio valida los datos y el permiso.<br>3. Registra al usuario activo y devuelve su identificador. |
| Flujos alternativos y excepciones | A1. Asignar rol: seleccionar un usuario existente y modificar su rol.<br>A2. Consultar: listar los usuarios registrados.<br>E1. Datos inválidos, correo duplicado, usuario inexistente o falta de permiso: se deniega la operación. |
| Postcondiciones | El usuario queda registrado o su rol se actualiza; en consulta no se modifican datos. |
| Trazabilidad | §5.1; P01; UsuarioComandos, UsuarioConsultas; UsuarioServiciosTests. |

Tabla 3

CU-02. Gestionar recursos

| Campo | Especificación |
|---|---|
| Objetivo | Mantener el catálogo de recursos y su disponibilidad. |
| Actor principal | Administrador activo; cualquier actor activo para consultar. |
| Precondiciones | Actor autorizado; para modificar, el recurso debe existir. |
| Disparador | El administrador selecciona registrar recurso. |
| Flujo principal | 1. Introduce nombre, tipo, descripción y ubicación.<br>2. El servicio valida los datos y el permiso.<br>3. Registra el recurso en estado DISPONIBLE. |
| Flujos alternativos y excepciones | A1. Modificar nombre, tipo, descripción o ubicación sin cambiar estado.<br>A2. Cambiar estado por separado.<br>A3. Consultar recursos o filtrar los DISPONIBLES.<br>E1. Datos inválidos, recurso inexistente o permiso insuficiente: se impide la escritura. |
| Postcondiciones | Recurso registrado o actualizado; las consultas no modifican datos. |
| Trazabilidad | §5.1; RN-03; P02 y P07; RecursoComandos, RecursoConsultas; RecursoServiciosTests. |

Tabla 4

CU-03. Crear reserva

| Campo | Especificación |
|---|---|
| Objetivo | Registrar una solicitud de uso de un recurso. |
| Actor principal | Solicitante activo. |
| Precondiciones | Actor autorizado; recurso existente y DISPONIBLE; inicio anterior al fin y motivo válido. |
| Disparador | El solicitante selecciona crear reserva. |
| Flujo principal | 1. Indica recurso, inicio, fin y motivo.<br>2. El servicio verifica permiso, disponibilidad y validez de los datos.<br>3. Guarda la solicitud PENDIENTE y devuelve el identificador. |
| Flujos alternativos y excepciones | A1. Una solicitud pendiente puede coincidir con otro intervalo; el conflicto se comprueba al aprobar.<br>E1. Intervalo inválido, recurso inexistente o no disponible, datos inválidos o falta de permiso: no se crea la reserva. |
| Postcondiciones | Reserva PENDIENTE persistida; sin historial inicial de transición ni aviso. |
| Trazabilidad | RN-01–04; P03, P04 y P07; ReservaFacade, ValidadorDisponibilidad. |

Tabla 5

CU-04. Consultar reservas

| Campo | Especificación |
|---|---|
| Objetivo | Consultar las solicitudes visibles para el actor. |
| Actor principal | Administrador, responsable o solicitante activo. |
| Precondiciones | Actor existente y activo. |
| Disparador | El actor selecciona consultar reservas o aplicar un filtro. |
| Flujo principal | 1. Selecciona listado general o filtro por estado, usuario o recurso.<br>2. El servicio verifica el actor y aplica las restricciones de visibilidad.<br>3. Presenta las reservas autorizadas. |
| Flujos alternativos y excepciones | A1. El solicitante solo visualiza las propias; administrador y responsable pueden consultar todas.<br>E1. Consulta explícita por otro usuario desde el rol solicitante: acceso denegado. |
| Postcondiciones | Se muestran los datos autorizados; no se modifican reservas. |
| Trazabilidad | RN-06; ReservaConsultas; ConsultasReportesTests. |

Tabla 6

CU-05. Aprobar reserva

| Campo | Especificación |
|---|---|
| Objetivo | Autorizar una solicitud sin vulnerar la disponibilidad. |
| Actor principal | Responsable activo. |
| Precondiciones | Reserva existente PENDIENTE; recurso DISPONIBLE; no hay otra aprobada del mismo recurso que se solape. |
| Disparador | El responsable selecciona aprobar e indica el ID de reserva. |
| Flujo principal | 1. Verifica permiso y recupera reserva y recurso.<br>2. Comprueba disponibilidad y ausencia de conflicto.<br>3. Valida la transición y guarda APROBADA.<br>4. Registra historial y aviso; confirma la transacción. |
| Flujos alternativos y excepciones | A1. Un intervalo consecutivo es admisible.<br>E1. Solapamiento, mantenimiento, estado incompatible o permiso insuficiente: se bloquea la aprobación.<br>E2. Un fallo propagado durante la escritura provoca rollback. |
| Postcondiciones | Reserva APROBADA, historial y aviso persistidos conjuntamente; si falla, se conserva el estado previo. |
| Trazabilidad | RN-03–05, RN-08–09; P05, P06, P08, P09; ReservaFacade; IT-01, IT-04, IT-05. |

Tabla 7

CU-06. Rechazar reserva

| Campo | Especificación |
|---|---|
| Objetivo | Denegar explícitamente una solicitud pendiente. |
| Actor principal | Responsable activo. |
| Precondiciones | Actor autorizado y reserva existente en estado PENDIENTE. |
| Disparador | El responsable selecciona rechazar e indica el ID. |
| Flujo principal | 1. Verifica permiso y recupera la reserva.<br>2. Valida y guarda la transición a RECHAZADA.<br>3. Registra historial y aviso y confirma la transacción. |
| Flujos alternativos y excepciones | E1. Reserva inexistente, estado incompatible o falta de permiso: no se cambia el estado.<br>E2. Un fallo propagado revierte las escrituras de la operación. |
| Postcondiciones | Reserva RECHAZADA, estado terminal; historial y aviso persistidos. |
| Trazabilidad | RN-05, RN-08–09; P09 (ensayo final: rechazo de reserva 2); ReservaFacade. |

Tabla 8

CU-07. Cancelar reserva

| Campo | Especificación |
|---|---|
| Objetivo | Retirar una solicitud o reserva propia. |
| Actor principal | Solicitante activo y propietario. |
| Precondiciones | Reserva existente, propia y PENDIENTE o APROBADA. |
| Disparador | El solicitante selecciona cancelar e indica el ID. |
| Flujo principal | 1. Comprueba permiso y propiedad de la reserva.<br>2. Valida y guarda la transición a CANCELADA.<br>3. Registra historial y aviso y confirma la transacción. |
| Flujos alternativos y excepciones | E1. Reserva ajena, inexistente o en estado terminal: no se cancela.<br>E2. Un fallo propagado revierte las escrituras. |
| Postcondiciones | Reserva CANCELADA, estado terminal; historial y aviso persistidos. Para volver a solicitar se crea otra reserva. |
| Trazabilidad | RN-06–09; pruebas de dominio y ReservaFacadeTests. No equivale a un P independiente del ensayo final. |

Tabla 9

CU-08. Finalizar reserva

| Campo | Especificación |
|---|---|
| Objetivo | Cerrar el ciclo de una reserva aprobada. |
| Actor principal | Responsable activo. |
| Precondiciones | Actor autorizado y reserva existente APROBADA. |
| Disparador | El responsable selecciona finalizar e indica el ID. |
| Flujo principal | 1. Verifica permiso y recupera la reserva.<br>2. Valida y guarda la transición a FINALIZADA.<br>3. Registra el historial y confirma la transacción. |
| Flujos alternativos y excepciones | E1. Reserva inexistente, estado incompatible o falta de permiso: no se finaliza.<br>E2. Un fallo propagado revierte las escrituras.<br>El prototipo no exige que la hora actual supere el fin reservado. |
| Postcondiciones | Reserva FINALIZADA, estado terminal; historial persistido, sin nuevo aviso. |
| Trazabilidad | RN-08–10; P09 y P10 (ensayo final: reserva 1); ReservaFacadeTests. |

Tabla 10

CU-09. Consultar historial y avisos

| Campo | Especificación |
|---|---|
| Objetivo | Consultar decisiones registradas y avisos internos. |
| Actor principal | Administrador, responsable o solicitante activo. |
| Precondiciones | Actor existente y activo; para historial, reserva existente y visible. |
| Disparador | El actor selecciona historial de una reserva o sus avisos. |
| Flujo principal | 1. Para historial, indica el identificador de reserva.<br>2. El servicio comprueba la visibilidad y recupera las transiciones con fecha y actor.<br>3. Para avisos, recupera únicamente los dirigidos al actor seleccionado. |
| Flujos alternativos y excepciones | A1. Una reserva sin transiciones no tiene historial inicial; pueden no existir avisos.<br>E1. El solicitante no puede consultar historial de reservas ajenas. |
| Postcondiciones | Información autorizada presentada sin escrituras; los avisos son internos, no correos. |
| Trazabilidad | RN-06, RN-08–09; P09; ReservaConsultas, RegistroHistorial, NotificadorReserva. |

Tabla 11

CU-10. Generar reportes

| Campo | Especificación |
|---|---|
| Objetivo | Obtener información agregada para la gestión de recursos. |
| Actor principal | Administrador o responsable activo. |
| Precondiciones | Actor existente, activo y con rol autorizado. |
| Disparador | El actor selecciona la opción de reportes. |
| Flujo principal | 1. El servicio valida el permiso y consulta los datos persistidos.<br>2. Calcula reservas por estado y por usuario.<br>3. Suma horas de reservas FINALIZADAS por recurso.<br>4. Ordena recursos por número de solicitudes y presenta los cuatro resultados. |
| Flujos alternativos y excepciones | A1. Incluye categorías, usuarios y recursos con cero actividad.<br>E1. Rol no autorizado: se deniega el acceso. |
| Postcondiciones | Cuatro reportes calculados sin modificar datos; las horas finalizadas no miden ocupación física. |
| Trazabilidad | RN-10; P10; ReporteConsultas; ConsultasReportesTests; §16 y Anexo D. |

## 6. Reglas de negocio

RN-01. Una reserva requiere un solicitante y un recurso existentes. Al crearla, la aplicación recupera al actor y al recurso antes de guardar. Así se puede determinar quién solicitó qué. PostgreSQL también comprueba ambas referencias. La prueba de integridad IT-05 intenta escribir una referencia inexistente y verifica que el motor la rechaza.

RN-02. El fin debe ser posterior al inicio. Esta regla impide que una solicitud represente una duración negativa o nula. El constructor de la reserva valida el intervalo y la tabla lo comprueba al escribir. En P04 se invirtieron las horas de Taller A: el intento dejó cero filas con ese motivo.

RN-03. El recurso debe estar disponible al aprobar. El equipo extendió la comprobación a la creación para que el solicitante reciba una respuesta temprana. Se vuelve a consultar el recurso al decidir porque su estado podría haber cambiado. En P07 el portátil en mantenimiento no admitió la solicitud.

RN-04. Una solicitud pendiente expresa una intención y todavía no ocupa tiempo del recurso. Al aprobar se comparan sus fechas con las de otras reservas aprobadas del mismo recurso. Hay solapamiento si el inicio de una es anterior al fin de la otra y su fin es posterior al inicio de la otra. En P06, A ocupa [08:00, 10:00), B invade la franja desde las 09:00 y C puede comenzar a las 10:00. El corchete incluye el inicio y el paréntesis excluye el fin. Una restricción en la base aplica la misma regla (§14.8).

RN-05. Solo un responsable activo puede aprobar o rechazar. Antes de modificar la reserva, la aplicación recupera al actor y exige ese rol. Así se separa la solicitud de la decisión. En P08 el intento de la solicitante produjo una denegación y la reserva 1 siguió pendiente.

RN-06. El solicitante puede consultar sus propias reservas y su historial. Una consulta general filtra las filas por propietario. Una consulta explícita de otro usuario deniega el acceso. La cancelación también comprueba que el actor sea propietario. Las pruebas de consultas y de la fachada ejercitan los límites de visibilidad y escritura.

RN-07. Cancelar conserva la solicitud como antecedente y cierra su ciclo. La regla de transición del dominio impide volver a aprobarla. Para pedir de nuevo el mismo horario, el solicitante debe registrar una nueva solicitud con su propio identificador. Las pruebas de dominio cubren los estados terminales.

RN-08. Cada transición exitosa registra el estado anterior, el nuevo, el actor y la fecha. Este registro permite reconstruir la decisión. Un intento bloqueado conserva el estado. La creación inicial carece de estado anterior. En P09 se recuperaron las dos transiciones de A: aprobación y finalización.

RN-09. El solicitante recibe un aviso interno cuando su reserva se aprueba, rechaza o cancela. El notificador selecciona esos tres destinos al recibir el cambio. La finalización solo registra historial. En el ensayo hubo cuatro transiciones y tres avisos: dos aprobaciones y un rechazo.

RN-10. Los cuatro reportes se calculan sobre los datos registrados al consultarlos. El servicio cuenta estados, solicitudes por usuario y solicitudes por recurso, y suma la duración de las reservas finalizadas. En P10, tres solicitudes sobre Sala Taller produjeron dos horas finalizadas, correspondientes a A. El reporte conserva los ceros para hacer visible la ausencia de actividad.

Tabla 12

Transiciones admitidas de una reserva

| Origen | Destino | Actor | Aviso interno |
|---|---|---|---|
| Creación | PENDIENTE | Solicitante | Sin aviso ni historial inicial |
| PENDIENTE | APROBADA | Responsable | Sí |
| PENDIENTE | RECHAZADA | Responsable | Sí |
| PENDIENTE o APROBADA | CANCELADA | Solicitante propietario | Sí |
| APROBADA | FINALIZADA | Responsable | No |

Cada transición posterior a la creación genera historial. RECHAZADA, CANCELADA y FINALIZADA son estados terminales. La cancelación y la finalización carecen de requisitos de hora adicionales. La figura RN1 muestra los caminos que puede seguir una solicitud.

Figura RN1

Ciclo de vida de una reserva

![Ciclo de vida de una reserva](figuras/estados-reserva.png)
Nota. Un intento de aprobación bloqueado por solapamiento conserva el estado PENDIENTE. El rechazo exige una decisión posterior del responsable. Solo el solicitante propietario puede cancelar.

### 6.1 Reglas complementarias y casos límite

Un nombre de usuario o recurso no puede estar vacío; el correo debe ser único y no vacío. El motivo de reserva es obligatorio. Los usuarios nuevos nacen activos y los recursos nuevos disponibles. Se distinguen las reglas que aplica el dominio, las que necesitan información de otros registros y las restricciones SQL. Una reserva en mantenimiento no se crea ni aprueba; el cambio de estado de un recurso no cancela automáticamente las reservas existentes. No existe borrado de entidades desde la consola ni política especial para fechas pasadas, zonas horarias o duración máxima. La hora de inicio debe ser anterior a la de fin. Los intervalos 08:00–10:00 y 10:00–11:00 son consecutivos; 08:00–10:00 y 09:00–11:00 se solapan. Si la segunda aprobación se bloquea, permanece PENDIENTE; el rechazo es una decisión explícita. Se comprueba solo contra reservas APROBADAS del mismo recurso.

RN-01 se verifica mediante búsqueda de actor y recurso y claves foráneas; RN-02 mediante Reserva y CHECK de fechas; RN-03 y RN-04 mediante ValidadorDisponibilidad y, para solapamiento, exclusión SQL; RN-05 y RN-06 mediante ControlAcceso, comprobación de propietario y filtros de ReservaConsultas; RN-07 mediante EstadoReserva y Reserva.cambiarA; RN-08 y RN-09 mediante PublicadorReserva, RegistroHistorial, NotificadorReserva y la unidad transaccional; RN-10 mediante ReporteConsultas. Las pruebas y correspondencias se detallan en §17 y Anexo G.

## 7. Arquitectura seleccionada

La arquitectura de software establece qué partes componen el sistema, de qué es responsable cada una y qué relaciones se permiten entre ellas. UniReserva adopta el estilo hexagonal o de puertos y adaptadores (Cockburn, 2005). Un puerto es un contrato que expresa una interacción que necesita el núcleo, por ejemplo guardar una reserva. Un adaptador resuelve esa interacción en un medio concreto, como una tabla PostgreSQL. La consola también actúa como adaptador al traducir las opciones del usuario en llamadas a los servicios. El dominio conserva las reglas propias de una reserva y la capa de aplicación coordina operaciones que requieren consultar otros registros.

Domain contiene las entidades y reglas. Application define servicios, cuatro puertos Repository, control de acceso, disponibilidad, consultas, Observer y el puerto Transaccion. Consola es adaptador de entrada; JDBC es el adaptador de salida operativo. Los adaptadores dependen de los puertos, no al revés. Main compone dependencias por constructor; el núcleo no importa JDBC ni adaptadores concretos.

La distribución es monolítica porque los menús, servicios y adaptadores Java se empaquetan y ejecutan juntos. PostgreSQL corre en su propio proceso. La arquitectura organiza dependencias, un patrón resuelve un problema recurrente dentro de esa organización, una tecnología aporta un mecanismo concreto y el despliegue sitúa las piezas en procesos o equipos. Así, la fachada de aprobación es un patrón, JDBC es la tecnología de acceso a datos y ejecutar el programa junto a un servidor PostgreSQL local es una decisión de despliegue.

### 7.1 Organización del código y responsabilidades

El monolito es una unidad de ejecución de software; la arquitectura hexagonal organiza sus dependencias internas. PostgreSQL es un contenedor de datos independiente, no un microservicio. CQRS básico separa responsabilidades de lectura y escritura dentro de esa aplicación.

Tabla 13

Organización del código Java

| Paquete | Componentes y responsabilidad |
|---|---|
| domain | Usuario, Recurso, Reserva, HistorialReserva, Notificacion, enumeraciones y excepciones de negocio. Define reglas locales sin JDBC, consola ni servicios externos. |
| application | interfaces UsuarioRepository, RecursoRepository, ReservaRepository, NotificacionRepository y Transaccion; servicios de comandos y consultas; ReservaFacade, ControlAcceso, ValidadorDisponibilidad y observadores. Depende del dominio y de sus propios contratos. |
| consola | Entrada, MenuConsola, MenuAdministracion, MenuReservas y DatosDemo; traduce entradas, invoca servicios y presenta resultados, sin acceso directo a SQL. DatosDemo utiliza puertos para sembrar registros. |
| infrastructure.postgresql | cuatro repositorios JDBC, ConfiguracionPostgres, ConexionPostgres, InicializadorEsquemaPostgres y TransaccionPostgres. Implementa los contratos y convierte filas en modelos de dominio. |
| infrastructure.memoria | cuatro implementaciones alternativas utilizadas en las pruebas unitarias. |

Main es la raíz de composición: elige adaptadores, construye servicios y conecta menús. El archivo pom.xml configura la construcción; .env.example ofrece la plantilla de conexión; src/main/resources/sql/schema.sql define el esquema; src/test/java contiene las pruebas y .github/workflows/ci.yml, la automatización.

### 7.2 Flujo de ejecución, dependencias y arranque

Al iniciar, Main.armar lee la configuración, crea ConexionPostgres, aplica el esquema y construye los repositorios y la transacción. Main.armarCon carga los datos de demostración en una transacción y conecta servicios y menús. Una solicitud entra por la consola y termina en el adaptador JDBC, pero el código de la fachada depende de interfaces: el flujo de ejecución hacia el almacenamiento no equivale a una dependencia de compilación hacia la infraestructura. Main.armarEnMemoria compone el mismo núcleo con adaptadores alternativos. Los cuatro repositorios comparten ConexionPostgres en ejecución. Esta conserva la conexión activa en ThreadLocal durante la transacción; el adaptador TransaccionPostgres delega la unidad de trabajo en ella.

El programa lee primero las propiedades de Java, después las variables de entorno, luego el archivo local .env y, por último, los valores predeterminados. Ese orden permite cambiar el servidor sin editar el código. La conexión fallida detiene el arranque con un mensaje y código de salida 1. Durante una sesión válida, los menús comunican los errores de negocio, permisos o persistencia y permiten continuar. El anexo D muestra la configuración y el diagnóstico.

## 8. Justificación arquitectónica

La hexagonal es adecuada porque las reglas de fechas, permisos, estados y disponibilidad pueden probarse sin consola ni base externa. Ventajas: aislamiento de la lógica, sustitución de adaptadores, pruebas y separación de responsabilidades. Desventaja: contratos y ensamblaje explícitos; se limita con un proyecto y solo las interfaces necesarias.

Alternativas: arquitectura en capas, viable si respeta la inversión de dependencias, y Clean Architecture, que comparte el aislamiento del núcleo (Martin, 2012). Se elige el diseño hexagonal simplificado porque los puertos y adaptadores expresan directamente la separación entre consola, negocio y almacenamiento, sin añadir capas o modelos que el alcance no justifica. Clean Architecture también podría aplicarse de manera sencilla. La elección favorece mantenibilidad, testeabilidad, autorización y trazabilidad.

La sustitución de adaptadores de memoria por JDBC demuestra la modificabilidad del diseño. El puerto Transaccion delimita la operación que guarda la reserva, registra el historial y genera el aviso; un fallo propagado revierte las escrituras. PostgreSQL refuerza la regla de solapamiento mediante EXCLUDE USING gist, con intervalos semiabiertos. Una evolución web requeriría autenticación y revisar concurrencia; eventos distribuidos exigirían publicación duradera y contratos de integración.

### 8.1 Alternativas y criterios de elección

Tabla 14

Alternativas de organización arquitectónica

| Alternativa | Criterio de separación | Adecuación y coste en UniReserva |
|---|---|---|
| Capas | Responsabilidades por nivel. | Viable para el prototipo. Sustituir la persistencia resulta más difícil si el negocio depende del acceso concreto a datos. |
| Clean Architecture | Políticas de negocio, casos de uso y adaptadores. | Permite aislar las reglas. La aplicación requiere decidir qué fronteras aportan valor para su tamaño. |
| Hexagonal simplificada | Puertos del núcleo y adaptadores de entrada y salida. | La consola y los dos adaptadores de persistencia justifican los contratos. El equipo asume su mantenimiento y el ensamblaje explícito. |

### 8.2 Evolución arquitectónica posible

Para evolucionar a una aplicación web, se incorporaría un adaptador HTTP que invoca los mismos servicios; se añadiría autenticación real, gestión de sesiones, validación de concurrencia y presentación web. Para una arquitectura orientada a eventos distribuida, el cambio síncrono actual se complementaría con publicación duradera (por ejemplo, outbox transaccional), transporte de mensajes, consumidores idempotentes y tratamiento de fallos. Para microservicios o SOA, primero se identificarían fronteras entre identidad, catálogo y reservas; se definirían contratos remotos, propiedad de datos, consistencia entre servicios y observabilidad. No se justifica esa complejidad para el prototipo académico actual. Ninguna de estas evoluciones se presenta como implementada.

## 9. Decisiones de diseño y arquitectura

DD-01. Entidades como record inmutables: cada actualización genera una copia. Alternativa: objetos mutables; ventaja: evita cambios accidentales fuera del repositorio; costo: reconstruir objetos al actualizar.

DD-02. Transiciones en EstadoReserva y Reserva.cambiarA, en vez de condicionales dispersos. Centraliza reglas; la autorización corresponde a aplicación.

DD-03. Intervalos semiabiertos [inicio, fin), en vez de extremos inclusivos. Permite reservas consecutivas y comprobación sencilla de intersecciones.

DA-01. Arquitectura hexagonal simplificada: núcleo independiente de consola y almacenamiento.

DA-02. Repository, DI manual y PostgreSQL: cuatro repositorios JDBC, puertos compartidos con memoria para pruebas y Transaccion para escrituras atómicas.

DA-03. CQRS básico: comandos y consultas separados en clases, con los mismos repositorios; sin bus ni almacenes separados.

Las tres decisiones de diseño y las tres de arquitectura agrupan elecciones a distinta escala. Los cinco registros de decisión arquitectónica (ADR, por sus siglas en inglés) del apartado 15 explican las alternativas y consecuencias del estilo, la persistencia, la coordinación de comandos y reacciones, la separación de lecturas y la prevención de conflictos.

### 9.1 Diferencia y consecuencias

Una decisión de diseño organiza una regla o representación local. Por ejemplo, representar una reserva como valor inmutable determina cómo se expresa un cambio de estado. Una decisión arquitectónica condiciona la colaboración entre partes del sistema: introducir un límite transaccional exige que varios adaptadores compartan la misma conexión. Un registro de decisión conserva el contexto, las opciones y las consecuencias para poder revisar el razonamiento posteriormente (Nygard, 2011).

## 10. Patrones aplicados

El patrón de acceso a datos Repository ofrece al negocio operaciones sobre objetos, como recuperar una reserva por su identificador. El adaptador decide cómo obtenerla del almacenamiento (Fowler, s. f.). En UniReserva esta separación permitió ensayar las mismas reglas con memoria y con tablas relacionales. El anexo C reproduce el contrato del repositorio de reservas.

La inyección de dependencias (DI) entrega a un servicio sus colaboradores desde fuera (Fowler, 2004). El constructor de la fachada del anexo C recibe los repositorios y la transacción. Al iniciar la consola, el ensamblaje elige adaptadores PostgreSQL. Para probar las reglas se construye el mismo servicio con repositorios en memoria.

La segregación de responsabilidades de comandos y consultas (CQRS) distingue operaciones que cambian el estado de aquellas que solamente lo leen (Fowler, 2011). Aprobar modifica una reserva; contar las aprobadas lee sus estados. Son dos responsabilidades de aplicación que comparten los mismos datos. El último fragmento del anexo C muestra cómo se cuenta cada estado sin escribir.

La separación en clases cumple el CQRS básico de la sección 9.3 del enunciado (Proyecto final integrador, s. f.); ni la base de datos relacional ni dos almacenes separados son obligatorios.

Observer es un patrón de comportamiento del catálogo de Gamma y colaboradores (1995), conocido como Gang of Four (GoF). PublicadorReserva ejecuta primero RegistroHistorial y luego los observadores suscritos; Main suscribe NotificadorReserva. CambioEstado transporta reserva, estado anterior, actor y fecha. Las reacciones son síncronas; con JDBC, un fallo propagado revierte reserva, historial y aviso en la misma transacción. La evidencia de integración incluye rollback.

Facade es el patrón estructural del mismo catálogo que ofrece una entrada única a una operación compleja (Gamma et al., 1995). ReservaFacade coordina autorización, búsqueda, disponibilidad, transición, persistencia y publicación mediante ControlAcceso, ValidadorDisponibilidad, ReservaRepository, RecursoRepository, PublicadorReserva y Transaccion. MenuReservas invoca operaciones simples. Encapsula el flujo sin delegar reglas al menú; se mantiene limitada a los comandos de reservas.

### 10.1 Repository: problema, estructura y evidencia

El negocio necesita recuperar y guardar entidades sin conocer SQL. Las cuatro interfaces reciben modelos del dominio; los adaptadores PostgreSQL ejecutan consultas parametrizadas y devuelven esos modelos. Por ejemplo, ReservaRepository.guardar(Reserva) devuelve una Reserva, y buscarPorId(long) devuelve Optional<Reserva>. ReservaFacade utiliza el contrato y no una Connection JDBC. Los adaptadores en memoria ofrecen los mismos contratos a las pruebas. Sin esta abstracción habría acceso a datos disperso en servicios y mayor costo de migración. El precio es mantener contratos y mapeo entre filas y objetos. Código real seleccionado en Anexo C.

### 10.2 Dependency Injection: composición explícita

Los servicios reciben dependencias por constructor, no crean sus propios repositorios. Main.armarPostgres construye adaptadores con una conexión compartida y Main.armarCon los entrega a los servicios; Main.armarEnMemoria sustituye la persistencia y transacción. Esto implementa inversión de dependencias y mejora testabilidad sin un contenedor de inyección. Sin DI, las pruebas dependerían de una base y los servicios serían más rígidos. La raíz de composición debe mantenerse coherente.

### 10.3 CQRS básico: lectura y escritura

UsuarioComandos registra y asigna roles; RecursoComandos registra, modifica y cambia estados; ReservaFacade crea y cambia estados. UsuarioConsultas, RecursoConsultas, ReservaConsultas y ReporteConsultas leen y calculan resultados. Ambas ramas reciben repositorios comunes. No existe bus, modelo materializado separado ni almacén independiente de lectura. Sin separación, sería más fácil mezclar validaciones de escritura con consultas; su costo es más clases y una delimitación explícita de métodos. Las consultas actuales filtran y agregan parte de los datos en Java.

### 10.4 Facade (GoF estructural)

Problema: el menú tendría que conocer permisos, búsqueda, disponibilidad, transiciones, persistencia y publicación. ReservaFacade ofrece operaciones de alto nivel (crearReserva, aprobarReserva, rechazarReserva, cancelarReserva, finalizarReserva). Recibe ControlAcceso, RecursoRepository, ReservaRepository, ValidadorDisponibilidad, PublicadorReserva y Transaccion. Por ejemplo, aprobarReserva verifica el rol, recupera reserva y recurso, comprueba estado del recurso y conflicto, y llama a cambiar; este valida la transición, guarda y publica CambioEstado. El menú no ejecuta estas reglas directamente. Ventaja: interfaz simple, coordinación consistente y reutilización desde otro adaptador. Sin Facade, la coordinación podría duplicarse. Riesgo: crecer hasta concentrar responsabilidades ajenas; se limita a comandos de reserva y delega validaciones.

### 10.5 Observer (GoF de comportamiento)

Problema: cada cambio de estado requiere historial y, para determinados estados, notificación, sin duplicar estas reacciones en cada comando. PublicadorReserva recibe RegistroHistorial obligatoriamente por constructor y admite observadores mediante suscribir(ObservadorReserva). Main registra NotificadorReserva. El evento CambioEstado contiene reserva modificada, estado anterior, actor y fecha. publicar ejecuta primero historial y después los observadores suscritos. NotificadorReserva guarda avisos solo para APROBADA, RECHAZADA y CANCELADA.

Es síncrono; las escrituras forman parte de la transacción JDBC y una excepción propagada revierte la operación. Sin Observer, cada transición tendría que invocar directamente las reacciones; añadir una reacción exigiría modificar coordinación. Riesgos: una publicación omitida o un observador lento/fallido afecta el flujo. No equivale a mensajería distribuida. Las figuras 3A, 6 y 8 y los fragmentos del Anexo C muestran los participantes reales.

## 11. Atributos de calidad

Autorizar significa decidir si el actor identificado tiene permiso para una operación. Autenticar significaría comprobar que la persona es realmente quien dice ser. La consola admite la selección de un identificador sin contraseña. A partir de esa identidad simulada, los servicios exigen actividad, rol y, cuando corresponde, propiedad de la reserva. En P08, el solicitante intenta aprobar su reserva y la operación se deniega. El listado conserva el estado pendiente.

La trazabilidad permite reconstruir una decisión a partir de su registro. Ante una aprobación válida interesa saber quién actuó, cuándo y entre qué estados. El historial de Taller A muestra dos transiciones del actor 2. El solicitante recupera el aviso de aprobación. La finalización genera historial y queda fuera de los tres estados que generan aviso.

La mantenibilidad interesa porque una modificación del almacenamiento podría obligar a reescribir las reglas. El cambio observado consistió en añadir adaptadores y ajustar el ensamblaje conservando los archivos del dominio. El alcance de esa observación se precisa en §11.1.

La facilidad de prueba depende de poder preparar datos, provocar una condición y observar su resultado. En memoria se puede construir una reserva y comprobar su transición sin un servidor. Una base exclusiva permite además verificar errores e integridad que dependen de PostgreSQL. El anexo E distingue los dos entornos.

### 11.1 Escenarios de evaluación y límites

Tabla 15

Escenarios de evaluación de los atributos de calidad

| Atributo | Estímulo y entorno | Respuesta observable | Medida y evidencia |
|---|---|---|---|
| Autorización | Un solicitante activo intenta aprobar en PostgreSQL. | La fachada exige el rol responsable y deniega el comando. | P08. La reserva sigue pendiente. La identidad se simula. |
| Trazabilidad | El responsable aprueba una reserva y se reinicia el proceso. | Se recuperan actor, fecha, estados y aviso. Al cancelar, el actor es el propietario. | P09 y reinicio. Historial de A recuperable. |
| Mantenibilidad | Se sustituye memoria por PostgreSQL. | Se adaptan persistencia y composición conservando las entidades. | 0 archivos de dominio entre 37 modificados (8821e23–40181eb). |
| Facilidad de prueba | Se ejecutan reglas aisladas e integración con una base exclusiva. | Las pruebas unitarias usan memoria; las de integración ejercitan escritura y reversión. | 56 unitarias y 8 de integración exitosas. IT-04 fuerza el fallo del observador. |

No se midieron rendimiento, escalabilidad ni disponibilidad institucional.

## 12. Diagramas C4

El modelo C4 organiza cuatro aproximaciones sucesivas a un mismo sistema: contexto, contenedores, componentes y código (Brown, s. f.). En cada nivel se delimita una parte del nivel anterior. El recorrido comienza con las personas que solicitan y autorizan el uso de un recurso y termina en el componente Java que coordina una decisión.

### 12.1 Contexto

Figura 1

Diagrama de contexto C4

![Diagrama de contexto C4](figuras/fig-01.png)
Nota. Lea desde cada persona hacia el sistema que utiliza. El administrador mantiene el catálogo, el solicitante pide intervalos y el responsable decide. La frontera incluye el registro de avisos e historial. Al mantener la solución como una sola caja, esta vista permite discutir responsabilidades con los usuarios. La figura 2 abre esa caja para mostrar dónde se ejecuta y conserva la información.

### 12.2 Contenedores

Figura 2

Diagrama de contenedores C4

![Diagrama de contenedores C4](figuras/fig-02.png)
Nota. Las personas introducen órdenes en una aplicación Java de consola. Una segunda unidad, PostgreSQL, conserva los datos entre ejecuciones. La conexión JDBC permite al programa enviar SQL por la red incluso cuando ambos procesos se ejecutan en un mismo equipo. Un contenedor C4 designa aquí una unidad ejecutable o de almacenamiento. La figura 3 amplía la aplicación Java.

### 12.3 Componentes

Figura 3

Diagrama de componentes C4

![Diagrama de componentes C4](figuras/fig-03.png)
Nota. Elaboración propia, versión PostgreSQL. Componentes actuales: Main → menús, servicios y adaptadores; MenuReservas → ReservaFacade/consultas; ReservaFacade → puertos Repository, Transaccion, ControlAcceso, ValidadorDisponibilidad y PublicadorReserva; adaptadores JDBC implementan los puertos y utilizan ConexionPostgres. Las figuras 3 y 3A y la explicación de §12 documentan el modelo.

### 12.4 Código (nivel 4)

El cuarto nivel amplía el componente de comandos de reservas de la figura 3. La fachada coordina una aprobación mediante contratos de consulta, escritura y transacción. Para leer la figura 3A, parta de aprobarReserva, siga las dependencias de la fachada hacia esos contratos y localice después las clases concretas que los implementan. Las flechas de dependencia indican qué tipo conoce cada clase. El orden temporal de llamadas durante una aprobación se muestra en la figura 8.

Figura 3A

Diagrama de código C4: componente de comandos de reservas

![Diagrama de código C4: componente de comandos de reservas](figuras/fig-03a.png)
Nota. Elaboración propia a partir del código de main, commit 40181eb. Las firmas se abrevian para facilitar la lectura. Las dependencias apuntan hacia los contratos; las líneas discontinuas indican implementación. Fuente: https://github.com/popperbin/unireserva/blob/40181eb8efb8f91acbe5555cd20f21c6c408bcb5/src/main/java/com/unireserva/application/ReservaFacade.java.

### 12.5 Lectura conjunta de los cuatro niveles

El contexto identifica quién interviene. Los contenedores identifican qué se ejecuta y qué conserva los datos. Los componentes explican dónde se autorizan y coordinan las operaciones dentro de la aplicación. El nivel de código sigue las dependencias de la fachada al aprobar. El enunciado pide los tres primeros niveles. El equipo añadió el cuarto para vincular la figura 3 con clases verificables.

## 13. Modelo 4+1

El modelo 4+1 (Kruchten, 1995) describe la arquitectura desde cinco perspectivas. Vista lógica: cinco entidades relacionadas por identificadores; Reserva contiene las fechas, el motivo y el ciclo de estados. Las relaciones de HistorialReserva y Notificacion permiten identificar actor y destinatario. Figuras 5, 6 y 9.

Vista de desarrollo: domain, application, consola, infrastructure.postgresql e infrastructure.memoria. Main es raíz de composición; Maven compila, ejecuta pruebas unitarias e integración y empaqueta el JAR.

Vista de procesos: ejecución secuencial en consola; las operaciones de reserva se ejecutan dentro de una unidad transaccional JDBC y publican cambios síncronos. Un fallo propagado provoca rollback. No hay bus externo ni garantía de concurrencia general.

Vista física: equipo local con JDK 21, JAR y una instancia PostgreSQL accesible mediante JDBC/TCP. La base operativa y la base de pruebas deben ser distintas.

La quinta vista recorre una situación concreta para comprobar si las otras cuatro explican la misma decisión. En Sala Taller, la aprobación de Taller A ocupa el intervalo de 08:00 a 10:00. Taller B coincide durante una hora y permanece pendiente tras el intento de aprobación. Taller C comienza a las 10:00 y se aprueba. Una decisión posterior de rechazo deja constancia del destino de B.

### 13.1 Relación de vistas con el escenario de aprobación

La vista lógica (figuras 5 y 9) describe una reserva y las relaciones con usuario, recurso, historial y notificación. La de desarrollo (figuras 3, 3A y 6) muestra qué paquetes y contratos colaboran y cómo se construye la fachada. La de procesos (figura 8) explica la secuencia de autorización, validación, escritura y publicación dentro de una transacción. La física (figura 10) sitúa la JVM y PostgreSQL en el entorno de demostración; JDBC conecta ambos. La vista de escenarios integra las anteriores: el responsable aprueba Taller A (08:00–10:00), encuentra un conflicto al aprobar Taller B (09:00–11:00) y aprueba Taller C (10:00–12:00). Tras rechazar B y finalizar A, recupera las tres reservas, el historial y los avisos en una JVM nueva. El escenario y sus resultados se incluyen en §17 y Anexo F. No se confunden niveles de detalle C4 con perspectivas 4+1. La figura 3B compara las tres solicitudes sobre un mismo eje horario.

Figura 3B

Intervalos solicitados para Sala Taller

![Intervalos solicitados para Sala Taller](figuras/horarios-sala-taller.png)
Nota. Las barras representan los horarios solicitados el 7 de diciembre. B comparte con A el tramo de 09:00 a 10:00 y permanece pendiente hasta el rechazo explícito. C comienza a las 10:00 y se aprueba.

## 14. Diagramas UML y entidad–relación

### 14.1 Casos de uso

Figura 4

Diagrama de casos de uso

![Diagrama de casos de uso](figuras/fig-04.png)
Nota. Lea cada relación desde el actor hacia la operación. Un rol agrupa permisos y un caso de uso expresa un resultado que ese actor puede obtener. Siga al solicitante hasta la consulta de reservas: la aplicación limita los resultados a las propias. Dos actores pueden compartir una operación, como la consulta de reportes por administración y responsables. Las asociaciones indican participación. El orden de ejecución aparece en las figuras 7 y 8.

### 14.2 Clases

Figura 5

Diagrama de clases del dominio

![Diagrama de clases del dominio](figuras/fig-05.png)
Nota. Cada caja representa un tipo del dominio. Una reserva contiene el identificador de un usuario y el de un recurso. Al seguir esas dos asociaciones se distingue quién solicita de qué se solicita. Historial y avisos se vinculan con la reserva por su identificador. Las asociaciones describen el significado de los datos. En Java, los registros conservan identificadores y el acceso a otras entidades requiere un repositorio.

Figura 6

Diagrama de clases de aplicación y contratos

![Diagrama de clases de aplicación y contratos](figuras/fig-06.png)
Nota. Localice primero la fachada que ofrece los comandos. Sus dependencias representan los servicios y contratos necesarios para validar y guardar una decisión. Las implementaciones de persistencia satisfacen esos contratos. El historial se guarda a través del repositorio de reservas, lo que explica que cinco tablas relacionales requieran cuatro repositorios. La secuencia de aprobación de la figura 8 sitúa estas relaciones en el tiempo.

### 14.3 Secuencia para crear reserva

Figura 7

Secuencia de creación de reserva

![Secuencia de creación de reserva](figuras/fig-07.png)
Nota. Lea de arriba abajo. Las líneas verticales identifican los participantes y las flechas representan llamadas. El menú entrega actor, recurso, intervalo y motivo a la fachada. La autorización exige un solicitante activo, se recupera el recurso y se comprueba su estado. La nueva reserva valida fechas y motivo antes de guardarse como pendiente. La transacción devuelve el identificador. Al no haber estado anterior, la creación no genera una transición en el historial.

### 14.4 Secuencia para aprobar reserva

Figura 8

Secuencia de aprobación de reserva

![Secuencia de aprobación de reserva](figuras/fig-08.png)
Nota. El responsable inicia la operación en el menú. La fachada abre la unidad de trabajo, comprueba el rol, lee la reserva y verifica recurso y horario. Una transición válida se guarda y se publica antes de confirmar. El historial recibe el cambio primero y el notificador guarda el aviso para el solicitante. Si falla una reacción, el fallo vuelve al límite transaccional y se revierten las escrituras. La figura resume la ruta exitosa; P06 y la prueba IT-04 documentan dos rutas de fallo distintas.

### 14.5 Entidad–relación

Figura 9

Modelo entidad–relación

![Modelo entidad–relación](figuras/fig-09.png)
Nota. Parta de una fila de reserva y siga sus dos claves foráneas, referencias a un usuario y a un recurso existentes. En sentido inverso, un usuario o un recurso puede tener cero o muchas reservas. Una reserva puede originar cero o muchos cambios y avisos. Cada cambio conserva el identificador de quien actuó y cada aviso el de su destinatario. La clave primaria identifica una fila de forma única. El anexo A especifica atributos y restricciones, y el anexo B reproduce el esquema.

### 14.6 Componentes

Se reutiliza la figura 3 porque identifica componentes internos y relaciones; el enfoque C4 permite mostrar conjuntamente responsabilidades y dependencias. El lenguaje unificado de modelado (UML) aporta una notación común para clases, interacciones y despliegue. Se emplea la especificación de Object Management Group (2017).

### 14.7 Despliegue

Figura 10

Diagrama de despliegue

![Diagrama de despliegue](figuras/fig-10.png)
Nota. Los nodos sitúan dos procesos en ejecución: la máquina virtual que ejecuta el archivo de la aplicación y el servidor que mantiene la base. La conexión usa el protocolo TCP y los parámetros configurados para el entorno. Cerrar el primero permite verificar que el segundo conserva los registros. Para reproducir la integración se prepara una base exclusiva. La figura representa el despliegue de demostración.

### 14.8 Modelo relacional e integridad

El anexo A define cada columna y el anexo B reproduce el esquema SQL. Las cinco tablas tienen una clave primaria (PK) numérica que PostgreSQL genera al insertar una fila. Una clave foránea (FK) exige que el registro referenciado exista. ON DELETE RESTRICT impide borrar un registro mientras otros dependan de él. UNIQUE exige correos distintos, NOT NULL exige valores y CHECK limita fechas, estados, roles, tipos y textos. El actor del historial puede ser el solicitante cuando cancela su propia reserva.

La restricción excl_reserva_aprobada_sin_solapamiento emplea un árbol de búsqueda generalizado (GiST), estructura de índice que permite comparar simultáneamente un identificador y un intervalo. En EXCLUDE USING gist: recurso_id WITH = compara el mismo recurso; tsrange(fecha_inicio, fecha_fin, '[)') WITH && comprueba intersección de intervalos semiabiertos; WHERE (estado = 'APROBADA') limita la exclusión a filas aprobadas. btree_gist habilita la comparación de igualdad del identificador dentro de GiST. Java realiza primero la comprobación para explicar el error al usuario; la base aporta una segunda barrera frente a escrituras incompatibles. Esto no resuelve toda la concurrencia sobre una misma fila.

Atomicidad: la escritura de reserva, historial y aviso se confirma conjuntamente. Consistencia: las restricciones preservan invariantes relacionales; el dominio y servicios comprueban políticas adicionales. Aislamiento: PostgreSQL gestiona transacciones; la aplicación no garantiza todas las transiciones concurrentes. Durabilidad: los datos confirmados se recuperan tras reiniciar el JAR. ConexionPostgres usa la conexión transaccional activa, deshabilita autocommit, confirma al completar y revierte ante un fallo propagado.

El esquema crea índices de recurso por estado, reserva por usuario, recurso/estado y estado, historial por reserva/ID y notificación por usuario/ID. Varias consultas recuperan listar() y filtran en Java; por ello no se afirma que todos los índices se utilicen ni que exista una optimización de rendimiento medida. Una futura evolución podría filtrar y agregar en SQL, midiendo antes y después.

## 15. Registros de decisión arquitectónica (ADR)

### ADR 001 — Arquitectura hexagonal simplificada

Contexto: UniReserva requiere probar las reglas de fechas, permisos y disponibilidad sin depender de la interfaz ni del almacenamiento. El alcance académico exige una aplicación funcional, no una plataforma distribuida.

Decisión: adoptar arquitectura hexagonal simplificada, con domain, application, adaptadores de consola y persistencia, y Main como raíz de composición. Los servicios dependen de puertos; la infraestructura implementa esos contratos.

Alternativas: arquitectura en capas, viable con inversión de dependencias, y Clean Architecture, que también aísla las políticas del negocio. Se elige hexagonal porque los puertos expresan directamente las interacciones requeridas y permiten intercambiar adaptadores sin introducir capas innecesarias.

Consecuencias positivas: lógica independiente de tecnología, pruebas aisladas, sustitución de almacenamiento y posibilidad de añadir otro adaptador de entrada.

Consecuencias negativas: interfaces adicionales, ensamblaje explícito y necesidad de preservar la dirección de las dependencias.

Estado: aceptado el 27/11/2026; implementado y conservado en la entrega. Validación: la migración de memoria a PostgreSQL no modificó los archivos del dominio (comparación 8821e23–40181eb), y las pruebas unitarias ejecutan el núcleo con repositorios alternativos. Véanse §§7–8 y 11.

### ADR 002 — Persistencia relacional y Repository

Contexto: la persistencia en memoria permitió implementar y comprobar las reglas sin una base externa, pero perdía usuarios, recursos, reservas, historiales y avisos al terminar el proceso.

Decisión: utilizar PostgreSQL mediante JDBC en la ejecución normal, conservar los repositorios en memoria para pruebas unitarias y añadir el puerto Transaccion. Cuatro adaptadores JDBC utilizan ConexionPostgres; el esquema contiene cinco tablas y se inicializa al arrancar. Main selecciona las implementaciones e inyecta los contratos.

Alternativas: conservar memoria (simple pero volátil), una base embebida (persistente y con menor despliegue, pero distinta del entorno PostgreSQL elegido), o un mapeador objeto-relacional (ORM) como Hibernate (abstrae el mapeo, a cambio de dependencias y configuración adicionales). JDBC permite controlar SQL, restricciones y transacciones explícitamente, con un costo de implementación proporcionado al prototipo.

Consecuencias positivas: durabilidad, integridad mediante PK/FK/CHECK/UNIQUE, exclusión de reservas aprobadas solapadas, rollback y mantenimiento del dominio sin cambios.

Consecuencias negativas: servidor PostgreSQL, configuración de acceso, extensión btree_gist, mantenimiento del esquema y consultas/mapeo manuales. No se garantiza toda transición concurrente sobre una misma reserva.

Estado: aceptado e implementado. La migración añadió los adaptadores y el esquema (PR #11); la configuración .env y el diagnóstico de fallos de conexión se integraron después (PR #14). Validación: 56 unitarias, 8 integración y demostración de recuperación de datos tras reiniciar. Véanse §§7, 14 y 17, y anexos A–F.

### ADR 003 — Observer y Facade

Contexto: aprobar, rechazar, cancelar y finalizar reservas implica coordinar permisos, estado, persistencia y reacciones posteriores. Los menús no deben repetir esa lógica. El enunciado exige dos GoF de categorías diferentes.

Decisión: Facade estructural para comandos de reserva y Observer de comportamiento para reaccionar ante cambios. ReservaFacade delega validación, persistencia y publicación; PublicadorReserva recibe RegistroHistorial obligatoriamente y admite ObservadorReserva mediante suscripción. NotificadorReserva se suscribe al iniciar la aplicación. El historial y el aviso se escriben síncronamente dentro de la unidad transaccional.

Alternativas: llamadas directas a historial y avisos desde cada comando (duplicación y mayor acoplamiento), una fachada general para todo el sistema (riesgo de responsabilidades excesivas), o Adapter como GoF adicional sin integración externa que lo justifique. Se priorizan dos patrones aplicados a problemas reales.

Consecuencias positivas: interfaz de comandos sencilla, coordinación centralizada, reacciones separadas y trazabilidad consistente. Añadir un observador no exige modificar cada transición.

Consecuencias negativas: una publicación omitida rompería el historial; un observador fallido afecta la transacción; una fachada creciente podría concentrar responsabilidades excesivas. Se mitigan con una fachada limitada, historial obligatorio y pruebas de servicios, consola y rollback.

Estado: aceptado e implementado. Validación: P05–P09, ReservaFacadeTests, RegistroHistorialTests y la prueba de integración IT-04. Véanse §10, figuras 6 y 8 y Anexo C.

### ADR 004 — Separación entre comandos y consultas

Contexto: los roles escriben solicitudes o decisiones y consultan estados, historial y reportes con necesidades distintas.

Decisión: CQRS básico mediante clases de comandos y consultas separadas, con los mismos puertos y PostgreSQL.

Alternativas: servicio CRUD único; CQRS avanzado con almacenes separados, mensajería y proyecciones.

Justificación: la separación es suficiente para el alcance y evita una infraestructura distribuida.

Consecuencias positivas: claridad de responsabilidades, permisos y pruebas específicas.

Consecuencias negativas: más clases, consultas que calculan resultados al invocarse y ausencia de escalado independiente de lectura.

Estado: aceptado e implementado.

Evidencia: ReservaFacade, ReservaConsultas y ReporteConsultas; P10 y ConsultasReportesTests.

### ADR 005 — Prevención de conflictos de reservas

Contexto: dos solicitudes del mismo recurso pueden coincidir; los turnos consecutivos deben ser válidos y un bloqueo no equivale a un rechazo.

Decisión: utilizar intervalos [inicio, fin), comprobar recurso disponible y reservas aprobadas en ValidadorDisponibilidad al aprobar, y reforzar con una exclusión GiST parcial en PostgreSQL.

Alternativas: comprobación solo en Java, restricción única sobre recurso y fecha (insuficiente para intervalos), bloqueo general o serialización de todas las operaciones.

Consecuencias positivas: mensaje comprensible, turnos contiguos y garantía relacional de no solapamiento aprobado.

Consecuencias negativas: dependencia de btree_gist y mantenimiento del esquema, costo de validación y concurrencia de cambios sobre una misma fila aún no garantizada.

Estado: aceptado e implementado.

Evidencia P06, consecutivas, y prueba de integridad de PersistenciaPostgresIT; el esquema completo se incluye en Anexo B.

## 16. Arquitectura empresarial con TOGAF ADM simplificado

### 16.1 Alineación empresarial

TOGAF es un marco de arquitectura empresarial. Su método de desarrollo de arquitectura (Architecture Development Method, ADM) relaciona necesidades organizacionales con una arquitectura objetivo y una transición planificada (The Open Group, 2022). Aquí se seleccionaron cuatro elementos: descripción del proceso actual, proceso objetivo, análisis de brechas y hoja de ruta. El registro disperso dificulta coordinar a administración, solicitantes y responsables. Al centralizar recurso, intervalo, decisión y actor se obtiene información para seguimiento. Medir un beneficio organizacional exigiría acordar un periodo y una línea de base con una institución.

Tabla 16

Indicadores propuestos para seguimiento institucional

| Indicador | Cálculo y unidad | Fuente y condición |
|---|---|---|
| Tiempo medio de aprobación | Suma de minutos desde la creación hasta la primera aprobación / número de solicitudes aprobadas. | Reserva e historial. Sin aprobaciones, no aplica. |
| Solicitudes atendidas | Número de reservas distintas con una transición a APROBADA o RECHAZADA durante el periodo. | Historial. Cada solicitud se cuenta una vez. |
| Recursos disponibles | 100 × recursos en estado DISPONIBLE / total de recursos registrados. Unidad: porcentaje. | Catálogo de recursos. Sin recursos, no aplica. |

Son indicadores propuestos. Los cuatro reportes implementados se describen en §16.6.

### 16.2 Arquitectura actual (AS-IS)

Escenario hipotético: solicitudes por mensajes y llamadas; revisión manual en hojas de cálculo; registros dispersos, conflictos detectados tarde y escasa trazabilidad. Basado en el problema del enunciado, no en un diagnóstico real.

### 16.3 Arquitectura objetivo (TO-BE)

Actores identificados mediante usuario registrado, gestión centralizada, aprobación y rechazo sujetos a reglas, historial, avisos y reportes sobre datos persistentes. El prototipo demuestra el proceso con PostgreSQL, pero no sustituye un sistema institucional con autenticación real y concurrencia garantizada.

### 16.4 Análisis de brechas

Tabla 17

Brechas entre el proceso actual y el objetivo

| Ámbito | Situación y problema | Objetivo | Respuesta |
|---|---|---|---|
| Registro | Solicitudes dispersas y datos inconsistentes. | Registro centralizado. | Entidades y repositorios compartidos. |
| Horarios | La revisión manual puede duplicar una asignación. | Aprobar solo intervalos compatibles. | Validar recurso y horario al aprobar. |
| Seguimiento | Las decisiones dispersas dificultan identificar quién actuó. | Historial con actor, fecha y estado. | Publicar transiciones, guardar historial y generar avisos. |
| Gestión | Los conteos manuales dificultan conocer el uso. | Cuatro reportes sobre los registros. | Consultas sobre repositorios. Los indicadores institucionales quedan propuestos. |

### 16.5 Hoja de ruta

Tabla 18

Fases de evolución de la solución

| Fase | Resultado o entregable | Estado |
|---|---|---|
| 1 | Prototipo en memoria y verificación de operaciones y reglas. | Completada |
| 2 | Persistencia PostgreSQL, restricciones, transacciones y arranque configurable. | Completada |
| 3 | Autenticación real, sesiones y control de transiciones concurrentes. | Propuesta |
| 4 | Integraciones, indicadores, observabilidad y evaluación de escalabilidad. | Propuesta |

### 16.6 Resultados operativos y métricas de negocio

Reporte por estado: contar reservas en cada uno de los cinco estados; incluye categorías con cero. Reporte por usuario: contar las solicitudes de cada usuario en cualquier estado, incluidos los usuarios sin solicitudes. Utilización: sumar la duración en minutos de reservas FINALIZADAS de cada recurso y dividir por 60, expresada en horas; no es medición de ocupación física ni porcentaje de utilización. Recursos más solicitados: contar reservas de cualquier estado por recurso y ordenar descendentemente; los empates conservan el orden de registro. Los reportes son consultas calculadas en cada llamada por ReporteConsultas para administrador y responsable.

Los tres indicadores empresariales de §16.1 son propuestas de seguimiento, no pantallas adicionales implementadas. Las solicitudes atendidas deberían calcularse durante un periodo definido, recuperando transiciones de aprobación o rechazo y contando reservas distintas; el historial persistente proporciona la fuente. El tiempo promedio de aprobación y porcentaje de recursos disponibles requieren definir periodos y denominadores. No se han establecido líneas base ni metas medidas.

### 16.7 Criterios de evolución

Fase 1: prototipo funcional y reglas verificadas en memoria (completada). Fase 2: almacenamiento PostgreSQL, esquema y transacciones, arranque configurado, pruebas e identificación de fallos de conexión (completada). Fase 3: autenticación real, protección de sesiones y control de transiciones concurrentes (propuesta; aceptar tras pruebas de identidad y concurrencia). Fase 4: integración con servicios institucionales y medición de indicadores, observabilidad y escalabilidad (propuesta; aceptar mediante contratos, pruebas y mediciones). El alcance actual es un sistema secuencial de demostración y no un despliegue institucional.

## 17. Pruebas y evidencias

### 17.1 Estado técnico al 7/12/2026

Código de entrega verificado en main tras integrar el PR #14: https://github.com/popperbin/unireserva/commit/40181eb8efb8f91acbe5555cd20f21c6c408bcb5.

El ensayo archivado del 7 de diciembre utilizó Java 21 y PostgreSQL 17.12. Maven ejecutó 56 pruebas unitarias y ocho de integración, todas exitosas. La base de aceptación unireserva_demo y el esquema aceptacion_final corresponden al recorrido de consola. La suite automatizada de integración utiliza su propia base unireserva_test. En la auditoría se repitió la suite en una instancia local aislada y se obtuvieron los mismos totales, sin fallos, errores ni omisiones.

La prueba unitaria aísla una regla o servicio, mientras que la de integración comprueba la colaboración con PostgreSQL. Un solo método de integración recorre los diez requisitos de aceptación. Por otra parte, diez casos de consola observan el comportamiento desde la perspectiva de los usuarios. Las consultas SQL inspeccionan directamente lo persistido y la prueba de reinicio comprueba su recuperación en otro proceso. La prueba de reversión (rollback) fuerza el fallo de un observador y verifica que la reserva sigue pendiente, sin historial ni aviso parciales.

Los diez casos obligatorios fueron comprobados individualmente mediante consola sobre PostgreSQL real, además de la prueba de integración IT-01. Las figuras 11a–16 muestran capturas de las entradas y extractos de la salida emitida por el JAR; los resultados completos y los identificadores de evidencia se incluyen en los anexos E–G.

### 17.2 Pruebas obligatorias

Tabla 19

Aceptación del registro, validación temporal y primera aprobación

| Caso | Precondición, actor y procedimiento | Resultado esperado y observado | Evidencia |
|---|---|---|---|
| P01. Registrar usuario | Con el catálogo inicial cargado, el administrador abre Usuarios y recursos, registra nombre, correo y rol y consulta el listado. Entrada: administrador 1 registra a Lina Demo, rol SOLICITANTE. | Usuario ID 5 visible en la consulta. | Fig. 11a |
| P02. Registrar recurso | Con la sesión del administrador, se abre el registro de recursos, se introducen nombre, tipo, descripción y ubicación y se consulta el catálogo. Entrada: administrador 1 registra Sala Taller, tipo SALA, bloque D, 24 puestos. | Recurso ID 6 disponible. | Fig. 11b |
| P03. Crear reserva válida | Con Sala Taller disponible, la solicitante abre el menú de reservas, elige Crear e introduce el intervalo y el motivo. Entrada: Sofía (3), Sala Taller (6), 07/12/2026 08:00–10:00, motivo Taller A. | Reserva 1 PENDIENTE. | Fig. 12a |
| P04. Intervalo inválido | Con Taller A ya registrado, la solicitante intenta crear otra reserva del mismo recurso invirtiendo los extremos del intervalo. Se comparan el mensaje y los conteos SQL. Entrada: 10:00–08:00, motivo Fecha invertida. | Rechazo por fecha final no posterior; SQL confirmó una sola reserva y cero filas del intento inválido. | Fig. 12b |
| P05. Aprobar reserva disponible | Con Taller A pendiente y el recurso disponible, el responsable selecciona Aprobar, introduce el identificador 1 y consulta el estado. Entrada: responsable 2, reserva 1. | Aprobación y listado APROBADA. | Fig. 13a |

Dictamen: cinco casos aprobados. IT-01 también recorre los requisitos de aceptación.

Tabla 20

Aceptación de conflictos, mantenimiento, permisos, seguimiento y reportes

| Caso | Precondición, actor y procedimiento | Resultado esperado y observado | Evidencia |
|---|---|---|---|
| P06. Conflicto de horario | Con A aprobada, la solicitante crea B y C. El responsable intenta aprobar ambas por separado y consulta la lista antes de tomar otras decisiones. Entrada: reserva 1 aprobada 08:00–10:00; solicitudes 2 (09:00–11:00) y 3 (10:00–12:00). | Solicitud 2 bloqueada y PENDIENTE, solicitud 3 APROBADA. | Figs. 13b–13c e IT-05. |
| P07. Recurso en mantenimiento | Con Portátil 12 en mantenimiento, la solicitante intenta crear una reserva para ese equipo. La validación tiene lugar antes de guardar. Entrada: recurso 5, Portátil 12, 08:00–10:00. | Denegación de solicitud por MANTENIMIENTO. | Fig. 12c |
| P08. Aprobar sin permiso | Con la reserva 1 pendiente, la solicitante selecciona Aprobar e introduce su identificador. Esta comprobación precede en el tiempo a P05. Entrada: solicitante 3 intenta aprobar reserva 1 antes de P05. | Denegación por rol y conservación de PENDIENTE. | Fig. 12d |
| P09. Historial y avisos | Tras resolver el conflicto, el responsable rechaza B y finaliza A. Se consulta el historial de A y la solicitante abre sus avisos. Entrada: responsable 2 rechaza reserva 2 y finaliza reserva 1. | Historial de reserva 1 con fechas y actor 2; avisos de aprobación de reservas 1 y 3 y rechazo de 2. | Figs. 14a–14b |
| P10. Reportes | Después de P09, el responsable abre Reportes y solicita las cuatro consultas con las mismas filas persistidas. | Una APROBADA, una RECHAZADA, una FINALIZADA, cero PENDIENTES y CANCELADAS; Sofía 3 solicitudes, Sala Taller 2 horas finalizadas y 3 solicitudes. | Figs. 15a–15b |

Dictamen: cinco casos aprobados. IT-01 también recorre los requisitos de aceptación.

Resultado: 10/10 casos de aceptación de consola aprobados en el ensayo del 7/12/2026. Las 64 pruebas automatizadas (56 unitarias y 8 de integración) son una métrica independiente; no se suman los diez casos a la suite.

### 17.3 Evidencias

Ejecución: JDK 21, PostgreSQL 15+ con btree_gist, Git y Maven Wrapper. Crear bases y usuarios independientes unireserva y unireserva_test. Configurar UNIRESERVA_DB_URL, UNIRESERVA_DB_USER, UNIRESERVA_DB_PASSWORD y las tres variables UNIRESERVA_TEST_DB_* para integración; ejecutar .\mvnw.cmd verify o ./mvnw verify y java -jar target/unireserva-0.1.0-SNAPSHOT.jar. El esquema SQL se inicializa al arrancar. La versión entregada permite usar .env para configuración operativa. Véase el procedimiento completo del Anexo D. Cerrar y reiniciar para demostrar persistencia.

Paquete de evidencia del ensayo final: https://github.com/popperbin/unireserva/tree/d6e797f001ae4d6cf4a998f4f05f2288681342b7/evidencia/entrega-final. Contiene 18 capturas, entradas, transcripciones, consultas SQL, informe de Maven y manifiesto de integridad. La versión del código ejecutado es 40181eb; el commit d6e797f contiene únicamente evidencias.

### 17.4 Evidencias de aceptación con PostgreSQL (P01–P10)

Las figuras siguientes reproducen la entrada y líneas seleccionadas de la salida del programa en la demostración con Java 21 y PostgreSQL 17.12. El anexo F reconstruye el orden de ejecución y contrasta el resultado con las filas almacenadas. Las transcripciones íntegras se conservan como evidencia complementaria. Los identificadores de las solicitudes permiten seguir una misma reserva entre figuras.

Figura 11a

P01. Registro de usuario

![P01. Registro de usuario](../evidencia/entrega-final/capturas/P01-registro-usuario.png)
Nota. Lina Demo se registra como solicitante (ID 5) y se consulta en el listado. Ejecución del 7/12/2026, PostgreSQL 17.12.

Figura 11b

P02. Registro de recurso

![P02. Registro de recurso](../evidencia/entrega-final/capturas/P02-registro-recurso.png)
Nota. Sala Taller (ID 6), bloque D, queda DISPONIBLE. Ejecución del 7/12/2026, PostgreSQL 17.12.

Figura 12a

P03. Creación de reserva válida

![P03. Creación de reserva válida](../evidencia/entrega-final/capturas/P03-reserva-valida.png)
Nota. Sofía crea la reserva 1 (08:00–10:00) para Sala Taller; queda PENDIENTE. Ejecución del 7/12/2026, PostgreSQL 17.12.

Figura 12b

P04. Intervalo invertido

![P04. Intervalo invertido](../evidencia/entrega-final/capturas/P04-intervalo-invalido.png)
Nota. Se rechaza 10:00–08:00; SQL confirma una reserva total y cero filas del intento inválido. Ejecución del 7/12/2026, PostgreSQL 17.12.

Figura 12c

P07. Recurso en mantenimiento

![P07. Recurso en mantenimiento](../evidencia/entrega-final/capturas/P07-mantenimiento.png)
Nota. La aplicación deniega la solicitud del recurso 5, Portátil 12, en MANTENIMIENTO. Ejecución del 7/12/2026, PostgreSQL 17.12.

Figura 12d

P08. Denegación por rol

![P08. Denegación por rol](../evidencia/entrega-final/capturas/P08-autorizacion.png)
Nota. El solicitante 3 no puede aprobar la reserva 1; conserva PENDIENTE. Ejecución del 7/12/2026, PostgreSQL 17.12.

Figura 13a

P05. Aprobación de reserva

![P05. Aprobación de reserva](../evidencia/entrega-final/capturas/P05-aprobacion.png)
Nota. El responsable 2 aprueba la reserva 1; el listado confirma APROBADA. Ejecución del 7/12/2026, PostgreSQL 17.12.

Figura 13b

P06A. Solicitudes solapada y consecutiva

![P06A. Solicitudes solapada y consecutiva](../evidencia/entrega-final/capturas/P06A-solicitudes.png)
Nota. Se registran las solicitudes 2 (09:00–11:00) y 3 (10:00–12:00) para el mismo recurso. Ejecución del 7/12/2026, PostgreSQL 17.12.

Figura 13c

P06B. Conflicto e intervalo consecutivo

![P06B. Conflicto e intervalo consecutivo](../evidencia/entrega-final/capturas/P06B-conflicto.png)
Nota. La aprobación de la reserva 2 se bloquea y queda PENDIENTE; la consecutiva 3 se aprueba. Ejecución del 7/12/2026, PostgreSQL 17.12.

Figura 14a

P09A. Historial de transiciones

![P09A. Historial de transiciones](../evidencia/entrega-final/capturas/P09A-historial.png)
Nota. El historial registra PENDIENTE → APROBADA → FINALIZADA con fecha y actor 2. Ejecución del 7/12/2026, PostgreSQL 17.12.

Figura 14b

P09B. Avisos del solicitante

![P09B. Avisos del solicitante](../evidencia/entrega-final/capturas/P09B-avisos.png)
Nota. Se recuperan dos avisos de aprobación y uno de rechazo. Ejecución del 7/12/2026, PostgreSQL 17.12.

Figura 15a

P10. Reportes de estado, usuario y utilización

![P10. Reportes de estado, usuario y utilización](../evidencia/entrega-final/capturas/P10-reportes.png)
Nota. Una reserva aprobada, una rechazada y una finalizada; Sofía tiene tres solicitudes y Sala Taller acumula dos horas finalizadas. Ejecución del 7/12/2026, PostgreSQL 17.12.

Figura 15b

P10. Recursos más solicitados

![P10. Recursos más solicitados](../evidencia/entrega-final/capturas/P10-reportes-2.png)
Nota. Sala Taller encabeza el reporte con tres solicitudes. Ejecución del 7/12/2026, PostgreSQL 17.12.

### 17.5 Evidencia PostgreSQL: persistencia tras reinicio

Figura 16

Persistencia después del reinicio

![Persistencia después del reinicio](../evidencia/entrega-final/capturas/adicionales/REINICIO-persistencia.png)
Nota. Una JVM nueva recupera las tres reservas (FINALIZADA, RECHAZADA y APROBADA), historial y avisos. Ejecución del 7/12/2026, PostgreSQL 17.12.

### 17.6 Cobertura y reproducibilidad

La reproducción independiente contrastó los mensajes esperados de cada bloque de consola y los estados recuperados tras el reinicio. El anexo D explica la configuración y los menús, el E identifica las comprobaciones automatizadas, el F presenta el orden del ensayo y el G vincula requisitos y evidencias. El glosario del anexo H reúne los términos utilizados.

## 18. Conclusiones

UniReserva gestiona recursos, solicitudes y decisiones con trazabilidad. La migración reemplazó los adaptadores de almacenamiento y conservó las reglas del dominio. Los diez casos de consola y las 64 pruebas automatizadas pasaron en main 40181eb.

PostgreSQL conserva los datos entre sesiones y permite revertir operaciones incompletas. La consola identifica al actor por ID. Un despliegue institucional requiere autenticación y control de transiciones concurrentes sobre la misma reserva.

El ensayo permite distinguir dos resultados organizacionales: el horario de B quedó protegido al bloquear su aprobación y la decisión posterior de rechazarlo quedó disponible para consulta. La coexistencia de ambos hechos explica por qué una solicitud pendiente, por sí sola, no compromete un recurso.

### Balance de objetivos y límites

El objetivo funcional se cumple mediante servicios de usuarios, recursos, reservas, historial, notificaciones y reportes. El objetivo arquitectónico se evidencia por la separación de responsabilidades y la migración del almacenamiento sin cambios en el dominio. El objetivo de validación se respalda con pruebas unitarias, integración PostgreSQL y el recorrido documentado de dos procesos Java. El objetivo empresarial se desarrolla mediante el proceso objetivo y tres indicadores propuestos, no mediante resultados de una organización real. Se conserva la limitación de identidad simulada, falta de garantía general de concurrencia, ausencia de mediciones de rendimiento y falta de integración con sistemas institucionales. La recomendación es mantener el alcance del prototipo y utilizar la arquitectura existente como base para evolución futura, sin afirmar que el sistema es apto para producción.

## Referencias

Brown, S. (s. f.). The C4 model for visualising software architecture. https://c4model.com/

Cockburn, A. (2005, 4 de septiembre). The hexagonal (ports & adapters) architecture (HaT Technical Report 2005.02). https://alistair.cockburn.us/hexagonal-architecture

Fowler, M. (s. f.). Repository. https://martinfowler.com/eaaCatalog/repository.html

Fowler, M. (2004, 23 de enero). Inversion of control containers and the dependency injection pattern. https://martinfowler.com/articles/injection.html

Fowler, M. (2011, 14 de julio). CQRS. https://martinfowler.com/bliki/CQRS.html

Gamma, E., Helm, R., Johnson, R., & Vlissides, J. (1995). Design patterns: Elements of reusable object-oriented software. Addison-Wesley.

Kruchten, P. (1995). The 4+1 view model of architecture. IEEE Software, 12(6), 42–50. https://doi.org/10.1109/52.469759

Martin, R. C. (2012, 13 de agosto). The clean architecture. The Clean Code Blog. https://blog.cleancoder.com/uncle-bob/2012/08/13/the-clean-architecture.html

Nygard, M. (2011, 15 de noviembre). Documenting architecture decisions. Cognitect. https://cognitect.com/blog/2011/11/15/documenting-architecture-decisions

Object Management Group. (2017). Unified modeling language (Version 2.5.1). https://www.omg.org/spec/UML/2.5.1

popperbin. (2026a, 6 de diciembre). Verificar: ejecución 47729793618 [Registro de integración continua de main]. GitHub Actions. https://github.com/popperbin/unireserva/actions/runs/47729793618

popperbin. (2026b, 6 de diciembre). UniReserva (commit 40181eb) [Código fuente]. GitHub. https://github.com/popperbin/unireserva/commit/40181eb8efb8f91acbe5555cd20f21c6c408bcb5

Proyecto final integrador: Arquitectura de software empresarial. (s. f.). [Enunciado de trabajo académico no publicado].

The Open Group. (2022). The TOGAF standard, 10th edition: Architecture development method. https://pubs.opengroup.org/togaf-standard/adm/

## Anexo A. Diccionario de datos

### usuario

Tabla A1

Columnas de usuario

| Columna | Tipo SQL | Significado y restricciones |
|---|---|---|
| id | BIGINT IDENTITY | Clave primaria; identificador generado. |
| nombre | VARCHAR(150) | Nombre no vacío. |
| correo | VARCHAR(150) | Correo único y no vacío. |
| rol | VARCHAR(30) | ADMINISTRADOR, SOLICITANTE o RESPONSABLE. |
| activo | BOOLEAN | Valor inicial TRUE. |

Todas las columnas del diccionario son obligatorias (NOT NULL). Las seis claves foráneas restringen el borrado del registro referenciado.

### recurso

Tabla A2

Columnas de recurso

| Columna | Tipo SQL | Significado y restricciones |
|---|---|---|
| id | BIGINT IDENTITY | Clave primaria; identificador generado. |
| nombre | VARCHAR(150) | Nombre no vacío. |
| tipo | VARCHAR(30) | SALA, LABORATORIO, EQUIPO_COMPUTO, PROYECTOR, AUDITORIO o VEHICULO. |
| descripcion | VARCHAR(500) | Descripción. Valor inicial: cadena vacía. |
| ubicacion | VARCHAR(200) | Ubicación. Valor inicial: cadena vacía. |
| estado | VARCHAR(30) | DISPONIBLE, INACTIVO o MANTENIMIENTO. |

### reserva

Tabla A3

Columnas de reserva

| Columna | Tipo SQL | Significado y restricciones |
|---|---|---|
| id | BIGINT IDENTITY | Clave primaria; identificador generado. |
| usuario_id | BIGINT | Clave foránea a usuario.id. |
| recurso_id | BIGINT | Clave foránea a recurso.id. |
| fecha_inicio | TIMESTAMP | Inicio incluido. |
| fecha_fin | TIMESTAMP | Fin excluido; posterior al inicio. |
| motivo | VARCHAR(500) | Motivo no vacío. |
| estado | VARCHAR(30) | Uno de los cinco estados de §6. |
| fecha_creacion | TIMESTAMP | Momento en que se creó la solicitud. |

La exclusión GiST impide que dos reservas aprobadas del mismo recurso tengan intervalos solapados.

### historial_reserva

Tabla A4

Columnas de historial_reserva

| Columna | Tipo SQL | Significado y restricciones |
|---|---|---|
| id | BIGINT IDENTITY | Clave primaria; identificador generado. |
| reserva_id | BIGINT | Clave foránea a reserva.id. |
| estado_anterior | VARCHAR(30) | Estado de origen, uno de los cinco de §6. |
| estado_nuevo | VARCHAR(30) | Estado alcanzado, uno de los cinco de §6. |
| fecha_cambio | TIMESTAMP | Fecha y hora de la transición. |
| usuario_responsable_id | BIGINT | Clave foránea a usuario.id. Identifica a quien actuó, incluido el propietario al cancelar. |

### notificacion

Tabla A5

Columnas de notificacion

| Columna | Tipo SQL | Significado y restricciones |
|---|---|---|
| id | BIGINT IDENTITY | Clave primaria; identificador generado. |
| usuario_id | BIGINT | Clave foránea a usuario.id; destinatario. |
| reserva_id | BIGINT | Clave foránea a reserva.id. |
| mensaje | VARCHAR(500) | Texto del aviso, no vacío. |
| fecha | TIMESTAMP | Fecha y hora del aviso. |
| estado_reserva | VARCHAR(30) | El esquema admite los cinco estados. La aplicación emite avisos al aprobar, rechazar o cancelar. |

### Relaciones e índices

Un usuario y un recurso pueden participar en múltiples reservas; cada reserva puede tener múltiples transiciones y avisos; cada actor o destinatario puede estar relacionado con múltiples registros. Los índices se detallan en §14.8 y en el script del Anexo B. Las fechas se almacenan como TIMESTAMP sin zona horaria; no existe una política de zonas horarias implementada.

## Anexo B. Script SQL completo

Reproducción íntegra de src/main/resources/sql/schema.sql en la revisión 40181eb. Se aplica al inicializar PostgreSQL y puede ejecutarse manualmente; las sentencias IF NOT EXISTS hacen repetible la creación inicial. No constituye un sistema de migraciones versionadas. Fuente: https://github.com/popperbin/unireserva/blob/40181eb8efb8f91acbe5555cd20f21c6c408bcb5/src/main/resources/sql/schema.sql

### Código SQL

```sql
-- Esquema relacional de UniReserva para PostgreSQL.
-- Ejecucion idempotente: puede aplicarse manualmente con psql o automaticamente al iniciar la aplicacion.

-- Extension requerida para impedir en base de datos el solapamiento de reservas APROBADAS.
CREATE EXTENSION IF NOT EXISTS btree_gist;

-- 1. Tabla usuario (1:N con reserva, historial_reserva y notificacion)
CREATE TABLE IF NOT EXISTS usuario (
    id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    nombre VARCHAR(150) NOT NULL,
    correo VARCHAR(150) NOT NULL,
    rol VARCHAR(30) NOT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT uq_usuario_correo UNIQUE (correo),
    CONSTRAINT chk_usuario_nombre_no_vacio CHECK (char_length(btrim(nombre)) > 0),
    CONSTRAINT chk_usuario_correo_no_vacio CHECK (char_length(btrim(correo)) > 0),
    CONSTRAINT chk_usuario_rol CHECK (rol IN ('ADMINISTRADOR', 'SOLICITANTE', 'RESPONSABLE'))
);

-- 2. Tabla recurso (1:N con reserva)
CREATE TABLE IF NOT EXISTS recurso (
    id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    nombre VARCHAR(150) NOT NULL,
    tipo VARCHAR(30) NOT NULL,
    descripcion VARCHAR(500) NOT NULL DEFAULT '',
    ubicacion VARCHAR(200) NOT NULL DEFAULT '',
    estado VARCHAR(30) NOT NULL,
    CONSTRAINT chk_recurso_nombre_no_vacio CHECK (char_length(btrim(nombre)) > 0),
    CONSTRAINT chk_recurso_tipo CHECK (
        tipo IN ('SALA', 'LABORATORIO', 'EQUIPO_COMPUTO', 'PROYECTOR', 'AUDITORIO', 'VEHICULO')
    ),
    CONSTRAINT chk_recurso_estado CHECK (estado IN ('DISPONIBLE', 'INACTIVO', 'MANTENIMIENTO'))
);

-- Justificacion: acelera la consulta de recursos disponibles (consultarRecursosDisponibles).
CREATE INDEX IF NOT EXISTS idx_recurso_estado ON recurso (estado);

-- 3. Tabla reserva (N:1 usuario, N:1 recurso; 1:N con historial_reserva y notificacion)
CREATE TABLE IF NOT EXISTS reserva (
    id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    usuario_id BIGINT NOT NULL,
    recurso_id BIGINT NOT NULL,
    fecha_inicio TIMESTAMP NOT NULL,
    fecha_fin TIMESTAMP NOT NULL,
    motivo VARCHAR(500) NOT NULL,
    estado VARCHAR(30) NOT NULL,
    fecha_creacion TIMESTAMP NOT NULL,
    CONSTRAINT fk_reserva_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id) ON DELETE RESTRICT,
    CONSTRAINT fk_reserva_recurso FOREIGN KEY (recurso_id) REFERENCES recurso (id) ON DELETE RESTRICT,
    CONSTRAINT chk_reserva_fechas CHECK (fecha_fin > fecha_inicio),
    CONSTRAINT chk_reserva_motivo_no_vacio CHECK (char_length(btrim(motivo)) > 0),
    CONSTRAINT chk_reserva_estado CHECK (
        estado IN ('PENDIENTE', 'APROBADA', 'RECHAZADA', 'CANCELADA', 'FINALIZADA')
    ),
    -- Intervalo semiabierto [fecha_inicio, fecha_fin): impide solapamientos aprobados permitiendo consecutivas.
    CONSTRAINT excl_reserva_aprobada_sin_solapamiento
        EXCLUDE USING gist (recurso_id WITH =, tsrange(fecha_inicio, fecha_fin, '[)') WITH &&)
        WHERE (estado = 'APROBADA')
);

-- Justificacion: filtrados por usuario (privacidad de solicitante), por recurso y por estado en consultas/reportes.
CREATE INDEX IF NOT EXISTS idx_reserva_usuario_id ON reserva (usuario_id);
CREATE INDEX IF NOT EXISTS idx_reserva_recurso_estado ON reserva (recurso_id, estado);
CREATE INDEX IF NOT EXISTS idx_reserva_estado ON reserva (estado);

-- 4. Tabla historial_reserva (N:1 reserva, N:1 usuario responsable)
CREATE TABLE IF NOT EXISTS historial_reserva (
    id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    reserva_id BIGINT NOT NULL,
    estado_anterior VARCHAR(30) NOT NULL,
    estado_nuevo VARCHAR(30) NOT NULL,
    fecha_cambio TIMESTAMP NOT NULL,
    usuario_responsable_id BIGINT NOT NULL,
    CONSTRAINT fk_historial_reserva FOREIGN KEY (reserva_id) REFERENCES reserva (id) ON DELETE RESTRICT,
    CONSTRAINT fk_historial_usuario FOREIGN KEY (usuario_responsable_id) REFERENCES usuario (id) ON DELETE RESTRICT,
    CONSTRAINT chk_historial_estado_anterior CHECK (
        estado_anterior IN ('PENDIENTE', 'APROBADA', 'RECHAZADA', 'CANCELADA', 'FINALIZADA')
    ),
    CONSTRAINT chk_historial_estado_nuevo CHECK (
        estado_nuevo IN ('PENDIENTE', 'APROBADA', 'RECHAZADA', 'CANCELADA', 'FINALIZADA')
    )
);

-- Justificacion: consulta ordenada del historial de cambios de una reserva (historialDe).
CREATE INDEX IF NOT EXISTS idx_historial_reserva_id ON historial_reserva (reserva_id, id);

-- 5. Tabla notificacion (N:1 usuario, N:1 reserva)
CREATE TABLE IF NOT EXISTS notificacion (
    id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    usuario_id BIGINT NOT NULL,
    reserva_id BIGINT NOT NULL,
    mensaje VARCHAR(500) NOT NULL,
    fecha TIMESTAMP NOT NULL,
    estado_reserva VARCHAR(30) NOT NULL,
    CONSTRAINT fk_notificacion_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id) ON DELETE RESTRICT,
    CONSTRAINT fk_notificacion_reserva FOREIGN KEY (reserva_id) REFERENCES reserva (id) ON DELETE RESTRICT,
    CONSTRAINT chk_notificacion_mensaje_no_vacio CHECK (char_length(btrim(mensaje)) > 0),
    CONSTRAINT chk_notificacion_estado CHECK (
        estado_reserva IN ('PENDIENTE', 'APROBADA', 'RECHAZADA', 'CANCELADA', 'FINALIZADA')
    )
);

-- Justificacion: lectura de notificaciones por usuario en orden de emision (listarPorUsuario).
CREATE INDEX IF NOT EXISTS idx_notificacion_usuario_id ON notificacion (usuario_id, id);
```
## Anexo C. Fragmentos representativos de implementación

Los extractos siguientes pertenecen a la revisión 40181eb y no son un programa independiente. Se omiten imports, comentarios o métodos ajenos al objetivo del fragmento; los nombres y firmas son los originales. Las clases completas forman parte del entregable de código fuente.

### Contrato ReservaRepository (interfaz; se omiten imports)

```
public interface ReservaRepository {
	Reserva guardar(Reserva reserva);
	Optional<Reserva> buscarPorId(long id);
	List<Reserva> listar();
	/** Con id 0 asigna un id. Devuelve lo guardado. */
	HistorialReserva agregarHistorial(HistorialReserva cambio);
	/** Cambios de una reserva, en el orden en que ocurrieron. */
	List<HistorialReserva> historialDe(long reservaId);
}
```
### Facade, Dependency Injection y autorización: constructor de seis dependencias

```
public ReservaFacade(ControlAcceso acceso, RecursoRepository recursos, ReservaRepository reservas,
			ValidadorDisponibilidad validador, PublicadorReserva publicador, Transaccion transaccion) {
		this.acceso = acceso;
		this.recursos = recursos;
		this.reservas = reservas;
		this.validador = validador;
		this.publicador = publicador;
		this.transaccion = transaccion;
	}
```
### Facade: aprobación y coordinación transaccional

```
public void aprobarReserva(long actorId, long reservaId) {
		transaccion.ejecutar(() -> {
			acceso.exigir(actorId, Rol.RESPONSABLE);
			Reserva r = reserva(reservaId);
			validador.exigirRecursoDisponible(recurso(r.recursoId()));
			validador.exigirSinConflicto(r);
			cambiar(actorId, r, EstadoReserva.APROBADA);
		});
	}
```
### Observer: publicación obligatoria de historial y notificación de suscriptores

```
public void publicar(CambioEstado cambio) {
		historial.alCambiar(cambio);
		observadores.forEach(o -> o.alCambiar(cambio));
	}
```
### Puerto transaccional: implementación JDBC

```
public <T> T ejecutar(Supplier<T> accion) {
		return conexion.enTransaccion(accion);
	}
```
### CQRS: consulta de reservas por estado

```
public Map<EstadoReserva, Long> generarReporteReservasPorEstado(long actorId) {
		List<Reserva> todas = leer(actorId);
		Map<EstadoReserva, Long> reporte = new EnumMap<>(EstadoReserva.class);
		for (EstadoReserva e : EstadoReserva.values())
			reporte.put(e, todas.stream().filter(r -> r.estado() == e).count());
		return reporte;
	}
```
## Anexo D. Manual de instalación y usuario

Usar una base dedicada para el prototipo, no una base con datos institucionales. Requiere JDK 21, Git, acceso a Internet para la primera descarga de Maven Wrapper y dependencias, PostgreSQL 15+ en ejecución y extensión btree_gist disponible.

### D.1 Preparar la base operativa

En psql o pgAdmin, conectar como administrador a la base postgres y ejecutar por separado las siguientes sentencias. Sustituir la contraseña ficticia por una local. No publicar secretos.

### SQL de preparación

```
CREATE USER unireserva WITH PASSWORD 'tu_clave_local';
CREATE DATABASE unireserva OWNER unireserva;
REVOKE CONNECT ON DATABASE unireserva FROM PUBLIC;
```
### D.2 Configuración

Copiar .env.example a .env en el directorio raíz del proyecto (el mismo que pom.xml), guardar en UTF-8, escribir valores sin comillas y usar la contraseña real local. Git ignora .env. Ajustar host, puerto y nombre si difieren. El usuario necesita permiso de creación de tablas y de instalación de btree_gist si no está instalada. La prioridad es propiedad Java (-Dunireserva.db.url, -Dunireserva.db.user, -Dunireserva.db.password), variable de entorno, .env, valor predeterminado.

### Ejemplo .env

```
UNIRESERVA_DB_URL=jdbc:postgresql://localhost:5432/unireserva
UNIRESERVA_DB_USER=unireserva
UNIRESERVA_DB_PASSWORD=tu_clave_local
```
### D.3 Base exclusiva de integración

La suite comprueba base y roles efectivos antes de truncar las cinco tablas de pruebas. No reutilizar ni cambiar sus nombres para apuntar a la base operativa. La configuración de integración no se lee del .env operativo; se obtiene de propiedades Java o variables de entorno. Crear base y usuario exclusivos:

### SQL de pruebas

```
CREATE USER unireserva_test WITH PASSWORD 'tu_clave_local_de_pruebas';
CREATE DATABASE unireserva_test OWNER unireserva_test;
REVOKE CONNECT ON DATABASE unireserva_test FROM PUBLIC;
```
### PowerShell: variables de prueba

```
$env:UNIRESERVA_TEST_DB_URL = "jdbc:postgresql://localhost:5432/unireserva_test"
$env:UNIRESERVA_TEST_DB_USER = "unireserva_test"
$env:UNIRESERVA_TEST_DB_PASSWORD = "tu_clave_local_de_pruebas"
```
### Bash: variables de prueba

```
export UNIRESERVA_TEST_DB_URL="jdbc:postgresql://localhost:5432/unireserva_test"
export UNIRESERVA_TEST_DB_USER="unireserva_test"
export UNIRESERVA_TEST_DB_PASSWORD="tu_clave_local_de_pruebas"
```
### D.4 Compilar y ejecutar

Desde el directorio raíz, comprobar java -version y mvnw -v. test ejecuta unitarias; package produce el JAR; verify también ejecuta integración. Usar verify con la base exclusiva configurada. En un IDE, seleccionar JDK 21 y com.unireserva.Main con directorio de trabajo raíz.

### Windows (PowerShell)

```
java -version
.\mvnw.cmd -v
.\mvnw.cmd test
.\mvnw.cmd package
.\mvnw.cmd verify
java -jar target\unireserva-0.1.0-SNAPSHOT.jar
```
### Linux/macOS

```
java -version
./mvnw -v
./mvnw test
./mvnw package
./mvnw verify
java -jar target/unireserva-0.1.0-SNAPSHOT.jar
```
### D.5 Datos iniciales

En una base vacía, la aplicación crea el esquema y carga cuatro usuarios ficticios: Ana Admin (administrador), Raul Responsable (responsable), Sofia Solicitante y Lucas Solicitante (solicitantes). Carga cinco recursos: Sala 101, Laboratorio de redes, Proyector 3 y Auditorio principal (disponibles), Portatil 12 (mantenimiento). En una base nueva los IDs suelen ser 1–4 y 1–5 respectivamente; usar los IDs que se imprimen, no asumir que coinciden en otra base. Los datos iniciales solo se insertan cuando el catálogo correspondiente está vacío.

### D.6 Menús

Tabla D1

Opciones numéricas de los menús

| Opción | Principal | Usuarios y recursos | Reservas |
|---|---|---|---|
| 0 | salir | Volver | Volver |
| 1 | usuarios y recursos | Registrar usuario | Crear |
| 2 | reservas y reportes | Asignar rol | Aprobar |
| 3 | cambiar usuario | Consultar usuarios | Rechazar |
| 4 | — | Registrar recurso | Cancelar |
| 5 | — | Modificar recurso | Finalizar |
| 6 | — | Cambiar estado | Consultar reservas |
| 7 | — | Consultar recursos | Filtrar por estado |
| 8 | — | Consultar disponibles | Filtrar por usuario |
| 9 | — | — | Filtrar por recurso |
| 10 | — | — | Historial |
| 11 | — | — | Avisos |
| 12 | — | — | Reportes |

El actor se selecciona por ID, sin contraseña. Se aplican los permisos de §5.1. Introduzca las fechas como aaaa-mm-dd hh:mm. El guion largo indica que el menú no ofrece esa opción.

### D.7 Solución de problemas

Tabla D2

Diagnóstico de fallos de instalación y arranque

| Síntoma | Comprobación y acción |
|---|---|
| Maven usa otra versión de Java | Verificar java -version, JAVA_HOME y PATH. Seleccionar JDK 21. |
| Fallo de conexión o autenticación | Comprobar servidor, host, puerto, usuario y contraseña; revisar ubicación y codificación UTF-8 de .env y prioridad de las variables. El proceso no cambia a memoria. |
| Base inexistente o permisos insuficientes | Crear la base dedicada o corregir la URL. Conceder los permisos necesarios sobre esa base. |
| verify rechaza la configuración | Comprobar nombre y usuario de la base exclusiva unireserva_test. Conservar la protección de la suite. |
| Los identificadores del ensayo difieren | Usar los identificadores impresos o preparar una base nueva de demostración. Conservar los datos operativos. |

## Anexo E. Resultados de pruebas y verificación

Referencia: commit de entrega 40181eb; CI de main 47729793618, job verificar 146336290571, 6 de diciembre de 2026 (hora de Colombia). Se usó Temurin 21 y servicio PostgreSQL 17, bases independientes y ./mvnw -B verify. A continuación se documentan los resultados observados en el registro.

### E.1 Pruebas unitarias

Tabla E1

Pruebas unitarias por clase

| Clase de pruebas | Casos ejecutados |
|---|---|
| DominioTests | 7 |
| ControlAccesoTests | 3 |
| UsuarioServiciosTests | 5 |
| RecursoServiciosTests | 4 |
| ValidadorDisponibilidadTests | 4 |
| ReservaFacadeTests | 10 |
| RegistroHistorialTests | 1 |
| ConsultasReportesTests | 6 |
| MenuConsolaTests | 8 |
| RepositoriosEnMemoriaTests | 2 |
| ReservaRepositoryEnMemoriaTests | 5 |
| ConfiguracionPostgresTests | 1 |
| Total | 56 |

Cero fallos, errores u omisiones.

### E.2 Integración PostgreSQL (PersistenciaPostgresIT)

Tabla E2

Comprobaciones de integración con PostgreSQL

| Prueba | Comportamiento verificado |
|---|---|
| IT-01 | registra entidades, valida fechas y disponibilidad, permisos, conflictos, consecutivas, historial, avisos y reportes. |
| IT-02 | recupera información en un segundo arranque. |
| IT-03 | conserva 4 usuarios y 5 recursos. |
| IT-04 | reserva queda PENDIENTE y no se crean historial ni avisos. |
| IT-05 | rechaza referencias inválidas, solapamientos y borrado referenciado. |
| IT-06 | conserva Sala 101 Renovada y 5 recursos. |
| IT-07 | muestra errores, permite continuar, crear reserva válida y salir. |
| IT-08 | produce PersistenciaException. |

Ocho pruebas ejecutadas en PersistenciaPostgresIT, con cero fallos, errores u omisiones.

### E.3 Extracto del registro de CI

```
[INFO] Tests run: 8, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.058 s -- in com.unireserva.consola.MenuConsolaTests
[INFO] Tests run: 56, Failures: 0, Errors: 0, Skipped: 0
[INFO] Tests run: 8, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 1.949 s -- in com.unireserva.infrastructure.postgresql.PersistenciaPostgresIT
[INFO] Tests run: 8, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
> Hasta luego.
```
### Interpretación

64 pruebas automatizadas en total. Los diez casos de aceptación P01–P10 son requisitos de verificación, no diez pruebas adicionales que se deban sumar a las 64. La CI también inicia el JAR con la base operativa, introduce 0 y verifica Hasta luego. Fuente complementaria: https://github.com/popperbin/unireserva/actions/runs/47729793618. No es una nueva ejecución local realizada al ampliar este informe.

### E.4 Nueva ejecución local del 7/12/2026

Maven clean verify sobre 40181eb: 56 unitarias y 8 integración; 0 fallos, 0 errores, 0 omitidas, BUILD SUCCESS. El XML Failsafe registra haceRollbackDeReservaHistorialYNotificacionCuandoFallaUnObservador (0,354 s). Se conserva la CI anterior como evidencia complementaria. No se suman P01–P10 a las 64 pruebas automatizadas.

Figura E1. Resultado de Maven y prueba de rollback

![Figura E1. Resultado de Maven y prueba de rollback](../evidencia/entrega-final/capturas/adicionales/VERIFY.png)
Nota. Captura del extracto de Maven y Failsafe. Registro completo y XML: https://github.com/popperbin/unireserva/tree/d6e797f001ae4d6cf4a998f4f05f2288681342b7/evidencia/entrega-final/transcripciones.

## Anexo F. Demostración PostgreSQL y evidencia de ejecución

Escenario de aceptación del 7/12/2026: Sala Taller (recurso 6), tres solicitudes de Sofía (usuario 3), intervalos 08:00–10:00, 09:00–11:00 y 10:00–12:00. La ejecución publicada usa la base unireserva_demo y esquema aceptacion_final. Emplear una base aislada nueva, adaptar IDs a los datos reales y no alterar datos operativos. El ensayo previo de Sala 101 se conserva como antecedente, no como fuente de las cifras finales.

### F.1 Secuencia de aceptación (antes del reinicio)

Para reproducir el ensayo, prepare una base de demostración vacía según el anexo D. En esa base, el propietario ejecuta CREATE SCHEMA aceptacion_final y añade ?currentSchema=aceptacion_final,public al final de la URL JDBC. Mantenga la misma configuración durante todo el recorrido. Primero registre a Lina Demo y Sala Taller como administrador. Como solicitante cree A, intente el intervalo invertido, pruebe la aprobación sin permiso y solicite Portátil 12. Como responsable apruebe A. Como solicitante registre B y C. Como responsable intente aprobar B, apruebe C, rechace B y finalice A. Consulte el historial, los avisos y los reportes con los roles indicados en §5.1. Los menús y los identificadores se detallan en D.5–D.6 y los valores esperados en §17.2.

### F.2 Segunda sesión

Iniciar una JVM nueva con la misma base y esquema; seleccionar solicitante 3, menú 2, opciones 6, 10 (reserva 1) y 11. Se recuperaron reserva 1 FINALIZADA, 2 RECHAZADA y 3 APROBADA, historial y avisos. Figura 16.

### F.3 Lectura del ensayo definitivo

Antes de P05, la reserva 1 está pendiente. P08 demuestra que el rol solicitante no puede aprobarla. En P06, la reserva 2 permanece pendiente después del conflicto y la reserva 3 se aprueba al comenzar exactamente cuando termina la primera. En P09 hay dos decisiones distintas: el rechazo explícito de la reserva 2 y la finalización de la 1. Por eso el recuento final incluye una aprobada, una rechazada y una finalizada. Dos aprobaciones y un rechazo producen tres avisos. La cuarta transición, la finalización, solo produce historial.

### F.4 Verificación SQL del ensayo final

Una consulta directa identificó PostgreSQL 17.12, la base unireserva_demo y el esquema aceptacion_final. El catálogo de la base confirmó la extensión btree_gist, cinco tablas y seis claves foráneas con borrado restringido. El resultado final fue de cinco usuarios, seis recursos, tres reservas, cuatro transiciones y tres avisos. La reproducción independiente de la auditoría obtuvo los mismos conteos y estados. Justo después de P04 había una reserva y ninguna con el motivo «Fecha invertida». Las marcas de tiempo dependen de cada ejecución.

Figura F1. Base, esquema, versión y restricción de exclusión

![Figura F1. Base, esquema, versión y restricción de exclusión](figuras/sql-f1-detalle.png)
Nota. Extractos de la captura SQL del ensayo del 7 de diciembre de 2026. La exclusión se aplica a reservas aprobadas del mismo recurso. El intervalo [inicio, fin) permite que una reserva comience cuando termina la anterior.

Figura F2. Claves foráneas, usuarios y recursos

![Figura F2. Claves foráneas, usuarios y recursos](figuras/sql-f2-detalle.png)
Nota. Extractos de la captura SQL-2. La clave fk_reserva_recurso restringe el borrado del recurso referenciado. Las filas 5 y 6 identifican a Lina Demo y a Sala Taller en sus respectivas tablas.

Figura F3. Reservas, historial y avisos persistidos

![Figura F3. Reservas, historial y avisos persistidos](../evidencia/entrega-final/capturas/adicionales/SQL-3.png)
Nota. Captura de consulta JDBC; identifica el actor 2 y los tres avisos.

Reproducción completa: https://github.com/popperbin/unireserva/tree/d6e797f001ae4d6cf4a998f4f05f2288681342b7/evidencia/entrega-final/reproduccion. Transcripciones completas: https://github.com/popperbin/unireserva/tree/d6e797f001ae4d6cf4a998f4f05f2288681342b7/evidencia/entrega-final/transcripciones. El manifiesto registra entradas, horas, resultado esperado y obtenido y hashes SHA-256 de archivos. Las capturas son extractos de consola, no transcripciones completas.

## Anexo G. Matriz de trazabilidad

Relación entre los requisitos obligatorios del enunciado y la implementación final. La evidencia incluye pruebas automatizadas; cuando se indica P01–P10 corresponde a los casos de aceptación de §17.2.

### G.1 Funcionalidades y reglas

Tabla G1

Trazabilidad de los requisitos funcionales

| Enunciado y regla | Implementación | Verificación |
|---|---|---|
| §4.1 / RN-05 | UsuarioComandos, UsuarioConsultas, ControlAcceso | P01, P08, UsuarioServiciosTests y ControlAccesoTests. |
| §4.2 / RN-03 | RecursoComandos y RecursoConsultas | P02, P07 y RecursoServiciosTests. |
| §4.3.1–5 / RN-01–02 | ReservaFacade.crearReserva y Reserva | P03, P04 y DominioTests. |
| §4.3.6 y 9 / RN-06 | ReservaConsultas | ConsultasReportesTests. |
| §4.3.7–8 / RN-05–07 | ReservaFacade y EstadoReserva | P05, P08, ReservaFacadeTests y DominioTests. |
| §4.4 / RN-04 | ValidadorDisponibilidad y exclusión GiST | P06, ValidadorDisponibilidadTests, IT-01 e IT-05. |
| §4.5 / RN-08–09 | PublicadorReserva, RegistroHistorial, NotificadorReserva | P09, RegistroHistorialTests, IT-02 e IT-04. |
| §4.6 / RN-10 | ReporteConsultas | P10, ConsultasReportesTests e IT-01. |
| §5 | cinco entidades y enumeraciones del dominio | figuras 5 y 9, Anexo A. |

### G.2 Arquitectura y entregables

Tabla G2

Trazabilidad de la arquitectura y los entregables

| Enunciado | Decisión, evidencia y ubicación en el informe |
|---|---|
| §7 | POO con records, clases e interfaces, servicios, repositorios, manejo de errores y persistencia; §§7, 10, 14 y anexos B–E. |
| §8 | arquitectura principal, justificación y evolución; §§7–8, ADR 001. |
| §9.1–3 | Repository, DI y CQRS; §10, Anexo C, ADR 002 y 004. |
| §9.4 | Facade y Observer, categorías distintas; §10, figuras 6 y 8, ADR 003. |
| §10 | cuatro atributos de calidad; §11 y Anexo E. |
| §11.1 | tres decisiones de diseño y tres arquitectónicas; §9. |
| §11.2 | C4 de contexto, contenedores, componentes y nivel de código voluntario; §12. |
| §11.3 | cinco vistas 4+1; §13. |
| §11.4 | casos de uso, clases, dos secuencias, ER, componentes y despliegue; §14. |
| §11.5 | cinco ADR (mínimo exigido: tres); §15. |
| §12–13 | arquitectura empresarial, tres indicadores, AS-IS, TO-BE, cuatro brechas y cuatro fases; §16. |
| §16 | diez pruebas obligatorias; §17.2 y Anexo E. |
| §17.1–3 | informe de 18 apartados, código fuente entregado separadamente, evidencias, script SQL y manual; §§1–18 y anexos. §17.4: sustentación con participación de ambos; demostración del Anexo F. La revisión documental no acredita que ya se haya realizado la sustentación. |

### G.3 Correspondencia de evidencias finales

Tabla G3

Correspondencia entre aceptación y figuras

| Caso o comprobación | Figura del informe |
|---|---|
| P01 | 11a |
| P02 | 11b |
| P03 | 12a |
| P04 | 12b |
| P05 | 13a |
| P06 | 13b–13c |
| P07 | 12c |
| P08 | 12d |
| P09 | 14a–14b |
| P10 | 15a–15b |
| Reinicio | 16 |

IT-01 cubre los requisitos de aceptación; IT-02 comprueba el reinicio, IT-04 la reversión e IT-05 la integridad y la exclusión. Véanse los anexos E y F.

## Anexo H. Glosario y referencias técnicas

Términos usados en el informe.

### Glosario

Tabla H1

Términos y abreviaturas utilizados en el informe

| Término | Significado |
|---|---|
| Adaptador | componente que implementa o utiliza ese contrato |
| ADR | registro de decisión arquitectónica |
| API | interfaz de programación |
| AS-IS/TO-BE | proceso actual y objetivo |
| C4 | modelo de cuatro niveles de abstracción |
| CQRS | segregación de responsabilidades de comandos y consultas |
| DI | inyección de dependencias |
| FK/PK | clave foránea/primaria |
| GiST | Generalized Search Tree, método de indexación usado por la exclusión |
| GoF | patrones de diseño de Gamma y colaboradores |
| JAR | archivo Java ejecutable/empaquetado |
| JDBC | Java Database Connectivity |
| JVM | máquina virtual Java |
| ORM | mapeo objeto-relacional |
| Puerto | contrato que delimita una interacción con el núcleo |
| Rollback | reversión de una transacción no confirmada |
| SQL | lenguaje de consultas estructuradas |
| TOGAF ADM | método de desarrollo de arquitectura empresarial |
| UML | lenguaje unificado de modelado |

### Fuentes complementarias

PostgreSQL Global Development Group. (s. f.). PostgreSQL 17 documentation: Range types. https://www.postgresql.org/docs/17/rangetypes.html

PostgreSQL Global Development Group. (s. f.). PostgreSQL 17 documentation: btree_gist. https://www.postgresql.org/docs/17/btree-gist.html

PostgreSQL Global Development Group. (s. f.). PostgreSQL 17 documentation: Transactions. https://www.postgresql.org/docs/17/tutorial-transactions.html

Repositorio técnico de la entrega: https://github.com/popperbin/unireserva/tree/40181eb8efb8f91acbe5555cd20f21c6c408bcb5. Las fuentes externas permiten contrastar los resultados y ampliar teoría; los anexos contienen la información necesaria para comprender el diseño y reproducir el prototipo.
