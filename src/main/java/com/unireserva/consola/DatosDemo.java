package com.unireserva.consola;

import java.util.List;
import java.util.Locale;
import java.util.Set;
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
 * Datos iniciales de demostracion: solo se siembran cuando el repositorio esta vacio, de modo
 * que renombrar o modificar registros existentes nunca recrea los originales al reiniciar.
 */
public class DatosDemo {

	private static final Set<String> CORREOS_DEMO = Set.of(
			"admin@unireserva.edu",
			"responsable@unireserva.edu",
			"sofia@unireserva.edu",
			"lucas@unireserva.edu");

	/** Devuelve la lista de usuarios de demostracion con su id real para entrar al menu. */
	public static String cargar(UsuarioRepository usuarios, RecursoRepository recursos) {
		List<Usuario> usuariosExistentes = usuarios.listar();
		List<Usuario> demoUsuarios;
		if (usuariosExistentes.isEmpty()) {
			demoUsuarios = Stream.of(
					new Usuario(0, "Ana Admin", "admin@unireserva.edu", Rol.ADMINISTRADOR, true),
					new Usuario(0, "Raul Responsable", "responsable@unireserva.edu", Rol.RESPONSABLE, true),
					new Usuario(0, "Sofia Solicitante", "sofia@unireserva.edu", Rol.SOLICITANTE, true),
					new Usuario(0, "Lucas Solicitante", "lucas@unireserva.edu", Rol.SOLICITANTE, true))
					.map(usuarios::guardar)
					.toList();
		} else {
			List<Usuario> coincidentes = usuariosExistentes.stream()
					.filter(u -> CORREOS_DEMO.contains(u.correo().toLowerCase(Locale.ROOT)))
					.toList();
			demoUsuarios = coincidentes.isEmpty()
					? usuariosExistentes.stream().limit(4).toList()
					: coincidentes;
		}

		if (recursos.listar().isEmpty()) {
			Stream.of(
					new Recurso(0, "Sala 101", TipoRecurso.SALA, "30 puestos", "Bloque A", EstadoRecurso.DISPONIBLE),
					new Recurso(0, "Laboratorio de redes", TipoRecurso.LABORATORIO, "20 equipos", "Bloque B", EstadoRecurso.DISPONIBLE),
					new Recurso(0, "Proyector 3", TipoRecurso.PROYECTOR, "HDMI", "Bodega", EstadoRecurso.DISPONIBLE),
					new Recurso(0, "Auditorio principal", TipoRecurso.AUDITORIO, "200 puestos", "Edificio central", EstadoRecurso.DISPONIBLE),
					new Recurso(0, "Portatil 12", TipoRecurso.EQUIPO_COMPUTO, "En revision", "Soporte", EstadoRecurso.MANTENIMIENTO))
					.forEach(recursos::guardar);
		}

		return "Usuarios de demostracion: " + demoUsuarios.stream()
				.map(u -> u.id() + " " + u.nombre() + " (" + u.rol() + ")").collect(Collectors.joining(", "));
	}
}
