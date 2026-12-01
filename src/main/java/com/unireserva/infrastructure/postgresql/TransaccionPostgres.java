package com.unireserva.infrastructure.postgresql;

import java.util.function.Supplier;

import com.unireserva.application.Transaccion;

/** Implementacion JDBC del puerto Transaccion sobre PostgreSQL. */
public class TransaccionPostgres implements Transaccion {

	private final ConexionPostgres conexion;

	public TransaccionPostgres(ConexionPostgres conexion) {
		this.conexion = conexion;
	}

	@Override
	public <T> T ejecutar(Supplier<T> accion) {
		return conexion.enTransaccion(accion);
	}
}
