package com.unireserva.infrastructure.postgresql;

/** Parametros de conexion JDBC leidos de propiedades del sistema o variables de entorno. */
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
		String url = leer("unireserva.db.url", ENV_URL, URL_POR_DEFECTO);
		String usuario = leer("unireserva.db.user", ENV_USER, USUARIO_POR_DEFECTO);
		String contrasena = leer("unireserva.db.password", ENV_PASSWORD, "");
		return new ConfiguracionPostgres(url, usuario, contrasena);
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
