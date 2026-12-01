package com.unireserva.application;

import java.util.function.Supplier;

/**
 * Puerto para delimitar unidades de trabajo atomicas sin acoplar application a JDBC.
 * En memoria ejecuta la accion directamente; en PostgreSQL gestiona commit y rollback.
 */
@FunctionalInterface
public interface Transaccion {

	<T> T ejecutar(Supplier<T> accion);

	default void ejecutar(Runnable accion) {
		ejecutar(() -> {
			accion.run();
			return null;
		});
	}

	static Transaccion sinTransaccion() {
		return Supplier::get;
	}
}
