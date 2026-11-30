package com.unireserva.application;

import com.unireserva.domain.EstadoReserva;
import com.unireserva.domain.Notificacion;

/**
 * Observador de avisos (R8, §4.5): crea una notificacion para el usuario solicitante
 * cuando la reserva pasa a APROBADA, RECHAZADA o CANCELADA.
 */
public class NotificadorReserva implements ObservadorReserva {

	private final NotificacionRepository notificaciones;

	public NotificadorReserva(NotificacionRepository notificaciones) {
		this.notificaciones = notificaciones;
	}

	@Override
	public void alCambiar(CambioEstado cambio) {
		EstadoReserva nuevoEstado = cambio.reserva().estado();
		if (nuevoEstado == EstadoReserva.APROBADA || nuevoEstado == EstadoReserva.RECHAZADA
				|| nuevoEstado == EstadoReserva.CANCELADA) {
			String mensaje = "Su reserva #" + cambio.reserva().id() + " ha cambiado a estado " + nuevoEstado + ".";
			Notificacion notificacion = new Notificacion(0, cambio.reserva().usuarioId(),
					cambio.reserva().id(), mensaje, cambio.fecha(), nuevoEstado);
			notificaciones.guardar(notificacion);
		}
	}
}
