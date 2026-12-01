package com.unireserva.infrastructure.postgresql;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.StringReader;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.unireserva.Main;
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
import com.unireserva.application.Transaccion;
import com.unireserva.application.UsuarioComandos;
import com.unireserva.application.UsuarioConsultas;
import com.unireserva.application.UsuarioRepository;
import com.unireserva.application.ValidadorDisponibilidad;
import com.unireserva.consola.DatosDemo;
import com.unireserva.domain.AccesoDenegadoException;
import com.unireserva.domain.EstadoRecurso;
import com.unireserva.domain.EstadoReserva;
import com.unireserva.domain.HistorialReserva;
import com.unireserva.domain.Notificacion;
import com.unireserva.domain.Recurso;
import com.unireserva.domain.ReglaNegocioException;
import com.unireserva.domain.Reserva;
import com.unireserva.domain.Rol;
import com.unireserva.domain.TipoRecurso;
import com.unireserva.domain.Usuario;

/**
 * Pruebas de integracion contra una instancia real de PostgreSQL (criterios de seccion 6).
 */
class PersistenciaPostgresIT {

	private static final LocalDateTime BASE = LocalDateTime.of(2026, 12, 2, 8, 0);

	private final ConfiguracionPostgres config = ConfiguracionPostgres.desdeEntornoPruebas();
	private final ConexionPostgres conexion = new ConexionPostgres(config);
	private final UsuarioRepository usuarios = new UsuarioRepositoryPostgres(conexion);
	private final RecursoRepository recursos = new RecursoRepositoryPostgres(conexion);
	private final ReservaRepository reservas = new ReservaRepositoryPostgres(conexion);
	private final NotificacionRepository notificaciones = new NotificacionRepositoryPostgres(conexion);
	private final Transaccion transaccion = new TransaccionPostgres(conexion);

	@BeforeEach
	void limpiarEsquema() {
		ConfiguracionPostgres operativa = ConfiguracionPostgres.desdeEntorno();
		transaccion.ejecutar(() -> conexion.usarConexion(conn -> {
			try (Statement st = conn.createStatement()) {
				try (ResultSet rs = st.executeQuery("SELECT current_database(), session_user, current_user")) {
					if (!rs.next() || !rs.getString(2).equals(rs.getString(3)))
						throw new IllegalStateException("No se pudo verificar la conexion de pruebas.");
					ConfiguracionPostgres.validarBaseDePruebas(rs.getString(1), rs.getString(2), operativa);
				}
				new InicializadorEsquemaPostgres(conexion).inicializar();
				st.execute("TRUNCATE TABLE public.notificacion, public.historial_reserva, public.reserva, "
						+ "public.recurso, public.usuario RESTART IDENTITY");
			}
			return null;
		}));
	}

	@Test
	void cumpleLosDiezCasosObligatoriosEnPostgreSQL() { // P01 - P10
		ControlAcceso acceso = new ControlAcceso(usuarios);
		UsuarioComandos usuarioCmd = new UsuarioComandos(usuarios, acceso);
		UsuarioConsultas usuarioQry = new UsuarioConsultas(usuarios, acceso);
		RecursoComandos recursoCmd = new RecursoComandos(recursos, acceso);
		RecursoConsultas recursoQry = new RecursoConsultas(recursos, acceso);
		PublicadorReserva publicador = new PublicadorReserva(new RegistroHistorial(reservas));
		publicador.suscribir(new NotificadorReserva(notificaciones));
		ReservaFacade facade = new ReservaFacade(acceso, recursos, reservas,
				new ValidadorDisponibilidad(reservas), publicador, transaccion);
		ReservaConsultas reservaQry = new ReservaConsultas(reservas, notificaciones, acceso);
		ReporteConsultas reportes = new ReporteConsultas(reservas, usuarios, recursos, acceso);

		long adminId = usuarios.guardar(new Usuario(0, "Ana Admin", "admin@test.edu", Rol.ADMINISTRADOR, true)).id();
		// P01: registrar usuario
		long respId = usuarioCmd.registrarUsuario(adminId, "Raul", "raul@test.edu", Rol.RESPONSABLE);
		long solId = usuarioCmd.registrarUsuario(adminId, "Sofia", "sofia@test.edu", Rol.SOLICITANTE);
		assertEquals(3, usuarioQry.consultarUsuarios(adminId).size());

		// P02: registrar recursos
		long salaId = recursoCmd.registrarRecurso(adminId, "Sala 101", TipoRecurso.SALA, "30 puestos", "Bloque A");
		long labMantId = recursoCmd.registrarRecurso(adminId, "Lab 2", TipoRecurso.LABORATORIO, "Redes", "Bloque B");
		recursoCmd.cambiarEstado(adminId, labMantId, EstadoRecurso.MANTENIMIENTO);
		assertEquals(1, recursoQry.consultarRecursosDisponibles(solId).size());

		// P03: crear reserva valida (PENDIENTE, sin historial)
		long r1 = facade.crearReserva(solId, salaId, BASE, BASE.plusHours(2), "Clase");
		assertEquals(EstadoReserva.PENDIENTE, reservas.buscarPorId(r1).orElseThrow().estado());
		assertTrue(reservas.historialDe(r1).isEmpty());

		// P04: fin anterior al inicio rechazado
		assertThrows(ReglaNegocioException.class,
				() -> facade.crearReserva(solId, salaId, BASE.plusHours(2), BASE, "Invalida"));

		// P05: aprobar reserva disponible
		facade.aprobarReserva(respId, r1);
		assertEquals(EstadoReserva.APROBADA, reservas.buscarPorId(r1).orElseThrow().estado());

		// P06: rechazar solapamiento y permitir consecutiva
		long rSolapada = facade.crearReserva(solId, salaId, BASE.plusHours(1), BASE.plusHours(3), "Solapada");
		long rConsecutiva = facade.crearReserva(solId, salaId, BASE.plusHours(2), BASE.plusHours(4), "Consecutiva");
		assertThrows(ReglaNegocioException.class, () -> facade.aprobarReserva(respId, rSolapada));
		assertEquals(EstadoReserva.PENDIENTE, reservas.buscarPorId(rSolapada).orElseThrow().estado());
		facade.aprobarReserva(respId, rConsecutiva);
		assertEquals(EstadoReserva.APROBADA, reservas.buscarPorId(rConsecutiva).orElseThrow().estado());

		// P07: no reservar recurso en mantenimiento
		assertThrows(ReglaNegocioException.class,
				() -> facade.crearReserva(solId, labMantId, BASE, BASE.plusHours(1), "Mantenimiento"));

		// P08: solicitante no puede aprobar
		assertThrows(AccesoDenegadoException.class, () -> facade.aprobarReserva(solId, rSolapada));

		// P09: cambio de estado, historial y notificaciones
		facade.finalizarReserva(respId, r1);
		facade.rechazarReserva(respId, rSolapada);
		List<HistorialReserva> historialR1 = reservaQry.consultarHistorial(solId, r1);
		assertEquals(List.of(EstadoReserva.APROBADA, EstadoReserva.FINALIZADA),
				historialR1.stream().map(HistorialReserva::estadoNuevo).toList());
		List<Notificacion> avisos = reservaQry.consultarNotificaciones(solId);
		assertEquals(List.of(EstadoReserva.APROBADA, EstadoReserva.APROBADA, EstadoReserva.RECHAZADA),
				avisos.stream().map(Notificacion::estadoReserva).toList());

		// P10: reportes con datos reales en PostgreSQL
		assertEquals(1L, reportes.generarReporteReservasPorEstado(adminId).get(EstadoReserva.FINALIZADA));
		assertEquals(3L, reportes.generarReporteReservasPorUsuario(adminId)
				.get(usuarios.buscarPorId(solId).orElseThrow()));
		assertEquals(2.0, reportes.generarReporteUtilizacion(adminId)
				.get(recursos.buscarPorId(salaId).orElseThrow()));
		List<Map.Entry<Recurso, Long>> masSolicitados = reportes.generarReporteRecursosMasSolicitados(adminId);
		assertEquals(salaId, masSolicitados.get(0).getKey().id());
		assertEquals(3L, masSolicitados.get(0).getValue());
	}

	@Test
	void conservaDatosEntreReiniciosDeLaAplicacion() throws IOException {
		// Primera ejecucion: crea reserva como Sofia (id 3) y la aprueba como Raul (id 2).
		String sesion1 = ejecutarConsola("""
				3
				2
				1
				1
				2026-12-03 08:00
				2026-12-03 10:00
				Laboratorio de arquitectura
				0
				3
				2
				2
				2
				1
				0
				0
				""");
		assertTrue(sesion1.contains("Reserva creada con id 1 (PENDIENTE)"));
		assertTrue(sesion1.contains("Reserva aprobada."));

		// Segunda ejecucion (reinicio completo con nuevas instancias en Main): los datos persisten.
		String sesion2 = ejecutarConsola("""
				3
				2
				6
				10
				1
				11
				0
				0
				""");
		assertTrue(sesion2.contains("Laboratorio de arquitectura"));
		assertTrue(sesion2.contains("PENDIENTE -> APROBADA"));
		assertTrue(sesion2.contains("Su reserva 1 fue APROBADA"));
	}

	@Test
	void inicializacionRepetidaNoDuplicaUsuariosNiRecursos() {
		InicializadorEsquemaPostgres init = new InicializadorEsquemaPostgres(conexion);
		init.inicializar();
		transaccion.ejecutar(() -> DatosDemo.cargar(usuarios, recursos));
		init.inicializar();
		transaccion.ejecutar(() -> DatosDemo.cargar(usuarios, recursos));
		transaccion.ejecutar(() -> DatosDemo.cargar(usuarios, recursos));

		assertEquals(4, usuarios.listar().size());
		assertEquals(5, recursos.listar().size());
	}

	@Test
	void haceRollbackDeReservaHistorialYNotificacionCuandoFallaUnObservador() {
		long respId = usuarios.guardar(new Usuario(0, "Raul", "r@u.edu", Rol.RESPONSABLE, true)).id();
		long solId = usuarios.guardar(new Usuario(0, "Sofia", "s@u.edu", Rol.SOLICITANTE, true)).id();
		long salaId = recursos.guardar(new Recurso(0, "Sala 1", TipoRecurso.SALA, "", "", EstadoRecurso.DISPONIBLE)).id();

		PublicadorReserva publicadorFallido = new PublicadorReserva(new RegistroHistorial(reservas));
		publicadorFallido.suscribir(new NotificadorReserva(notificaciones));
		publicadorFallido.suscribir(cambio -> {
			throw new IllegalStateException("Fallo simulado despues de guardar historial y aviso");
		});

		ReservaFacade facade = new ReservaFacade(new ControlAcceso(usuarios), recursos, reservas,
				new ValidadorDisponibilidad(reservas), publicadorFallido, transaccion);
		long reservaId = facade.crearReserva(solId, salaId, BASE, BASE.plusHours(2), "Prueba rollback");

		assertThrows(IllegalStateException.class, () -> facade.aprobarReserva(respId, reservaId));

		// Consulta con una conexion nueva: nada de la transaccion fallida pudo quedar confirmado.
		assertEquals(EstadoReserva.PENDIENTE, reservas.buscarPorId(reservaId).orElseThrow().estado());
		assertTrue(reservas.historialDe(reservaId).isEmpty());
		assertTrue(notificaciones.listarPorUsuario(solId).isEmpty());
	}

	@Test
	void exigeIntegridadReferencialYExclusionDeSolapamientosEnBaseDeDatos() {
		long solId = usuarios.guardar(new Usuario(0, "Sofia", "s@u.edu", Rol.SOLICITANTE, true)).id();
		long salaId = recursos.guardar(new Recurso(0, "Sala 1", TipoRecurso.SALA, "", "", EstadoRecurso.DISPONIBLE)).id();

		assertThrows(ReglaNegocioException.class, () -> reservas.guardar(
				new Reserva(0, 999L, salaId, BASE, BASE.plusHours(1), "FK usuario", EstadoReserva.PENDIENTE, BASE)));
		assertThrows(ReglaNegocioException.class, () -> reservas.guardar(
				new Reserva(0, solId, 999L, BASE, BASE.plusHours(1), "FK recurso", EstadoReserva.PENDIENTE, BASE)));
		assertThrows(ReglaNegocioException.class, () -> reservas.agregarHistorial(
				new HistorialReserva(0, 999L, EstadoReserva.PENDIENTE, EstadoReserva.APROBADA, BASE, solId)));
		assertThrows(ReglaNegocioException.class, () -> notificaciones.guardar(
				new Notificacion(0, solId, 999L, "FK reserva", BASE, EstadoReserva.APROBADA)));

		// Restriccion GiST directa en PostgreSQL impide dos APROBADAS solapadas incluso sin pasar por Validador.
		reservas.guardar(new Reserva(0, solId, salaId, BASE, BASE.plusHours(2), "Primera", EstadoReserva.APROBADA, BASE));
		assertThrows(ReglaNegocioException.class, () -> reservas.guardar(
				new Reserva(0, solId, salaId, BASE.plusHours(1), BASE.plusHours(3), "Solapada", EstadoReserva.APROBADA, BASE)));

		// ON DELETE RESTRICT impide borrar un usuario con reservas asociadas.
		assertThrows(ReglaNegocioException.class, () -> conexion.actualizar("DELETE FROM usuario WHERE id = ?",
				ps -> ps.setLong(1, solId)));
	}

	@Test
	void renombrarRecursoDeDemostracionNoLoRecreaAlReiniciar() throws IOException {
		// Primera ejecucion siembra los 5 recursos demo; luego el admin (1) renombra el recurso 1.
		String sesion1 = ejecutarConsola("""
				1
				1
				5
				1
				Sala 101 Renovada
				1
				40 puestos
				Bloque A
				0
				0
				""");
		assertTrue(sesion1.contains("Recurso modificado."));

		// Reinicio: consultar recursos no debe recrear "Sala 101".
		String sesion2 = ejecutarConsola("""
				1
				1
				7
				0
				0
				""");
		assertTrue(sesion2.contains("1. Sala 101 Renovada"));
		assertEquals(5, recursos.listar().size());
	}

	@Test
	void gestionaErroresDeLongitudEnConsolaSinTerminarLaAplicacion() throws IOException {
		String nombreLargo = "A".repeat(200);
		String motivoLargo = "M".repeat(600);
		String salida = ejecutarConsola("""
				1
				1
				1
				%s
				largo@unireserva.edu
				2
				0
				3
				3
				2
				1
				1
				2026-12-04 08:00
				2026-12-04 10:00
				%s
				1
				1
				2026-12-04 08:00
				2026-12-04 10:00
				Reserva valida tras error
				0
				0
				""".formatted(nombreLargo, motivoLargo));

		String error = "Error: El texto ingresado supera la longitud maxima permitida";
		assertEquals(2, salida.split(error, -1).length - 1);
		assertTrue(salida.contains(" (PENDIENTE)"));
		assertEquals(4, usuarios.listar().size());
		assertEquals(1, reservas.listar().size());
		assertTrue(salida.contains("Hasta luego."));
	}

	@Test
	void fallaExplicitamenteSinRespaldoEnMemoriaSiFallaLaConexion() {
		ConfiguracionPostgres invalida = new ConfiguracionPostgres(
				"jdbc:postgresql://localhost:59999/inexistente", "invalido", "invalido");
		assertThrows(PersistenciaException.class,
				() -> Main.armarPostgres(new BufferedReader(new StringReader("0\n")),
						new PrintStream(new ByteArrayOutputStream()), invalida));
	}

	private String ejecutarConsola(String teclado) throws IOException {
		ByteArrayOutputStream salida = new ByteArrayOutputStream();
		Main.armarPostgres(new BufferedReader(new StringReader(teclado)), new PrintStream(salida), config).ejecutar();
		return salida.toString();
	}
}
