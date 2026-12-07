# Reproducción en PowerShell
Usar la raíz de un checkout de 40181eb y Java 21. Seguir el README del proyecto para preparar PostgreSQL con btree_gist. Usar una instancia de demostración nueva, con base unireserva_demo y rol propietario. Crear también la base y rol exclusivos unireserva_test. Configurar UNIRESERVA_DB_* y UNIRESERVA_TEST_DB_* en la terminal con credenciales locales.

Ejecutar `.\mvnw.cmd clean verify`. En la base nueva crear el esquema con `CREATE SCHEMA aceptacion_final` y usar en la URL JDBC de la demostración `?currentSchema=aceptacion_final,public`. El ensayo empieza con las tablas vacías. Cada ejecución del JAR inicializa el esquema de forma idempotente.

```powershell
$r = 'evidencia/entrega-final/reproduccion'
foreach ($caso in 'P01','P02','P03','P04','P08','P07','P05','P06A','P06B','P09A','P09B','P10','REINICIO') {
    Get-Content "$r/$caso.txt" | java -jar target/unireserva-0.1.0-SNAPSHOT.jar
}
```

Para P04, inmediatamente después del intento consultar `select count(*) from reserva` y repetir el conteo con `where motivo='Fecha invertida'`. Se obtienen 1 y 0. Al terminar, ejecutar consultas.sql con el mismo esquema activo. También puede usarse `java -cp RUTA_AL_DRIVER_POSTGRESQL.jar reproduccion/Consulta.java reproduccion/consultas.sql` desde evidencia/entrega-final, con las mismas variables de conexión. Las marcas de tiempo cambian entre ensayos.
