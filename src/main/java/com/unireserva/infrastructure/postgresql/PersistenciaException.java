package com.unireserva.infrastructure.postgresql;

/** Error tecnico de conexion o ejecucion SQL en PostgreSQL; nunca se oculta con memoria. */
public class PersistenciaException extends com.unireserva.application.PersistenciaException {

	public PersistenciaException(String mensaje, Throwable causa) {
		super(mensaje, causa);
	}

	public PersistenciaException(String mensaje) {
		super(mensaje);
	}
}
