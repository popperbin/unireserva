# Instrucciones para asistentes de IA

Entrega académica: consultar entrega-final/README.md y evidencia/entrega-final/manifiesto.json para identificar el escenario y el código de referencia.

Proyecto académico de dos estudiantes: deben poder entender y defender cada línea. El enunciado del profesor prevalece.

## Estado

El prototipo de consola incluye usuarios, recursos, reservas y reportes. La sección 7 de `docs/diseno-minimo.md` conserva la planificación original. Las firmas de la sección 3 solo cambian si ambos integrantes lo acuerdan.

## Stack acordado

Java 21, Maven Wrapper, JUnit, consola, arquitectura hexagonal simplificada, persistencia PostgreSQL con JDBC, inyección por constructor, CQRS básico y GitHub Actions. Los adaptadores en memoria se usan en las pruebas unitarias.

Sin frameworks de aplicación, web ni API REST.

## Verificación

`.\mvnw.cmd test` ejecuta las pruebas unitarias. `.\mvnw.cmd verify` también ejecuta las pruebas de integración sobre `unireserva_test`, con las variables descritas en el README.

## Reglas

- `domain` no depende de `application` ni de adaptadores. `application` no depende de adaptadores.
- La consola no accede a repositorios ni contiene reglas, validaciones de negocio o permisos.
- No crear clases, interfaces ni paquetes vacíos o sin necesidad.
- No añadir requisitos ajenos al enunciado ni dependencias sin acuerdo del equipo.
- No inventar resultados: informar comandos ejecutados y su salida real.
- El repositorio es público: sin secretos, datos de servidores ni datos personales.
- No usar infraestructura ni credenciales ajenas a este proyecto.
