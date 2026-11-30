package com.unireserva.application;

import java.time.LocalDateTime;

import com.unireserva.domain.EstadoReserva;
import com.unireserva.domain.Recurso;
import com.unireserva.domain.ReglaNegocioException;
import com.unireserva.domain.Reserva;
import com.unireserva.domain.Rol;

/**
 * Fachada para la gestion y ciclo de vida de reservas.
 * Coordina permisos, validacion de recursos, deteccion de solapamientos,
 * persistencia y notificaciones a traves del publicador.
 */
public class ReservaFacade {

	private final ControlAcceso controlAcceso;
	private final ValidadorDisponibilidad validador;
	private final ReservaRepository reservas;
	private final RecursoRepository recursos;
	private final PublicadorReserva publicador;

	public ReservaFacade(ControlAcceso controlAcceso, ValidadorDisponibilidad validador,
			ReservaRepository reservas, RecursoRepository recursos, PublicadorReserva publicador) {
		this.controlAcceso = controlAcceso;
		this.validador = validador;
		this.reservas = reservas;
		this.recursos = recursos;
		this.publicador = publicador;
	}

	public long crearReserva(long actorId, long recursoId, LocalDateTime inicio, LocalDateTime fin, String motivo) {
		controlAcceso.exigir(actorId, Rol.SOLICITANTE, Rol.ADMINISTRADOR);

		Recurso recurso = recursos.buscarPorId(recursoId)
				.orElseThrow(() -> new ReglaNegocioException("Recurso no encontrado con ID: " + recursoId));

		validador.exigirRecursoDisponible(recurso);

		Reserva nueva = new Reserva(0, actorId, recursoId, inicio, fin, motivo, EstadoReserva.PENDIENTE,
				LocalDateTime.now());
		Reserva guardada = reservas.guardar(nueva);
		return guardada.id();
	}

	public void aprobarReserva(long actorId, long reservaId) {
		controlAcceso.exigir(actorId, Rol.RESPONSABLE, Rol.ADMINISTRADOR);

		Reserva actual = reservas.buscarPorId(reservaId)
				.orElseThrow(() -> new ReglaNegocioException("Reserva no encontrada con ID: " + reservaId));

		Recurso recurso = recursos.buscarPorId(actual.recursoId())
				.orElseThrow(() -> new ReglaNegocioException("Recurso no encontrado con ID: " + actual.recursoId()));

		validador.exigirRecursoDisponible(recurso);
		validador.exigirSinConflicto(actual);

		transicionarEstado(actorId, actual, EstadoReserva.APROBADA);
	}

	public void rechazarReserva(long actorId, long reservaId) {
		controlAcceso.exigir(actorId, Rol.RESPONSABLE, Rol.ADMINISTRADOR);

		Reserva actual = reservas.buscarPorId(reservaId)
				.orElseThrow(() -> new ReglaNegocioException("Reserva no encontrada con ID: " + reservaId));

		transicionarEstado(actorId, actual, EstadoReserva.RECHAZADA);
	}

	public void cancelarReserva(long actorId, long reservaId) {
		Reserva actual = reservas.buscarPorId(reservaId)
				.orElseThrow(() -> new ReglaNegocioException("Reserva no encontrada con ID: " + reservaId));

		// Cancelar: el solicitante dueno de la reserva o el administrador (D4, D6)
		if (actual.usuarioId() != actorId) {
			controlAcceso.exigir(actorId, Rol.ADMINISTRADOR);
		} else {
			controlAcceso.exigir(actorId, Rol.SOLICITANTE, Rol.ADMINISTRADOR);
		}

		transicionarEstado(actorId, actual, EstadoReserva.CANCELADA);
	}

	public void finalizarReserva(long actorId, long reservaId) {
		controlAcceso.exigir(actorId, Rol.RESPONSABLE, Rol.ADMINISTRADOR);

		Reserva actual = reservas.buscarPorId(reservaId)
				.orElseThrow(() -> new ReglaNegocioException("Reserva no encontrada con ID: " + reservaId));

		transicionarEstado(actorId, actual, EstadoReserva.FINALIZADA);
	}

	private void transicionarEstado(long actorId, Reserva actual, EstadoReserva nuevo) {
		EstadoReserva anterior = actual.estado();
		Reserva cambiada = actual.cambiarA(nuevo);
		Reserva guardada = reservas.guardar(cambiada);
		publicador.publicar(new CambioEstado(guardada, anterior, actorId, LocalDateTime.now()));
	}
}
