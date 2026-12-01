package com.unireserva.infrastructure.postgresql;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

/** Pruebas unitarias de aislamiento y proteccion de la configuracion de PostgreSQL. */
class ConfiguracionPostgresTests {

	@Test
	void exigeBaseYRolExclusivosDePruebas() {
		ConfiguracionPostgres operativa = new ConfiguracionPostgres(
				"jdbc:postgresql://localhost:5432/unireserva", "unireserva", "clave");
		ConfiguracionPostgres operativaEnBaseDePruebas = new ConfiguracionPostgres(
				"jdbc:postgresql://localhost:5432/unireserva%5Ftest?sslmode=disable", "unireserva", "clave");

		assertThrows(IllegalStateException.class,
				() -> ConfiguracionPostgres.validarBaseDePruebas("unireserva", "unireserva_test", operativa));
		assertThrows(IllegalStateException.class,
				() -> ConfiguracionPostgres.validarBaseDePruebas("unireserva_test", "unireserva", operativa));
		assertThrows(IllegalStateException.class,
				() -> ConfiguracionPostgres.validarBaseDePruebas("unireserva_test", "unireserva_test", operativaEnBaseDePruebas));
		assertDoesNotThrow(
				() -> ConfiguracionPostgres.validarBaseDePruebas("unireserva_test", "unireserva_test", operativa));
	}
}
