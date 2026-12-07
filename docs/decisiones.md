# Decisiones de arquitectura

Los cinco registros siguientes documentan decisiones aceptadas. El informe sitúa cada elección en el proceso de reserva y la contrasta con las alternativas y pruebas (§§7–17).

ADR 001 — Arquitectura hexagonal simplificada

Contexto: UniReserva requiere probar las reglas de fechas, permisos y disponibilidad sin depender de la interfaz ni del almacenamiento. El alcance académico exige una aplicación funcional, no una plataforma distribuida.

Decisión: adoptar arquitectura hexagonal simplificada, con domain, application, adaptadores de consola y persistencia, y Main como raíz de composición. Los servicios dependen de puertos; la infraestructura implementa esos contratos.

Alternativas: arquitectura en capas, viable con inversión de dependencias, y Clean Architecture, que también aísla las políticas del negocio. Se elige hexagonal porque los puertos expresan directamente las interacciones requeridas y permiten intercambiar adaptadores sin introducir capas innecesarias.

Consecuencias positivas: lógica independiente de tecnología, pruebas aisladas, sustitución de almacenamiento y posibilidad de añadir otro adaptador de entrada.

Consecuencias negativas: interfaces adicionales, ensamblaje explícito y necesidad de preservar la dirección de las dependencias.

Estado: aceptado el 27/11/2026; implementado y conservado en la entrega. Validación: la migración de memoria a PostgreSQL no modificó los archivos del dominio (comparación 8821e23–40181eb), y las pruebas unitarias ejecutan el núcleo con repositorios alternativos. Véanse §§7–8 y 11.

ADR 002 — Persistencia relacional y Repository

Contexto: la persistencia en memoria permitió implementar y comprobar las reglas sin una base externa, pero perdía usuarios, recursos, reservas, historiales y avisos al terminar el proceso.

Decisión: utilizar PostgreSQL mediante JDBC en la ejecución normal, conservar los repositorios en memoria para pruebas unitarias y añadir el puerto Transaccion. Cuatro adaptadores JDBC utilizan ConexionPostgres; el esquema contiene cinco tablas y se inicializa al arrancar. Main selecciona las implementaciones e inyecta los contratos.

Alternativas: conservar memoria (simple pero volátil), una base embebida (persistente y con menor despliegue, pero distinta del entorno PostgreSQL elegido), u ORM como Hibernate (abstrae el mapeo, a cambio de dependencias y configuración adicionales). JDBC permite controlar SQL, restricciones y transacciones explícitamente, con un costo de implementación proporcionado al prototipo.

Consecuencias positivas: durabilidad, integridad mediante PK/FK/CHECK/UNIQUE, exclusión de reservas aprobadas solapadas, rollback y mantenimiento del dominio sin cambios.

Consecuencias negativas: servidor PostgreSQL, configuración de acceso, extensión btree_gist, mantenimiento del esquema y consultas/mapeo manuales. No se garantiza toda transición concurrente sobre una misma reserva.

Estado: aceptado e implementado. La migración añadió los adaptadores y el esquema (PR #11); la configuración .env y el diagnóstico de fallos de conexión se integraron después (PR #14). Validación: 56 unitarias, 8 integración y demostración de recuperación de datos tras reiniciar. Véanse §§7, 14 y 17, y anexos A–F.

ADR 003 — Observer y Facade

Contexto: aprobar, rechazar, cancelar y finalizar reservas implica coordinar permisos, estado, persistencia y reacciones posteriores. Los menús no deben repetir esa lógica. El enunciado exige dos GoF de categorías diferentes.

Decisión: Facade estructural para comandos de reserva y Observer de comportamiento para reaccionar ante cambios. ReservaFacade delega validación, persistencia y publicación; PublicadorReserva recibe RegistroHistorial obligatoriamente y admite ObservadorReserva mediante suscripción. NotificadorReserva se suscribe al iniciar la aplicación. El historial y el aviso se escriben síncronamente dentro de la unidad transaccional.

Alternativas: llamadas directas a historial y avisos desde cada comando (duplicación y mayor acoplamiento), una fachada general para todo el sistema (riesgo de responsabilidades excesivas), o Adapter como GoF adicional sin integración externa que lo justifique. Se priorizan dos patrones aplicados a problemas reales.

Consecuencias positivas: interfaz de comandos sencilla, coordinación centralizada, reacciones separadas y trazabilidad consistente. Añadir un observador no exige modificar cada transición.

Consecuencias negativas: una publicación omitida rompería el historial; un observador fallido afecta la transacción; una fachada creciente podría concentrar responsabilidades excesivas. Se mitigan con una fachada limitada, historial obligatorio y pruebas de servicios, consola y rollback.

Estado: aceptado e implementado. Validación: P05–P09, ReservaFacadeTests, RegistroHistorialTests y la prueba de integración IT-04. Véanse §10, figuras 6 y 8 y Anexo C.

ADR 004 — Separación entre comandos y consultas

Contexto: los roles escriben solicitudes o decisiones y consultan estados, historial y reportes con necesidades distintas. Decisión: CQRS básico mediante clases de comandos y consultas separadas, con los mismos puertos y PostgreSQL. Alternativas: servicio CRUD único; CQRS avanzado con almacenes separados, mensajería y proyecciones. Justificación: la separación es suficiente para el alcance y evita una infraestructura distribuida. Consecuencias positivas: claridad de responsabilidades, permisos y pruebas específicas; negativas: más clases, consultas que calculan resultados al invocarse y ausencia de escalado independiente de lectura. Estado: aceptado e implementado. Evidencia: ReservaFacade, ReservaConsultas y ReporteConsultas; P10 y ConsultasReportesTests.

ADR 005 — Prevención de conflictos de reservas

Contexto: dos solicitudes del mismo recurso pueden coincidir; los turnos consecutivos deben ser válidos y un bloqueo no equivale a un rechazo. Decisión: utilizar intervalos [inicio, fin), comprobar recurso disponible y reservas aprobadas en ValidadorDisponibilidad al aprobar, y reforzar con una exclusión GiST parcial en PostgreSQL. Alternativas: comprobación solo en Java, restricción única sobre recurso y fecha (insuficiente para intervalos), bloqueo general o serialización de todas las operaciones. Consecuencias positivas: mensaje comprensible, turnos contiguos y garantía relacional de no solapamiento aprobado; negativas: dependencia de btree_gist y mantenimiento del esquema, costo de validación y concurrencia de cambios sobre una misma fila aún no garantizada. Estado: aceptado e implementado. Evidencia P06, consecutivas, y prueba de integridad de PersistenciaPostgresIT; el esquema completo se incluye en Anexo B.
