package com.unireserva.consola;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.util.List;
import java.util.Optional;

import com.unireserva.application.RecursoComandos;
import com.unireserva.application.RecursoConsultas;
import com.unireserva.application.ReporteConsultas;
import com.unireserva.application.ReservaConsultas;
import com.unireserva.application.ReservaFacade;
import com.unireserva.application.UsuarioComandos;
import com.unireserva.application.UsuarioConsultas;
import com.unireserva.domain.Rol;
import com.unireserva.domain.Usuario;

/**
 * Adaptador de entrada principal de la aplicacion.
 * Permite seleccionar el usuario activo (identidad sin contrasenas, D3)
 * y acceder a las pantallas de reservas y administracion.
 */
public class MenuConsola {

	private final BufferedReader lector;
	private final PrintStream salida;
	private final Entrada entrada;
	private final UsuarioConsultas usuarioConsultas;
	private final MenuReservas menuReservas;
	private final MenuAdministracion menuAdministracion;

	/** Constructor basico para pruebas de inicializacion sin servicios. */
	public MenuConsola(BufferedReader entrada, PrintStream salida) {
		this(entrada, salida, null, null, null);
	}

	public MenuConsola(BufferedReader entrada, PrintStream salida, UsuarioConsultas usuarioConsultas,
			MenuReservas menuReservas, MenuAdministracion menuAdministracion) {
		this.lector = entrada;
		this.salida = salida;
		this.entrada = new Entrada(entrada, salida);
		this.usuarioConsultas = usuarioConsultas;
		this.menuReservas = menuReservas;
		this.menuAdministracion = menuAdministracion;
	}

	public void ejecutar() throws IOException {
		if (usuarioConsultas == null) {
			// Modo stub para MenuConsolaTests base
			salida.println("UniReserva - aun no hay operaciones disponibles.");
			while (true) {
				salida.println("0. Salir");
				salida.print("> ");
				String opcion = lector.readLine();
				if (opcion == null || opcion.replace("\uFEFF", "").strip().equals("0")) {
					salida.println("Hasta luego.");
					return;
				}
				salida.println("Opcion no valida.");
			}
		}

		salida.println("==================================================");
		salida.println("   BIENVENIDO A UNI-RESERVA (SISTEMA UNIVERSITARIO)");
		salida.println("==================================================");

		while (true) {
			salida.println("\nSeleccione el usuario con el que desea ingresar:");
			List<Usuario> usuarios = usuarioConsultas.consultarUsuarios(1); // Mateo admin actor inicial
			for (Usuario u : usuarios) {
				salida.println(u.id() + ". " + u.nombre() + " (" + u.rol() + ")");
			}
			salida.println("0. Salir de la aplicacion");
			String op = entrada.leerCadena("> ");

			if (op == null || op.equals("0")) {
				salida.println("Hasta luego.");
				return;
			}

			long userId;
			try {
				userId = Long.parseLong(op);
			} catch (NumberFormatException e) {
				salida.println("Opcion no valida.");
				continue;
			}

			Optional<Usuario> usuarioOpt = usuarios.stream().filter(u -> u.id() == userId).findFirst();
			if (usuarioOpt.isEmpty()) {
				salida.println("Usuario no encontrado.");
				continue;
			}

			Usuario usuarioActivo = usuarioOpt.get();
			menuUsuario(usuarioActivo);
		}
	}

	private void menuUsuario(Usuario actor) throws IOException {
		while (true) {
			salida.println("\n==============================================");
			salida.println(" SESION: " + actor.nombre() + " | ROL: " + actor.rol());
			salida.println("==============================================");
			salida.println("1. Modulo de Reservas y Solicitudes");
			if (actor.rol() == Rol.ADMINISTRADOR) {
				salida.println("2. Modulo de Administracion (Usuarios, Recursos, Reportes)");
			}
			salida.println("0. Cerrar sesion de este usuario");
			String op = entrada.leerCadena("> ");

			switch (op) {
				case "1" -> menuReservas.mostrar(actor);
				case "2" -> {
					if (actor.rol() == Rol.ADMINISTRADOR) {
						menuAdministracion.mostrar(actor);
					} else {
						salida.println("Opcion no valida.");
					}
				}
				case "0" -> {
					salida.println("Sesion cerrada.");
					return;
				}
				default -> salida.println("Opcion no valida.");
			}
		}
	}
}
