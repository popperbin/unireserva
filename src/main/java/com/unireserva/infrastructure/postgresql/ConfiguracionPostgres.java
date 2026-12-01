package com.unireserva.infrastructure.postgresql;

/** Parametros de conexion JDBC leidos de propiedades del sistema o variables de entorno. */
public record ConfiguracionPostgres(String url, String usuario, String contrasena) {

	public static final String ENV_URL = "UNIRESERVA_DB_URL";
	public static final String ENV_USER = "UNIRESERVA_DB_USER";
	public static final String ENV_PASSWORD = "UNIRESERVA_DB_PASSWORD";

	private static final String URL_POR_DEFECTO = "jdbc:postgresql://localhost:5432/unireserva";
	private static final String USUARIO_POR_DEFECTO = "unireserva";

	public static ConfiguracionPostgres desdeEntorno() {
		String url = leer("unireserva.db.url", ENV_URL, URL_POR_DEFECTO);
		String usuario = leer("unireserva.db.user", ENV_USER, USUARIO_POR_DEFECTO);
		String contrasena = leer("unireserva.db.password", ENV_PASSWORD, "");
		return new ConfiguracionPostgres(url, usuario, contrasena);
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
