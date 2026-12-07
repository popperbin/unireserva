package com.unireserva;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;

import com.unireserva.application.ControlAcceso;
import com.unireserva.application.NotificacionRepository;
import com.unireserva.application.NotificadorReserva;
import com.unireserva.application.PersistenciaException;
import com.unireserva.application.PublicadorReserva;
import com.unireserva.application.RecursoComandos;
import com.unireserva.application.RecursoConsultas;
import com.unireserva.application.RecursoRepository;
import com.unireserva.application.RegistroHistorial;
import com.unireserva.application.ReporteConsultas;
import com.unireserva.application.ReservaConsultas;
import com.unireserva.application.ReservaFacade;
import com.unireserva.application.ReservaRepository;
import com.unireserva.application.Transaccion;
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
import com.unireserva.infrastructure.postgresql.ConexionPostgres;
import com.unireserva.infrastructure.postgresql.ConfiguracionPostgres;
import com.unireserva.infrastructure.postgresql.InicializadorEsquemaPostgres;
import com.unireserva.infrastructure.postgresql.NotificacionRepositoryPostgres;
import com.unireserva.infrastructure.postgresql.RecursoRepositoryPostgres;
import com.unireserva.infrastructure.postgresql.ReservaRepositoryPostgres;
import com.unireserva.infrastructure.postgresql.TransaccionPostgres;
import com.unireserva.infrastructure.postgresql.UsuarioRepositoryPostgres;

/** Punto de entrada. */
public class Main {

	public static void main(String[] args) throws IOException {
		try {
			armar(new BufferedReader(new InputStreamReader(System.in)), System.out).ejecutar();
		} catch (PersistenciaException e) {
			System.err.println("No se pudo iniciar UniReserva. " + e.getMessage());
			System.exit(1);
		}
	}

	/**
	 * Raiz de composicion productiva con PostgreSQL: inicializa el esquema y los datos de
	 * demostracion sin respaldo silencioso en memoria ante errores de conexion.
	 */
	public static MenuConsola armar(BufferedReader teclado, PrintStream salida) {
		return armarPostgres(teclado, salida, ConfiguracionPostgres.desdeEntorno());
	}

	public static MenuConsola armarPostgres(BufferedReader teclado, PrintStream salida,
			ConfiguracionPostgres configuracion) {
		ConexionPostgres conexion = new ConexionPostgres(configuracion);
		new InicializadorEsquemaPostgres(conexion).inicializar();

		UsuarioRepository usuarios = new UsuarioRepositoryPostgres(conexion);
		RecursoRepository recursos = new RecursoRepositoryPostgres(conexion);
		ReservaRepository reservas = new ReservaRepositoryPostgres(conexion);
		NotificacionRepository notificaciones = new NotificacionRepositoryPostgres(conexion);
		Transaccion transaccion = new TransaccionPostgres(conexion);

		return armarCon(teclado, salida, usuarios, recursos, reservas, notificaciones, transaccion);
	}

	/** Armado en memoria reservado exclusivamente para pruebas rapidas sin base de datos. */
	public static MenuConsola armarEnMemoria(BufferedReader teclado, PrintStream salida) {
		return armarCon(teclado, salida,
				new UsuarioRepositoryEnMemoria(),
				new RecursoRepositoryEnMemoria(),
				new ReservaRepositoryEnMemoria(),
				new NotificacionRepositoryEnMemoria(),
				Transaccion.sinTransaccion());
	}

	public static MenuConsola armarCon(BufferedReader teclado, PrintStream salida,
			UsuarioRepository usuarios, RecursoRepository recursos,
			ReservaRepository reservas, NotificacionRepository notificaciones,
			Transaccion transaccion) {
		String bienvenida = transaccion.ejecutar(() -> DatosDemo.cargar(usuarios, recursos));

		ControlAcceso acceso = new ControlAcceso(usuarios);
		PublicadorReserva publicador = new PublicadorReserva(new RegistroHistorial(reservas));
		publicador.suscribir(new NotificadorReserva(notificaciones));
		ReservaFacade facade = new ReservaFacade(acceso, recursos, reservas,
				new ValidadorDisponibilidad(reservas), publicador, transaccion);

		Entrada entrada = new Entrada(teclado, salida);
		MenuAdministracion administracion = new MenuAdministracion(entrada,
				new UsuarioComandos(usuarios, acceso), new UsuarioConsultas(usuarios, acceso),
				new RecursoComandos(recursos, acceso), new RecursoConsultas(recursos, acceso));
		MenuReservas menuReservas = new MenuReservas(entrada, facade,
				new ReservaConsultas(reservas, notificaciones, acceso),
				new ReporteConsultas(reservas, usuarios, recursos, acceso));
		return new MenuConsola(entrada, administracion, menuReservas, bienvenida);
	}
}
