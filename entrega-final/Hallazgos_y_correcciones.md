# Auditoría académica de UniReserva

7 de diciembre de 2026 · UNI-DOC-004

## Dictamen

**APTO CON OBSERVACIONES.** El PDF permite seguir el problema, las decisiones y el resultado sin acceso al repositorio. La numeración visible de páginas y la columna de páginas del índice se incorporaron al PDF exportado. El DOCX usa un campo de página de Word. Google Docs conserva su índice enlazado y puede producir una paginación diferente en una nueva exportación. Se conservaron los identificadores históricos de figuras (3A, 11a–15b, E1 y F1–F3) para que cada captura pueda rastrearse desde informe, presentación, guía y matriz.

## Fuentes y alcance

Se contrastó el original «Proyecto final arquitectura de software empresarial.docx» con la transcripción numerada empleada en Cumplimiento.csv. El informe de Google Docs leído al inicio se identificaba como revisión 1.4. El estado inicial de main era b767991. Los materiales históricos consultados sirven para explicar la evolución. La versión histórica identificada inequívocamente como v1.3 de ambos originales no pudo aislarse conjuntamente en el historial consultado. El juicio sobre el producto entregado se apoya en los originales vigentes, el código funcional, las pruebas y el ensayo definitivo.

## Hallazgos y correcciones

| Ubicación | Hallazgo | Cambio y comprobación |
|---|---|---|
| Portada e introducción | Faltaba el docente y los primeros párrafos presuponían conocimiento de números de integración. | Se incorporó el nombre confirmado por el usuario, se centró la portada y se explicaron el problema, la evolución de memoria a PostgreSQL y el resultado de Sala Taller. |
| Objetivos y alcance | El objetivo técnico encadenaba siglas. La modificación de un recurso solo mencionaba dos campos editables. | Se organizaron cuatro objetivos y se contrastó modificarRecurso: permite cambiar nombre, tipo, descripción y ubicación conservando el estado. |
| Reglas | Los códigos RN resumían obligaciones sin mostrar qué decisión cambia los datos. | Se explicó cada regla con su condición, finalidad, validación y evidencia. P06 separa bloqueo, estado pendiente y rechazo posterior. |
| Arquitectura y decisiones | El orden real de las llamadas podía confundirse con la dependencia hacia la base. El apartado 9 repetía las seis decisiones. | Se definieron puerto, adaptador, unidad de ejecución y composición. Se distinguieron seis elecciones resumidas de cinco ADR y se retiró la segunda enumeración redundante. |
| Patrones y calidad | Nombres de clases y abreviaturas sustituían explicaciones. | Se explicó quién solicita, guarda, publica y registra; se justificó compartir el almacenamiento en CQRS. Se aclaró que el control por rol depende de una identidad simulada. |
| Modelos | La figura 6 superponía cajas. Las figuras de casos de uso, clases, secuencia y datos tenían notas insuficientes. | Se reconstruyó la figura 6, se incorporó el historial obligatorio y se explicó cómo seguir cada relación. Se ajustó la lámina hexagonal para evitar una relación ambigua entre infraestructura y dominio. |
| Modelo empresarial | Se mezclaban resultado operativo y beneficio esperado. | Se relacionó el método ADM con el escenario. Se distinguieron las dos horas finalizadas de una medición de ocupación real y se identificaron tres métricas propuestas. |
| Evidencia | El texto atribuía transcripciones íntegras al anexo F. El anexo reproducía extensamente el ensayo histórico. | Se reconstruyó F con la secuencia de Sala Taller, el orden de las decisiones y el contraste SQL. Se identificaron los archivos íntegros como fuentes complementarias. |
| Presentación y guía | La portada y apertura usaban Sala 101. La guía incluía un recorrido anterior en memoria y el archivo de incorporación remitía a un checkout sin las entradas. | Se alinearon la portada, el conflicto, las notas y el guion con Sala Taller. Se retiró de la guía vigente la demostración obsoleta y se indicó desde qué entrega ejecutar las entradas. |
| Repositorio e índice | El informe Markdown era un enlace. La copia de lectura carecía de número de página visible en el encabezado. | Se publicaron cuerpo, diagramas y anexos en Markdown, el esquema SQL y un índice PDF con destinos internos y números de página. |

## Resultados reproducidos

Se utilizó una instancia local nueva de PostgreSQL vinculada a la interfaz de bucle local y un JDK 21. Maven Wrapper ejecutó verify sobre el mismo código funcional. Pasaron 56 pruebas unitarias y ocho de integración, con cero fallos, errores y omisiones. La suite incluyó rollback ante un fallo del observador y violaciones de integridad relacional. El servidor de auditoría se detuvo al concluir.

Los bloques P01–P10 y REINICIO se ejecutaron en otra instancia aislada. Todas las cadenas esperadas del manifiesto aparecieron en sus salidas. Inmediatamente después de P04, la tabla contenía una reserva y cero con el motivo inválido. Al cerrar el ensayo, SQL devolvió cinco usuarios, seis recursos, tres reservas, cuatro transiciones y tres avisos. A quedó finalizada, B rechazada y C aprobada. Los cuatro reportes mostraron, entre otros resultados, dos horas finalizadas y tres solicitudes de Sala Taller. Las cifras de aceptación son independientes de las 64 automatizadas.

## Verificación documental y visual

Se revisaron las 69 páginas renderizadas del informe, las 25 diapositivas y las nueve páginas de la guía. El informe incluye 11 diagramas y 18 capturas. El índice contiene 18 destinos internos de apartados y referencias. Se verificó la numeración de las 69 páginas, márgenes de una pulgada, papel carta, ausencia de páginas involuntariamente vacías y ausencia de bloques de texto fuera del papel. Las 25 diapositivas del PPTX contienen notas. El SQL del anexo B coincide con el esquema funcional al normalizar espacios. La hoja de autosuficiencia contiene 32 preguntas con respuesta y ubicación. La matriz por apartado registra los diez criterios solicitados.

Para los fundamentos se contrastaron las guías oficiales de APA Style sobre formato, figuras y referencias, el catálogo C4, la documentación de Fowler sobre Repository, inyección y CQRS, la ficha editorial de Gamma y colaboradores, el registro bibliográfico de Kruchten y la especificación de UML. La guía distingue la evidencia de implementación de las fuentes teóricas. Las capturas se conservaron como registros fechados del ensayo original. Los tiempos de la reproducción posterior son propios de esa ejecución.

## Límites

La preparación de las notas y el guion permite evaluar la cobertura de la sustentación. La participación y el dominio individual deberán observarse durante la exposición. Los ensayos comprueban el comportamiento del prototipo en las condiciones descritas. La adopción institucional, el rendimiento bajo carga, la autenticación y la concurrencia general no formaron parte de las mediciones.

## Segunda revisión de la presentación técnica

La exportación revisada tiene 84 páginas, 33 tablas y 29 figuras. Los diez casos de uso ya tenían fichas tabulares. Se incorporaron 23 tablas para consultar permisos, transiciones, paquetes, alternativas arquitectónicas, escenarios de calidad, indicadores, brechas, hoja de ruta, pruebas de aceptación, diccionario de datos, operación, resultados de pruebas, trazabilidad y glosario. Los objetivos específicos se enumeraron y se separaron los campos de las decisiones ADR 004 y 005. Se conservaron los 18 destinos del índice.

## Revisión del material gráfico

El informe incorpora el ciclo de vida de la reserva junto a la tabla 12 y la comparación horaria de Sala Taller en el escenario 4+1. La figura 4 organiza los casos de uso principales por actor. Las figuras F1 y F2 amplían filas seleccionadas de las capturas SQL originales. La transcripción íntegra y las capturas originales se conservan en la evidencia del ensayo. La exportación tiene 85 páginas, 31 figuras y 33 tablas.
