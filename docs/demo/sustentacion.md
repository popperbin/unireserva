# Sustentación de UniReserva

Mateo presenta el problema, los modelos y los casos de aceptación. Nicolain explica JDBC, transacciones y reportes. En la demostración, Mateo introduce las solicitudes y Nicolain toma la decisión como responsable. Al pasar la palabra, indiquen qué dato comprobará el siguiente expositor.

### 1. UniReserva

Mateo · 0–4 min

Qué señalar
Abre con el caso de Sala 101. El orden de la exposición es problema, diseño y evidencia.

Qué decir
UniReserva centraliza las solicitudes de recursos universitarios, aplica reglas antes de aprobarlas y conserva las decisiones tras reiniciar. Es un prototipo Java 21 de consola con PostgreSQL por JDBC.

Para defenderlo
El informe final v1.4 identifica main 40181eb como entrega. 8821e23 es el antecedente con memoria.

Pase
Pasemos al problema concreto que queremos resolver.

### 2. Dos grupos solicitan la misma sala

Mateo · 0–4 min

Qué señalar
Señala las dos barras y el cruce de 09:00 a 10:00.

Qué decir
La clase pide de 08:00 a 10:00 y la tutoría, de 09:00 a 11:00. Las dos pueden registrarse pendientes. Una vez aprobada la primera, el sistema bloquea aprobar la segunda en esa sala.

Para defenderlo
Es un escenario ficticio. La regla RN-04 se aplica a intervalos aprobados del mismo recurso. La aplicación informa el conflicto y PostgreSQL lo protege al escribir.

Pase
Ahora veamos quién puede tomar esa decisión.

### 3. ¿Quién puede hacer qué en UniReserva?

Mateo · 0–4 min

Qué señalar
Sigue una relación por actor. Comienza por administrador, solicitante y responsable.

Qué decir
El administrador mantiene usuarios y recursos. El solicitante crea y gestiona sus propias reservas. El responsable aprueba, rechaza o finaliza. En P08, el solicitante 3 intenta aprobar y la reserva queda pendiente.

Para defenderlo
Seleccionar por ID simula la identidad. ControlAcceso verifica que el usuario exista, esté activo y tenga permiso. Los tres consultan disponibilidad. El solicitante ve su historial y avisos. Administrador y responsable consultan reservas y reportes según sus permisos.

Pase
Los permisos y la disponibilidad determinan qué transiciones se pueden ejecutar.

### 4. Cómo cambia el estado de una reserva

Mateo · 0–4 min

Qué señalar
Lee cada fila de izquierda a derecha y termina con el ejemplo de intervalos consecutivos.

Qué decir
Una solicitud válida empieza PENDIENTE. Puede aprobarse, rechazarse o cancelarse. Si ya está APROBADA, puede finalizarse o cancelarse. Si se bloquea una aprobación, conserva su estado. El rechazo es otra operación.

Para defenderlo
FINALIZADA, RECHAZADA y CANCELADA son terminales. La franja [inicio, fin) excluye el extremo final. Hay cruce si inicio A < fin B y fin A > inicio B. 08:00–10:00 y 10:00–11:00 son consecutivas y se admiten.

Pase
Veamos el sistema que hace cumplir esas reglas.

### 5. C4 de afuera hacia adentro

Mateo · Bloque 0–4 min

Explicar los cuatro niveles C4: contexto (tres actores), contenedores (JAR y PostgreSQL), componentes (menús, fachada, puertos, adaptadores) y código (clases e interfaces que implementan el componente de reservas). El cuarto nivel amplía ReservaFacade y sus dependencias; se documenta en la figura 3A y se retoma en la diapositiva 10. El nivel 4 es opcional en C4, pero lo incorporamos explícitamente para facilitar la sustentación. No confundir contenedor C4 con Docker. Pase: Nicolain, muestra cómo se ensamblan el JAR y la base de datos.

### 6. Las reglas de reserva viven en el núcleo

Nicolain · 4–8 min

Qué señalar
Señala primero consola, núcleo y JDBC. Luego ubica Main y el cambio de memoria a PostgreSQL.

Qué decir
El dominio conserva las reglas. La aplicación define servicios y puertos. Main ensambla el menú y los repositorios JDBC para ejecutar el JAR, o adaptadores en memoria para pruebas.

Para defenderlo
Main.armarPostgres crea conexión, esquema, repositorios y TransaccionPostgres. Main.armarCon recibe los puertos. PR #11 integró JDBC y ensayo histórico del PR #14 ajustó la configuración operativa con .env.

Pase
Ese ensamblaje también se puede explicar con las vistas del modelo 4+1.

### 7. Una aprobación, cuatro vistas

Nicolain · 4–8 min

Qué señalar
Lee el escenario +1 y recorre las cuatro filas. En la física, sigue el enlace JDBC/TCP.

Qué decir
El escenario de Sala Taller conecta la lógica del dominio, la organización del código, la transacción durante la ejecución y el despliegue del JAR con PostgreSQL.

Para defenderlo
Código: domain, application, consola e infrastructure. Maven prueba y empaqueta. La consola es secuencial. La figura 10 ubica la JVM y PostgreSQL 15+ con btree_gist. .env configura la conexión operativa. La integración usa base y credenciales separadas con UNIRESERVA_TEST_DB_*.

Pase
Una vez ubicada la base, sigamos las relaciones que conserva.

### 8. Cómo queda registrada una decisión

Nicolain · 4–8 min

Qué señalar
Empieza en reserva, sigue las cardinalidades y lee las dos FK a usuario de la derecha.

Qué decir
Cada reserva tiene un solicitante y un recurso. Una reserva puede tener varios registros de historial y varios avisos. El historial conserva quién actuó, incluso si el solicitante cancela. La notificación identifica a su destinatario.

Para defenderlo
Las PK usan IDENTITY. Las FK con RESTRICT protegen referencias. CHECK valida fechas y estados. El correo es único. GiST compara rangos de reservas APROBADAS del mismo recurso. Los filtros se apoyan en índices.

Pase
Esto explica por qué elegimos PostgreSQL y qué costo asumimos.

### 9. Decisiones de arquitectura (1 de 2)

Nicolain · Explica los ADR 001–003: hexagonal, persistencia JDBC y patrones. La migración a PostgreSQL conservó el dominio; la composición Main intercambia los adaptadores. El costo es configurar PostgreSQL, btree_gist y mantener los contratos. Facade coordina y Observer separa historial y avisos dentro de una transacción. La siguiente lámina completa ADR 004 y 005.

### 10. Decisiones de arquitectura (2 de 2)

Mateo · ADR 004: separamos comandos y consultas en clases distintas, con repositorios compartidos, sin bus ni dos bases. ADR 005: Java valida disponibilidad y el esquema PostgreSQL aplica una restricción de exclusión GiST sobre intervalos semiabiertos de reservas aprobadas del mismo recurso. Por eso admite turnos consecutivos. El sistema no resuelve toda la concurrencia sobre una misma reserva ni autentica identidades reales.

### 11. Del dominio a los contratos Java

Mateo · Bloque 8–12 min

Esta lámina retoma el nivel 4 del modelo C4 y los diagramas UML. En el dominio, Reserva es un record y cambiarA(EstadoReserva) valida la transición. En application, ReservaFacade.aprobarReserva(long actorId, long reservaId) coordina ControlAcceso.exigir(...), ValidadorDisponibilidad.exigirRecursoDisponible(...) y exigirSinConflicto(...), guarda mediante ReservaRepository.guardar(Reserva) y publica CambioEstado. Transaccion.ejecutar(...) delimita la unidad de trabajo. ReservaRepositoryPostgres y TransaccionPostgres implementan los puertos. Figura 3A del informe, código comprobado en main 40181eb. Las figuras 5 y 6 muestran el detalle UML complementario. Pase: los diagramas de secuencia muestran cómo colaboran en el tiempo.

### 12. Cómo leer la creación de una reserva

Mateo · 8–12 min

Qué señalar
Lee de arriba abajo y sigue las flechas hasta el retorno del ID.

Qué decir
El solicitante entrega recurso, fechas y motivo. MenuReservas invoca crearReserva. La fachada ejecuta una transacción, verifica rol, disponibilidad e intervalo y persiste PENDIENTE. JDBC obtiene el ID y confirma.

Para defenderlo
La transacción abre una conexión sin autocommit. La creación inicial no publica CambioEstado. Si falla la unidad de trabajo, se revierte. La flecha discontinua representa el retorno al actor.

Pase
Crear inserta una solicitud. Aprobar modifica una existente y publica un evento.

### 13. Cómo leer la aprobación de una reserva

Mateo y Nicolain · 8–12 y 12–15 min

Qué señalar
Mateo sigue hasta guardar APROBADA. Nicolain retoma desde CambioEstado y señala los dos desenlaces.

Qué decir
La fachada verifica rol, reserva, disponibilidad, cruce y transición. Al guardar, GiST protege el intervalo. Observer ejecuta RegistroHistorial antes que NotificadorReserva. Estado, historial y aviso se confirman juntos.

Para defenderlo
Conflicto o rol inválido: se aborta y la reserva conserva el estado anterior. Si un observador falla después de guardar y propaga el error, la integración comprueba que se revierten las tres escrituras. La misma conexión JDBC abarca todos los efectos.

Pase
Mateo continúa con comandos y consultas. Nicolain puede volver a esta lámina al defender rollback.

### 14. Lectura y escritura comparten repositorios

Mateo · 8–12 min

Qué señalar
Señala Comandos a la izquierda, Consultas en el centro y el repositorio compartido.

Qué decir
ReservaFacade cambia el estado. ReporteConsultas obtiene resultados de los mismos datos. En CQRS básico, cada operación tiene su clase y ambos lados comparten los repositorios.

Para defenderlo
UsuarioRepository, RecursoRepository, ReservaRepository y NotificacionRepository encapsulan persistencia. JDBC usa SQL parametrizado. Main inyecta sus implementaciones por constructor. No hay bus o base de lectura aparte.

Pase
Ahora relacionemos estas decisiones con resultados que se pueden comprobar.

### 15. Cómo comprobamos las decisiones de diseño

Mateo y Nicolain · 8–12 y 12–15 min

Qué señalar
Mateo presenta P08 y P09. Nicolain toma migración y pruebas de integración.

Qué decir
P08 verifica que un solicitante no puede aprobar. P09 identifica actor, fecha y transición. La migración de memoria a JDBC demuestra mantenibilidad. La integración PostgreSQL comprueba rollback, integridad y persistencia.

Para defenderlo
Para trazabilidad, muestra el historial y la recuperación de la figura 16. La versión en memoria es antecedente. El análisis jdeps corresponde a v1.0. Las pruebas unitarias dependen de puertos y las de integración usan una base separada.

Pase
Nicolain enlaza las mejoras del sistema con el proceso que plantea TOGAF.

### 16. Del trámite disperso al proceso objetivo

Nicolain · 12–15 min

Qué señalar
Señala AS-IS, TO-BE y las cuatro brechas. Cierra en el bloque de fases.

Qué decir
El escenario pasa de mensajes y hojas de cálculo a un registro común. La solución da respuesta a registro, conflictos, trazabilidad y gestión. Las fases de memoria y PostgreSQL están completas. Autenticación, integraciones y escalabilidad quedan propuestas.

Para defenderlo
Tiempo de aprobación: promedio de minutos desde creación hasta primera aprobación, con reserva e historial. Solicitudes atendidas: reservas distintas aprobadas o rechazadas en la sesión, con historial. Disponibilidad: recursos disponibles sobre los registrados por cien. Sin aprobaciones o recursos, el indicador correspondiente no aplica. Son propuestas de seguimiento.

Pase
Mostremos el mismo caso en la consola y comprobemos qué se conserva.

### 17. ¿Qué pasa al intentar la segunda aprobación?

Mateo y Nicolain · Usar la base aislada y los datos del ensayo final del 7/12: Sala Taller, recurso 6; tres solicitudes de Sofía, 08–10, 09–11 y 10–12. Aprobar la primera, bloquear la segunda, aprobar la consecutiva, rechazar la segunda y finalizar la primera; consultar historial, avisos y reportes; cerrar y reiniciar. Si se reproduce en base distinta, usar IDs reales. El caso inicial de Sala 101 de la diapositiva 2 es ilustrativo.

### 18. El conflicto se bloquea; el turno contiguo se aprueba

Nicolain · Captura P06B del JAR 40181eb. Se deniega la reserva 2 porque cruza la primera; la tercera comienza a las 10:00, justo al finalizar la primera, y se aprueba. El bloqueo no es un rechazo formal.

### 19. Los datos permanecen después del reinicio

Mateo · Se cerró y arrancó el JAR en una JVM nueva. PostgreSQL devolvió las tres reservas: 1 FINALIZADA, 2 RECHAZADA, 3 APROBADA; recuperó historial y avisos. Figura 16.

### 20. Los cuatro reportes usan datos persistidos

Nicolain · Capturas P10: los cuatro reportes se calculan sobre los registros del ensayo de Sala Taller. Una aprobada, una rechazada, una finalizada. Sofía tiene tres solicitudes; Sala Taller acumula 2 h de reservas finalizadas y tres solicitudes. No es ocupación física.

### 21. Resultados automatizados y de aceptación

Mateo · 56 unitarias y 8 integración, 64/64; aparte, diez casos de aceptación de consola, 10/10. La ejecución local del 7 de diciembre con Java 21 y PostgreSQL 17.12 reproduce el código 40181eb. CI previa también exitosa. IT-04 acredita rollback.

### 22. Aceptación en PostgreSQL: P01–P05

Mateo · Los cinco casos se ejecutaron en consola el 7/12: Lina Demo, Sala Taller, reserva pendiente, fechas invertidas rechazadas sin escritura, aprobación por responsable. Figuras 11a–13a.

### 23. Aceptación en PostgreSQL: P06–P10

Nicolain · P06 bloquea solapamiento y acepta consecutiva; P07 Portátil 12 mantenimiento; P08 solicitante no puede aprobar; P09 historial y avisos; P10 cuatro reportes. Las cifras corresponden exclusivamente a Sala Taller, tres solicitudes, no al ensayo histórico Sala 101.

### 24. Una sala, una aprobación

Ambos · 15–20 min

Qué señalar
Retoma Sala Taller y nombra las dos limitaciones relevantes para operación institucional.

Qué decir
El prototipo evita aprobar intervalos solapados del mismo recurso, deja trazabilidad y recupera las decisiones después de reiniciar. La migración a JDBC conservó las reglas del dominio.

Para defenderlo
La identidad se simula por ID. Una operación institucional requiere autenticación y control de cambios concurrentes sobre una misma reserva. Los indicadores TOGAF son propuestos y los cuatro reportes sí se ejecutan.

Pase
Si preguntan, vuelve a la lámina que muestra la regla, la decisión o la prueba correspondiente.

### 25. Referencias esenciales

Ambos · 0:20. Relacionar cada fuente con una decisión del proyecto. Abrir la bibliografía del informe si el profesor solicita el detalle.

## Demostración y contingencia

Usar las entradas ordenadas de [la reproducción](../../evidencia/entrega-final/reproduccion/instrucciones.md). En Sala Taller, A ocupa 08–10, B solicita 09–11 y C solicita 10–12. B sigue pendiente hasta el rechazo explícito. Finalizar A y reiniciar el JAR para mostrar estados, historial y avisos. Si falla PostgreSQL, anunciar la interrupción y presentar las capturas 13c, 15 y 16 como evidencia del ensayo del 7 de diciembre.


## Preguntas de ensayo


| Pregunta | Respuesta que se puede mostrar en el código |
|---|---|
| ¿Qué se cambió al migrar a PostgreSQL? | Main conecta repositorios JDBC y una transacción. Comparen el paquete domain entre 8821e23 y ea14710. Los estados y el cálculo del solapamiento siguen en las mismas clases. |
| ¿Cómo se relacionan Repository e inyección de dependencias? | ReservaFacade recibe el puerto ReservaRepository por constructor. Main elige la implementación. La prueba unitaria puede entregar un repositorio en memoria. |
| ¿Por qué hablamos de CQRS básico? | ReservaFacade cambia una reserva y ReporteConsultas lee los datos para calcular resultados. Comparten almacenamiento y tienen responsabilidades distintas. |
| ¿Qué aportan Facade y Observer al aprobar? | El menú invoca una operación. La fachada comprueba permisos y disponibilidad, guarda y publica el cambio. RegistroHistorial y NotificadorReserva reaccionan al mismo evento. |
| ¿Qué pasa si falla un observador? | La transacción JDBC se revierte. En PersistenciaPostgresIT se comprueba el estado de la reserva y de sus registros asociados tras el fallo. |
| ¿Qué impide guardar datos incoherentes? | Las claves foráneas vinculan usuarios, recursos y reservas. Una exclusión GiST impide intervalos aprobados superpuestos para un recurso. El extremo final abierto permite turnos consecutivos. |
| ¿Qué limitación importa al desplegar? | La consola simula identidad mediante un ID. La autenticación y el control general de transiciones concurrentes sobre una misma reserva requieren trabajo adicional. |
