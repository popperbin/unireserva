# Demostración de Sala Taller

Ejecute el recorrido desde la raíz de la entrega documental que contiene el código y los archivos de entrada. El commit funcional 40181eb precede al paquete de evidencia d6e797f. Un checkout aislado del primero carece de esos archivos. El anexo D del [informe](../informe-final.md) explica la preparación de PostgreSQL, el JDK 21 y los menús.

1. Prepare una base de demostración nueva y una base exclusiva de integración. En la de demostración, cree el esquema aceptacion_final y configure la URL JDBC con `?currentSchema=aceptacion_final,public`.
2. Configure las variables descritas en el [README](../../README.md) y ejecute `.\mvnw.cmd verify` en PowerShell. Compruebe 56 pruebas unitarias y ocho de integración.
3. Use las entradas en el orden indicado abajo. Cada bloque inicia otro proceso Java sobre la misma base. Al repetir en un catálogo distinto, adapte los identificadores.
4. Tras P04, compruebe que hay una sola reserva y ninguna con el motivo Fecha invertida. Al terminar, consulte la base de demostración con el esquema activo. Se esperan cinco usuarios, seis recursos, tres reservas, cuatro transiciones y tres avisos.

```powershell
$entradas = 'evidencia/entrega-final/reproduccion'
foreach ($caso in 'P01','P02','P03','P04','P08','P07','P05','P06A','P06B','P09A','P09B','P10','REINICIO') {
    Get-Content "$entradas/$caso.txt" | java -jar target/unireserva-0.1.0-SNAPSHOT.jar
    if ($LASTEXITCODE -ne 0) { throw "Falló la ejecución de $caso" }
}
```

Mateo registra usuarios, recursos y solicitudes. Nicolain decide como responsable y explica por qué A y C se aprueban, mientras B conserva el estado pendiente hasta su rechazo explícito. Después de finalizar A, muestre dos horas finalizadas y tres solicitudes de Sala Taller. Reinicie, consulte los estados, el historial y los avisos. La [guía por diapositiva](sustentacion.md) identifica las capturas para la exposición.
