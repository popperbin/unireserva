package com.unireserva.consola;

import java.io.IOException;
import java.io.PrintStream;
import java.util.List;
import java.util.Map;

import com.unireserva.application.RecursoComandos;
import com.unireserva.application.RecursoConsultas;
import com.unireserva.application.ReporteConsultas;
import com.unireserva.application.UsuarioComandos;
import com.unireserva.application.UsuarioConsultas;
import com.unireserva.domain.EstadoRecurso;
import com.unireserva.domain.EstadoReserva;
import com.unireserva.domain.Recurso;
import com.unireserva.domain.ReglaNegocioException;
import com.unireserva.domain.Rol;
import com.unireserva.domain.TipoRecurso;
import com.unireserva.domain.Usuario;

/**
 * Pantalla de administracion (usuarios, recursos y reportes).
 */
public class MenuAdministracion {

	private final Entrada entrada;
	private final PrintStream salida;
	private final UsuarioComandos usuarioComandos;
	private final UsuarioConsultas usuarioConsultas;
	private final RecursoComandos recursoComandos;
	private final RecursoConsultas recursoConsultas;
	private final ReporteConsultas reporteConsultas;

	public MenuAdministracion(Entrada entrada, PrintStream salida, UsuarioComandos usuarioComandos,
			UsuarioConsultas usuarioConsultas, RecursoComandos recursoComandos,
			RecursoConsultas recursoConsultas, ReporteConsultas reporteConsultas) {
		this.entrada = entrada;
		this.salida = salida;
		this.usuarioComandos = usuarioComandos;
		this.usuarioConsultas = usuarioConsultas;
		this.recursoComandos = recursoComandos;
		this.recursoConsultas = recursoConsultas;
		this.reporteConsultas = reporteConsultas;
	}

	public void mostrar(Usuario actor) throws IOException {
		while (true) {
			salida.println("\n--- MENU ADMINISTRACION Y REPORTES ---");
			salida.println("1. Listar usuarios");
			salida.println("2. Registrar nuevo usuario");
			salida.println("3. Asignar rol a usuario");
			salida.println("4. Listar todos los recursos");
			salida.println("5. Registrar nuevo recurso");
			salida.println("6. Cambiar estado de recurso");
			salida.println("7. Reportes (§4.6)");
			salida.println("0. Volver");
			String op = entrada.leerCadena("> ");

			try {
				switch (op) {
					case "1" -> listarUsuarios(actor);
					case "2" -> registrarUsuario(actor);
					case "3" -> asignarRol(actor);
					case "4" -> listarRecursos(actor);
					case "5" -> registrarRecurso(actor);
					case "6" -> cambiarEstadoRecurso(actor);
					case "7" -> menuReportes(actor);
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

	private void listarUsuarios(Usuario actor) {
		salida.println("\n-- Lista de Usuarios --");
		for (Usuario u : usuarioConsultas.consultarUsuarios(actor.id())) {
			salida.println("#" + u.id() + " | " + u.nombre() + " | " + u.correo() + " | Rol: " + u.rol()
					+ " | Activo: " + (u.activo() ? "SI" : "NO"));
		}
	}

	private void registrarUsuario(Usuario actor) throws IOException {
		salida.println("\n-- Registrar Usuario --");
		String nombre = entrada.leerCadena("Nombre");
		String correo = entrada.leerCadena("Correo");
		salida.println("Roles disponibles: 1. ADMINISTRADOR, 2. RESPONSABLE, 3. SOLICITANTE");
		String r = entrada.leerCadena("Seleccione rol (1-3)");
		Rol rol = switch (r) {
			case "1" -> Rol.ADMINISTRADOR;
			case "2" -> Rol.RESPONSABLE;
			default -> Rol.SOLICITANTE;
		};
		long id = usuarioComandos.registrarUsuario(actor.id(), nombre, correo, rol);
		salida.println("[EXITO] Usuario registrado con ID: #" + id);
	}

	private void asignarRol(Usuario actor) throws IOException {
		long userId = entrada.leerLong("ID de usuario a modificar");
		salida.println("Roles disponibles: 1. ADMINISTRADOR, 2. RESPONSABLE, 3. SOLICITANTE");
		String r = entrada.leerCadena("Seleccione nuevo rol (1-3)");
		Rol rol = switch (r) {
			case "1" -> Rol.ADMINISTRADOR;
			case "2" -> Rol.RESPONSABLE;
			default -> Rol.SOLICITANTE;
		};
		usuarioComandos.asignarRol(actor.id(), userId, rol);
		salida.println("[EXITO] Rol actualizado.");
	}

	private void listarRecursos(Usuario actor) {
		salida.println("\n-- Todos los Recursos --");
		for (Recurso rec : recursoConsultas.consultarRecursos(actor.id())) {
			salida.println("#" + rec.id() + " | " + rec.nombre() + " | " + rec.tipo() + " | Estado: "
					+ rec.estado() + " | Ubicacion: " + rec.ubicacion());
		}
	}

	private void registrarRecurso(Usuario actor) throws IOException {
		salida.println("\n-- Registrar Recurso --");
		String nombre = entrada.leerCadena("Nombre");
		salida.println("Tipos: 1. SALA, 2. LABORATORIO, 3. EQUIPO_COMPUTO, 4. PROYECTOR, 5. AUDITORIO, 6. VEHICULO");
		String t = entrada.leerCadena("Seleccione tipo (1-6)");
		TipoRecurso tipo = switch (t) {
			case "1" -> TipoRecurso.SALA;
			case "2" -> TipoRecurso.LABORATORIO;
			case "3" -> TipoRecurso.EQUIPO_COMPUTO;
			case "4" -> TipoRecurso.PROYECTOR;
			case "5" -> TipoRecurso.AUDITORIO;
			case "6" -> TipoRecurso.VEHICULO;
			default -> TipoRecurso.SALA;
		};
		String desc = entrada.leerCadena("Descripcion");
		String ubicacion = entrada.leerCadena("Ubicacion");
		long id = recursoComandos.registrarRecurso(actor.id(), nombre, tipo, desc, ubicacion);
		salida.println("[EXITO] Recurso registrado con ID: #" + id);
	}

	private void cambiarEstadoRecurso(Usuario actor) throws IOException {
		long recId = entrada.leerLong("ID del recurso");
		salida.println("Estados: 1. DISPONIBLE, 2. INACTIVO, 3. MANTENIMIENTO");
		String est = entrada.leerCadena("Seleccione estado (1-3)");
		EstadoRecurso estado = switch (est) {
			case "1" -> EstadoRecurso.DISPONIBLE;
			case "2" -> EstadoRecurso.INACTIVO;
			default -> EstadoRecurso.MANTENIMIENTO;
		};
		recursoComandos.cambiarEstado(actor.id(), recId, estado);
		salida.println("[EXITO] Estado de recurso actualizado a " + estado);
	}

	private void menuReportes(Usuario actor) throws IOException {
		salida.println("\n--- REPORTES INSTITUCIONALES (§4.6) ---");
		salida.println("1. Reservas por estado");
		salida.println("2. Solicitudes por usuario");
		salida.println("3. Horas de utilizacion por recurso");
		salida.println("4. Recursos mas solicitados");
		String op = entrada.leerCadena("> ");

		switch (op) {
			case "1" -> {
				salida.println("\n-- Reporte: Reservas por Estado --");
				Map<EstadoReserva, Long> rep = reporteConsultas.generarReporteReservasPorEstado(actor.id());
				rep.forEach((est, cant) -> salida.println(est + ": " + cant + " reserva(s)"));
			}
			case "2" -> {
				salida.println("\n-- Reporte: Reservas por Usuario --");
				Map<Usuario, Long> rep = reporteConsultas.generarReporteReservasPorUsuario(actor.id());
				rep.forEach((u, cant) -> salida.println(u.nombre() + " (" + u.rol() + "): " + cant + " solicitudes"));
			}
			case "3" -> {
				salida.println("\n-- Reporte: Horas de Utilizacion (Reservas Finalizadas) --");
				Map<Recurso, Double> rep = reporteConsultas.generarReporteUtilizacion(actor.id());
				rep.forEach((rec, horas) -> salida.println(rec.nombre() + " (" + rec.tipo() + "): " + horas + " horas"));
			}
			case "4" -> {
				salida.println("\n-- Reporte: Recursos Mas Solicitados --");
				List<Map.Entry<Recurso, Long>> rep = reporteConsultas.generarReporteRecursosMasSolicitados(actor.id());
				rep.forEach(e -> salida.println(e.getKey().nombre() + ": " + e.getValue() + " solicitudes"));
			}
			default -> salida.println("Opcion invalida.");
		}
	}
}
