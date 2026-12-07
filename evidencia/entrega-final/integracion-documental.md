# Integración con el informe 1.2

## Figuras y texto para §17.2, §17.4 y §17.5

Cada fila proporciona el pie propuesto. Nota común: ejecución del JAR 40181eb, 7 de diciembre de 2026, PostgreSQL 17.12. Las imágenes muestran la entrada y un extracto de stdout en una ventana real de consola. Los archivos TXT conservan los menús completos. Insertar cada subfigura al ancho de la caja de texto.

| Figura | Caso y pie | Regla | Capturas |
|---|---|---|---|
| 11a | P01. Registro de Lina Demo como solicitante y consulta del usuario 5. | RN-01, alta de usuarios | [P01-registro-usuario.png](capturas/P01-registro-usuario.png) |
| 11b | P02. Registro y consulta de Sala Taller, recurso 6 disponible en el bloque D. | RN-01, alta de recursos | [P02-registro-recurso.png](capturas/P02-registro-recurso.png) |
| 12a | P03. Solicitud válida de Sofía para Sala Taller, de 08:00 a 10:00. La reserva 1 quedó pendiente. | RN-01, RN-02 | [P03-reserva-valida.png](capturas/P03-reserva-valida.png) |
| 12b | P04. La consola rechazó el intervalo 10:00–08:00. PostgreSQL conservó una reserva y cero filas con el motivo del intento. | RN-02 | [P04-intervalo-invalido.png](capturas/P04-intervalo-invalido.png) |
| 12d | P08. El solicitante 3 intentó aprobar su reserva. El acceso fue denegado y la consulta posterior mostró el estado pendiente. | RN-05, RN-08 | [P08-autorizacion.png](capturas/P08-autorizacion.png) |
| 12c | P07. El recurso 5 estaba en mantenimiento y la aplicación denegó la solicitud antes de crearla. | RN-03 | [P07-mantenimiento.png](capturas/P07-mantenimiento.png) |
| 13a | P05. El responsable 2 aprobó la reserva 1. La consulta devolvió el estado aprobado. | RN-05 | [P05-aprobacion.png](capturas/P05-aprobacion.png) |
| 13b | P06A. Se crearon las solicitudes 2 (09:00–11:00) y 3 (10:00–12:00) para el mismo recurso. | RN-04 | [P06A-solicitudes.png](capturas/P06A-solicitudes.png) |
| 13c | P06B. La aprobación de la solicitud 2 quedó bloqueada y pendiente. La solicitud 3 comenzó al terminar la primera y fue aprobada. | RN-04, RN-08 | [P06B-conflicto.png](capturas/P06B-conflicto.png) |
| 14a | P09A. El historial de la reserva 1 identifica al usuario 2 y fecha ambas transiciones, de pendiente a aprobada y luego a finalizada. | RN-08 | [P09A-historial.png](capturas/P09A-historial.png) |
| 14b | P09B. La solicitante recuperó tres avisos, dos de aprobación y uno de rechazo. | RN-09 | [P09B-avisos.png](capturas/P09B-avisos.png) |
| 15a–b | P10. El reporte muestra una aprobada, una rechazada y una finalizada. Sofía hizo tres solicitudes. Sala Taller acumuló dos horas finalizadas y tres solicitudes. | RN-10 | [P10-reportes-2.png](capturas/P10-reportes-2.png), [P10-reportes.png](capturas/P10-reportes.png) |
| 16 | REINICIO. Una nueva JVM recuperó tres reservas, las transiciones de la primera y los avisos de la solicitante. | RN-08, RN-09, persistencia | [REINICIO-persistencia.png](capturas/adicionales/REINICIO-persistencia.png) |

## Relevo por sección

- §17.1 y anexo E. Registrar JDK 21, PostgreSQL 17.12, 56 pruebas unitarias y 8 de integración, cero fallos, errores u omisiones. El XML de Failsafe identifica la prueba de reversión ante un fallo del observador.
- §17.3 y anexo F. Enlazar las dos sesiones, los resultados SQL y el manifiesto. La consulta recuperó cinco tablas, seis claves foráneas, la exclusión GiST y los datos del ensayo.
- §17.6 y anexo G. Vincular cada fila anterior a su PNG, entrada y transcripción. La prueba de integración común es PersistenciaPostgresIT.cumpleLosDiezCasosObligatoriosEnPostgreSQL. Para persistencia usar conservaDatosEntreReiniciosDeLaAplicacion, para integridad exigeIntegridadReferencialYExclusionDeSolapamientosEnBaseDeDatos y para rollback haceRollbackDeReservaHistorialYNotificacionCuandoFallaUnObservador.
- Diapositivas de aceptación, reportes y reinicio. Mantener 64 pruebas automatizadas y diez casos de consola. Sustituir el escenario anterior de dos solicitudes en Sala 101 por tres en Sala Taller. La tercera permite comprobar el intervalo consecutivo. Mostrar las figuras 13c, 15 y 16.
