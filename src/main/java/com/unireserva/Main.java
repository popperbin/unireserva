package com.unireserva;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

import com.unireserva.application.ControlAcceso;
import com.unireserva.application.NotificacionRepository;
import com.unireserva.application.NotificadorReserva;
import com.unireserva.application.PublicadorReserva;
import com.unireserva.application.RecursoComandos;
import com.unireserva.application.RecursoConsultas;
import com.unireserva.application.RecursoRepository;
import com.unireserva.application.RegistroHistorial;
import com.unireserva.application.ReporteConsultas;
import com.unireserva.application.ReservaConsultas;
import com.unireserva.application.ReservaFacade;
import com.unireserva.application.ReservaRepository;
import com.unireserva.application.UsuarioComandos;
import com.unireserva.application.UsuarioConsultas;
import com.unireserva.application.UsuarioRepository;
import com.unireserva.application.ValidadorDisponibilidad;
import com.unireserva.consola.DatosDemo;
import com.unireserva.consola.Entrada;
import com.unireserva.consola.MenuAdministracion;
import com.unireserva.consola.MenuConsola;
import com.unireserva.consola.MenuReservas;
import com.unireserva.infrastructure.memoria.NotificacionRepositoryEnMemoria;
import com.unireserva.infrastructure.memoria.RecursoRepositoryEnMemoria;
import com.unireserva.infrastructure.memoria.ReservaRepositoryEnMemoria;
import com.unireserva.infrastructure.memoria.UsuarioRepositoryEnMemoria;

/**
 * Punto de entrada y raiz de composicion: el unico lugar que crea los objetos y
 * entrega a cada uno sus dependencias por constructor.
 */
public class Main {

	public static void main(String[] args) throws IOException {
		// 1. Repositorios en memoria
		UsuarioRepository usuarios = new UsuarioRepositoryEnMemoria();
		RecursoRepository recursos = new RecursoRepositoryEnMemoria();
		ReservaRepository reservas = new ReservaRepositoryEnMemoria();
		NotificacionRepository notificaciones = new NotificacionRepositoryEnMemoria();

		// 2. Cargar datos de demostracion
		DatosDemo.cargar(usuarios, recursos);

		// 3. Servicios y apoyo
		ControlAcceso controlAcceso = new ControlAcceso(usuarios);
		ValidadorDisponibilidad validador = new ValidadorDisponibilidad(reservas);

		// 4. Patron Observer: historial obligatorio y avisos por suscripcion
		RegistroHistorial registroHistorial = new RegistroHistorial(reservas);
		PublicadorReserva publicador = new PublicadorReserva(registroHistorial);
		NotificadorReserva notificador = new NotificadorReserva(notificaciones);
		publicador.suscribir(notificador);

		// 5. Comandos y consultas
		UsuarioComandos usuarioComandos = new UsuarioComandos(usuarios, controlAcceso);
		UsuarioConsultas usuarioConsultas = new UsuarioConsultas(usuarios, controlAcceso);

		RecursoComandos recursoComandos = new RecursoComandos(recursos, controlAcceso);
		RecursoConsultas recursoConsultas = new RecursoConsultas(recursos, controlAcceso);

		ReservaFacade reservaFacade = new ReservaFacade(controlAcceso, validador, reservas, recursos, publicador);
		ReservaConsultas reservaConsultas = new ReservaConsultas(controlAcceso, reservas, notificaciones);
		ReporteConsultas reporteConsultas = new ReporteConsultas(controlAcceso, reservas, usuarios, recursos);

		// 6. Consola y adaptadores de UI
		BufferedReader entradaTeclado = new BufferedReader(new InputStreamReader(System.in));
		Entrada entradaHelper = new Entrada(entradaTeclado, System.out);

		MenuReservas menuReservas = new MenuReservas(entradaHelper, System.out, reservaFacade, reservaConsultas, recursoConsultas);
		MenuAdministracion menuAdministracion = new MenuAdministracion(entradaHelper, System.out, usuarioComandos,
				usuarioConsultas, recursoComandos, recursoConsultas, reporteConsultas);

		MenuConsola menuConsola = new MenuConsola(entradaTeclado, System.out, usuarioConsultas, menuReservas, menuAdministracion);
		menuConsola.ejecutar();
	}
}
