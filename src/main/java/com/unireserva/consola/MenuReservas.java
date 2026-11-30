package com.unireserva.consola;

import java.io.IOException;
import java.io.PrintStream;
import java.time.LocalDateTime;
import java.util.List;

import com.unireserva.application.RecursoConsultas;
import com.unireserva.application.ReservaConsultas;
import com.unireserva.application.ReservaFacade;
import com.unireserva.domain.EstadoReserva;
import com.unireserva.domain.HistorialReserva;
import com.unireserva.domain.Notificacion;
import com.unireserva.domain.Recurso;
import com.unireserva.domain.ReglaNegocioException;
import com.unireserva.domain.Reserva;
import com.unireserva.domain.Rol;
import com.unireserva.domain.Usuario;

/**
 * Pantallas y operaciones de reserva para el usuario conectado.
 */
public class MenuReservas {

	private final Entrada entrada;
	private final PrintStream salida;
	private final ReservaFacade reservaFacade;
	private final ReservaConsultas reservaConsultas;
	private final RecursoConsultas recursoConsultas;

	public MenuReservas(Entrada entrada, PrintStream salida, ReservaFacade reservaFacade,
			ReservaConsultas reservaConsultas, RecursoConsultas recursoConsultas) {
		this.entrada = entrada;
		this.salida = salida;
		this.reservaFacade = reservaFacade;
		this.reservaConsultas = reservaConsultas;
		this.recursoConsultas = recursoConsultas;
	}

	public void mostrar(Usuario actor) throws IOException {
		while (true) {
			salida.println("\n--- GESTION DE RESERVAS (" + actor.nombre() + " [" + actor.rol() + "]) ---");
			salida.println("1. Consultar recursos disponibles");
			salida.println("2. Solicitar nueva reserva");
			salida.println("3. Mis reservas / Consultar reservas");
			salida.println("4. Cancelar reserva");
			salida.println("5. Ver mis avisos/notificaciones");

			if (actor.rol() == Rol.RESPONSABLE || actor.rol() == Rol.ADMINISTRADOR) {
				salida.println("6. [RESPONSABLE] Aprobar reserva pendiente");
				salida.println("7. [RESPONSABLE] Rechazar reserva pendiente");
				salida.println("8. [RESPONSABLE] Finalizar reserva aprobada");
				salida.println("9. [RESPONSABLE] Ver historial de una reserva");
			}
			salida.println("0. Volver");
			String op = entrada.leerCadena("> ");

			try {
				switch (op) {
					case "1" -> listarRecursosDisponibles(actor);
					case "2" -> crearReserva(actor);
					case "3" -> listarReservas(actor);
					case "4" -> cancelarReserva(actor);
					case "5" -> verNotificaciones(actor);
					case "6" -> {
						if (actor.rol() == Rol.RESPONSABLE || actor.rol() == Rol.ADMINISTRADOR) aprobar(actor);
						else salida.println("Opcion invalida.");
					}
					case "7" -> {
						if (actor.rol() == Rol.RESPONSABLE || actor.rol() == Rol.ADMINISTRADOR) rechazar(actor);
						else salida.println("Opcion invalida.");
					}
					case "8" -> {
						if (actor.rol() == Rol.RESPONSABLE || actor.rol() == Rol.ADMINISTRADOR) finalizar(actor);
						else salida.println("Opcion invalida.");
					}
					case "9" -> {
						if (actor.rol() == Rol.RESPONSABLE || actor.rol() == Rol.ADMINISTRADOR) verHistorial(actor);
						else salida.println("Opcion invalida.");
					}
					case "0" -> { return; }
					default -> salida.println("Opcion invalida.");
				}
			} catch (ReglaNegocioException e) {
				salida.println("[REGLA DE NEGOCIO] " + e.getMessage());
			} catch (Exception e) {
				salida.println("[ERROR] " + e.getMessage());
			}
		}
	}

	private void listarRecursosDisponibles(Usuario actor) {
		salida.println("\n-- Recursos Disponibles --");
		List<Recurso> list = recursoConsultas.consultarRecursosDisponibles(actor.id());
		if (list.isEmpty()) {
			salida.println("No hay recursos disponibles.");
			return;
		}
		for (Recurso r : list) {
			salida.println("#" + r.id() + " | " + r.nombre() + " (" + r.tipo() + ") - " + r.ubicacion());
		}
	}

	private void crearReserva(Usuario actor) throws IOException {
		salida.println("\n-- Solicitar Reserva --");
		listarRecursosDisponibles(actor);
		salida.println();
		long recursoId = entrada.leerLong("ID del recurso a reservar");
		LocalDateTime inicio = entrada.leerFechaHora("Fecha y hora de inicio");
		LocalDateTime fin = entrada.leerFechaHora("Fecha y hora de fin");
		String motivo = entrada.leerCadena("Motivo de la reserva");

		long id = reservaFacade.crearReserva(actor.id(), recursoId, inicio, fin, motivo);
		salida.println("[EXITO] Reserva creada exitosamente con ID: #" + id + " en estado PENDIENTE.");
	}

	private void listarReservas(Usuario actor) {
		salida.println("\n-- Listado de Reservas --");
		List<Reserva> lista = reservaConsultas.consultarReservas(actor.id());
		if (lista.isEmpty()) {
			salida.println("No hay reservas registradas.");
			return;
		}
		for (Reserva r : lista) {
			salida.println("Reserva #" + r.id() + " | Recurso #" + r.recursoId() + " | Usuario #" + r.usuarioId()
					+ " | " + r.fechaInicio() + " a " + r.fechaFin() + " | Estado: " + r.estado() + " | Motivo: " + r.motivo());
		}
	}

	private void cancelarReserva(Usuario actor) throws IOException {
		long reservaId = entrada.leerLong("ID de la reserva a cancelar");
		reservaFacade.cancelarReserva(actor.id(), reservaId);
		salida.println("[EXITO] Reserva #" + reservaId + " cancelada.");
	}

	private void verNotificaciones(Usuario actor) {
		salida.println("\n-- Mis Notificaciones / Avisos --");
		List<Notificacion> lista = reservaConsultas.consultarNotificaciones(actor.id());
		if (lista.isEmpty()) {
			salida.println("No tiene notificaciones.");
			return;
		}
		for (Notificacion n : lista) {
			salida.println("[" + n.fecha() + "] " + n.mensaje());
		}
	}

	private void aprobar(Usuario actor) throws IOException {
		long reservaId = entrada.leerLong("ID de la reserva a aprobar");
		reservaFacade.aprobarReserva(actor.id(), reservaId);
		salida.println("[EXITO] Reserva #" + reservaId + " APROBADA.");
	}

	private void rechazar(Usuario actor) throws IOException {
		long reservaId = entrada.leerLong("ID de la reserva a rechazar");
		reservaFacade.rechazarReserva(actor.id(), reservaId);
		salida.println("[EXITO] Reserva #" + reservaId + " RECHAZADA.");
	}

	private void finalizar(Usuario actor) throws IOException {
		long reservaId = entrada.leerLong("ID de la reserva a finalizar");
		reservaFacade.finalizarReserva(actor.id(), reservaId);
		salida.println("[EXITO] Reserva #" + reservaId + " FINALIZADA.");
	}

	private void verHistorial(Usuario actor) throws IOException {
		long reservaId = entrada.leerLong("ID de la reserva a consultar historial");
		List<HistorialReserva> hist = reservaConsultas.consultarHistorial(actor.id(), reservaId);
		if (hist.isEmpty()) {
			salida.println("No hay cambios de estado registrados para la reserva #" + reservaId);
			return;
		}
		salida.println("\n-- Historial de Cambios para Reserva #" + reservaId + " --");
		for (HistorialReserva h : hist) {
			salida.println("[" + h.fechaCambio() + "] Paso de " + h.estadoAnterior() + " a " + h.estadoNuevo()
					+ " (Actor ID: #" + h.usuarioResponsableId() + ")");
		}
	}
}
