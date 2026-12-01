# Instrucciones para asistentes de IA

Proyecto académico de dos estudiantes: deben poder entender y defender cada línea. El enunciado del profesor prevalece.

## Estado

El prototipo de consola está implementado. Los PR #5–#10 se integraron en `main` en `8821e23`. El equipo dispone del JAR verificado y del guion de sustentación. El README contiene la entrada reproducible y la sección 10 de `docs/diseno-minimo.md` guía la lectura del código.

## Stack acordado

Java 21 puro, Maven Wrapper, JUnit, consola, hexagonal simplificada, persistencia simulada con `Map` y `List`, inyección por constructor, CQRS básico, GitHub Actions.

Sin frameworks de aplicación, bases de datos, Docker, web, API REST, servicios externos ni despliegue.

## Verificación

Con JDK 21, ejecutar `.\mvnw.cmd verify`. En el commit integrado se ejecutaron 53 pruebas. Para verificar una integración, registrar el SHA evaluado, los totales de Surefire y el resultado de la demostración del README. Ejecutar `jdeps -verbose:package target/unireserva-0.1.0-SNAPSHOT.jar` y comprobar las reglas siguientes.

## Reglas

- `domain` no depende de `application` ni de adaptadores. `application` no depende de adaptadores.
- Los menús llaman a servicios. Las reglas y los permisos viven en el núcleo. Durante el arranque, `DatosDemo` recibe puertos de repositorio para cargar los datos ficticios.
- No crear clases, interfaces ni paquetes vacíos o sin necesidad.
- No añadir requisitos ajenos al enunciado ni dependencias sin acuerdo del equipo.
- No inventar resultados: informar comandos ejecutados y su salida real.
- El repositorio es público: sin secretos, datos de servidores ni datos personales.
- No usar infraestructura ni credenciales ajenas a este proyecto.
