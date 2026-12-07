package com.unireserva.infrastructure.postgresql;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Statement;

/**
 * Ejecuta de forma idempotente el script SQL del esquema incluido en los recursos de la aplicacion.
 */
public class InicializadorEsquemaPostgres {

	private static final String RUTA_ESQUEMA = "/sql/schema.sql";

	private final ConexionPostgres conexion;

	public InicializadorEsquemaPostgres(ConexionPostgres conexion) {
		this.conexion = conexion;
	}

	public void inicializar() {
		String sql = leerEsquema();
		conexion.usarConexion(conn -> {
			try (Statement st = conn.createStatement()) {
				st.execute(sql);
			}
			return null;
		});
	}

	private static String leerEsquema() {
		try (InputStream entrada = InicializadorEsquemaPostgres.class.getResourceAsStream(RUTA_ESQUEMA)) {
			if (entrada == null)
				throw new PersistenciaException("No se encontro el recurso " + RUTA_ESQUEMA);
			return new String(entrada.readAllBytes(), StandardCharsets.UTF_8);
		} catch (IOException e) {
			throw new PersistenciaException("No se pudo leer el script SQL del esquema", e);
		}
	}
}
