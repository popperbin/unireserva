package com.unireserva.application;

import java.util.List;

import com.unireserva.domain.EstadoReserva;
import com.unireserva.domain.HistorialReserva;
import com.unireserva.domain.Notificacion;
import com.unireserva.domain.Reserva;
import com.unireserva.domain.Rol;
import com.unireserva.domain.Usuario;

/**
 * Servicio de consultas para reservas, su historial y sus notificaciones.
 * Respeta permisos: solicitante solo consulta sus propias reservas (D4, §6 R6).
 */
public class ReservaConsultas {

	private final ControlAcceso controlAcceso;
	private final ReservaRepository reservas;
	private final NotificacionRepository notificaciones;

	public ReservaConsultas(ControlAcceso controlAcceso, ReservaRepository reservas,
			NotificacionRepository notificaciones) {
		this.controlAcceso = controlAcceso;
		this.reservas = reservas;
		this.notificaciones = notificaciones;
	}

	public List<Reserva> consultarReservas(long actorId) {
		Usuario actor = controlAcceso.exigir(actorId, Rol.ADMINISTRADOR, Rol.RESPONSABLE, Rol.SOLICITANTE);
		if (actor.rol() == Rol.SOLICITANTE) {
			return consultarReservasPorUsuario(actorId, actorId);
		}
		return reservas.listar();
	}

	public List<Reserva> consultarReservasPorEstado(long actorId, EstadoReserva estado) {
		Usuario actor = controlAcceso.exigir(actorId, Rol.ADMINISTRADOR, Rol.RESPONSABLE, Rol.SOLICITANTE);
		return reservas.listar().stream()
				.filter(r -> r.estado() == estado)
				.filter(r -> actor.rol() != Rol.SOLICITANTE || r.usuarioId() == actorId)
				.toList();
	}

	public List<Reserva> consultarReservasPorUsuario(long actorId, long usuarioId) {
		Usuario actor = controlAcceso.exigir(actorId, Rol.ADMINISTRADOR, Rol.RESPONSABLE, Rol.SOLICITANTE);
		if (actor.rol() == Rol.SOLICITANTE && usuarioId != actorId) {
			controlAcceso.exigir(actorId, Rol.ADMINISTRADOR, Rol.RESPONSABLE);
		}
		return reservas.listar().stream()
				.filter(r -> r.usuarioId() == usuarioId)
				.toList();
	}

	public List<Reserva> consultarReservasPorRecurso(long actorId, long recursoId) {
		Usuario actor = controlAcceso.exigir(actorId, Rol.ADMINISTRADOR, Rol.RESPONSABLE, Rol.SOLICITANTE);
		return reservas.listar().stream()
				.filter(r -> r.recursoId() == recursoId)
				.filter(r -> actor.rol() != Rol.SOLICITANTE || r.usuarioId() == actorId)
				.toList();
	}

	public List<HistorialReserva> consultarHistorial(long actorId, long reservaId) {
		controlAcceso.exigir(actorId, Rol.ADMINISTRADOR, Rol.RESPONSABLE);
		return reservas.historialDe(reservaId);
	}

	public List<Notificacion> consultarNotificaciones(long actorId) {
		controlAcceso.exigir(actorId, Rol.ADMINISTRADOR, Rol.RESPONSABLE, Rol.SOLICITANTE);
		return notificaciones.listarPorUsuario(actorId);
	}
}
