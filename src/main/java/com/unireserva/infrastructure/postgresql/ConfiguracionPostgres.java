package com.unireserva.infrastructure.postgresql;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/** Parametros JDBC leidos de propiedades del sistema, variables de entorno o .env. */
public record ConfiguracionPostgres(String url, String usuario, String contrasena) {

	public static final String ENV_URL = "UNIRESERVA_DB_URL";
	public static final String ENV_USER = "UNIRESERVA_DB_USER";
	public static final String ENV_PASSWORD = "UNIRESERVA_DB_PASSWORD";

	public static final String ENV_TEST_URL = "UNIRESERVA_TEST_DB_URL";
	public static final String ENV_TEST_USER = "UNIRESERVA_TEST_DB_USER";
	public static final String ENV_TEST_PASSWORD = "UNIRESERVA_TEST_DB_PASSWORD";

	private static final String URL_POR_DEFECTO = "jdbc:postgresql://localhost:5432/unireserva";
	private static final String BASE_PRUEBAS = "unireserva_test";
	private static final String USUARIO_PRUEBAS = "unireserva_test";
	private static final String USUARIO_POR_DEFECTO = "unireserva";

	public static ConfiguracionPostgres desdeEntorno() {
		Map<String, String> local = leerArchivoLocal();
		String url = leer("unireserva.db.url", ENV_URL, local.getOrDefault(ENV_URL, URL_POR_DEFECTO));
		String usuario = leer("unireserva.db.user", ENV_USER, local.getOrDefault(ENV_USER, USUARIO_POR_DEFECTO));
		String contrasena = leer("unireserva.db.password", ENV_PASSWORD, local.getOrDefault(ENV_PASSWORD, ""));
		return new ConfiguracionPostgres(url, usuario, contrasena);
	}

	private static Map<String, String> leerArchivoLocal() {
		Map<String, String> valores = new HashMap<>();
		try {
			for (String linea : Files.readAllLines(Path.of(".env"))) {
				String texto = linea.replaceFirst("^\uFEFF", "").strip();
				int separador = texto.indexOf('=');
				if (texto.startsWith("#") || separador < 1)
					continue;
				String clave = texto.substring(0, separador).strip();
				if (ENV_URL.equals(clave) || ENV_USER.equals(clave) || ENV_PASSWORD.equals(clave)) {
					String valor = texto.substring(separador + 1).strip();
					valores.put(clave, valor);
				}
			}
		} catch (NoSuchFileException e) {
			return Map.of();
		} catch (IOException e) {
			throw new PersistenciaException("No se pudo leer el archivo .env. Verifica que sea texto UTF-8.", e);
		}
		return valores;
	}

	/** Configuracion exclusiva para pruebas de integracion; aislada de la base operativa. */
	public static ConfiguracionPostgres desdeEntornoPruebas() {
		String url = leerObligatorio("unireserva.test.db.url", ENV_TEST_URL);
		String usuario = leerObligatorio("unireserva.test.db.user", ENV_TEST_USER);
		String contrasena = leerObligatorio("unireserva.test.db.password", ENV_TEST_PASSWORD);
		return new ConfiguracionPostgres(url, usuario, contrasena);
	}

	/** Comprueba la base y el rol devueltos por la conexion que se va a limpiar. */
	static void validarBaseDePruebas(String base, String usuario, ConfiguracionPostgres operativa) {
		if (!BASE_PRUEBAS.equals(base) || !USUARIO_PRUEBAS.equals(usuario)
				|| base.equalsIgnoreCase(operativa.nombreBaseDeDatos())
				|| usuario.equalsIgnoreCase(operativa.usuario())) {
			throw new IllegalStateException(
					"Proteccion activa: la limpieza requiere la base y el usuario exclusivos unireserva_test.");
		}
	}

	private String nombreBaseDeDatos() {
		var propiedades = org.postgresql.Driver.parseURL(url, null);
		return propiedades == null ? "" : propiedades.getProperty("PGDBNAME", "");
	}

	private static String leerObligatorio(String propiedad, String variable) {
		String valor = leer(propiedad, variable, null);
		if (valor == null)
			throw new IllegalStateException("Configura " + variable + " para las pruebas de integracion.");
		return valor;
	}

	private static String leer(String propiedad, String variable, String defecto) {
		String valorProp = System.getProperty(propiedad);
		if (valorProp != null && !valorProp.isBlank())
			return valorProp.trim();
		String valorEnv = System.getenv(variable);
		if (valorEnv != null && !valorEnv.isBlank())
			return valorEnv.trim();
		return defecto;
	}
}
