package com.unireserva.application;

/** Error tecnico de persistencia; las operaciones de consola lo capturan sin abortar la sesion. */
public class PersistenciaException extends RuntimeException {

	public PersistenciaException(String mensaje, Throwable causa) {
		super(mensaje, causa);
	}

	public PersistenciaException(String mensaje) {
		super(mensaje);
	}
}
