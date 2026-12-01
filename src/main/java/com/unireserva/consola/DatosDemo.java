package com.unireserva.consola;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.unireserva.application.RecursoRepository;
import com.unireserva.application.UsuarioRepository;
import com.unireserva.domain.EstadoRecurso;
import com.unireserva.domain.Recurso;
import com.unireserva.domain.Rol;
import com.unireserva.domain.TipoRecurso;
import com.unireserva.domain.Usuario;

/**
 * Datos iniciales de demostracion: se cargan de forma idempotente al iniciar para no duplicar
 * usuarios ni recursos en ejecuciones repetidas sobre PostgreSQL.
 */
public class DatosDemo {

	/** Devuelve la lista de usuarios de demostracion con su id real para entrar al menu. */
	public static String cargar(UsuarioRepository usuarios, RecursoRepository recursos) {
		Map<String, Usuario> existentesPorCorreo = usuarios.listar().stream()
				.collect(Collectors.toMap(u -> u.correo().toLowerCase(Locale.ROOT), Function.identity(), (a, b) -> a));

		List<Usuario> demoUsuarios = Stream.of(
				new Usuario(0, "Ana Admin", "admin@unireserva.edu", Rol.ADMINISTRADOR, true),
				new Usuario(0, "Raul Responsable", "responsable@unireserva.edu", Rol.RESPONSABLE, true),
				new Usuario(0, "Sofia Solicitante", "sofia@unireserva.edu", Rol.SOLICITANTE, true),
				new Usuario(0, "Lucas Solicitante", "lucas@unireserva.edu", Rol.SOLICITANTE, true))
				.map(u -> {
					Usuario existente = existentesPorCorreo.get(u.correo().toLowerCase(Locale.ROOT));
					return existente != null ? existente : usuarios.guardar(u);
				})
				.toList();

		Set<String> recursosExistentes = recursos.listar().stream()
				.map(r -> r.nombre().toLowerCase(Locale.ROOT))
				.collect(Collectors.toSet());

		Stream.of(
				new Recurso(0, "Sala 101", TipoRecurso.SALA, "30 puestos", "Bloque A", EstadoRecurso.DISPONIBLE),
				new Recurso(0, "Laboratorio de redes", TipoRecurso.LABORATORIO, "20 equipos", "Bloque B", EstadoRecurso.DISPONIBLE),
				new Recurso(0, "Proyector 3", TipoRecurso.PROYECTOR, "HDMI", "Bodega", EstadoRecurso.DISPONIBLE),
				new Recurso(0, "Auditorio principal", TipoRecurso.AUDITORIO, "200 puestos", "Edificio central", EstadoRecurso.DISPONIBLE),
				new Recurso(0, "Portatil 12", TipoRecurso.EQUIPO_COMPUTO, "En revision", "Soporte", EstadoRecurso.MANTENIMIENTO))
				.filter(r -> !recursosExistentes.contains(r.nombre().toLowerCase(Locale.ROOT)))
				.forEach(recursos::guardar);

		return "Usuarios de demostracion: " + demoUsuarios.stream()
				.map(u -> u.id() + " " + u.nombre() + " (" + u.rol() + ")").collect(Collectors.joining(", "));
	}
}
