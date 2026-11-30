package com.unireserva.application;

import java.time.Duration;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.unireserva.domain.EstadoReserva;
import com.unireserva.domain.Recurso;
import com.unireserva.domain.Reserva;
import com.unireserva.domain.Rol;
import com.unireserva.domain.Usuario;

/**
 * Cuatro reportes solicitados por el enunciado (§4.6, seccion 5):
 * 1. Reservas por estado
 * 2. Reservas por usuario
 * 3. Horas de utilizacion (reservas FINALIZADAS por recurso)
 * 4. Recursos mas solicitados (orden descendente)
 */
public class ReporteConsultas {

	private final ControlAcceso controlAcceso;
	private final ReservaRepository reservas;
	private final UsuarioRepository usuarios;
	private final RecursoRepository recursos;

	public ReporteConsultas(ControlAcceso controlAcceso, ReservaRepository reservas,
			UsuarioRepository usuarios, RecursoRepository recursos) {
		this.controlAcceso = controlAcceso;
		this.reservas = reservas;
		this.usuarios = usuarios;
		this.recursos = recursos;
	}

	public Map<EstadoReserva, Long> generarReporteReservasPorEstado(long actorId) {
		controlAcceso.exigir(actorId, Rol.ADMINISTRADOR, Rol.RESPONSABLE);
		Map<EstadoReserva, Long> mapa = new LinkedHashMap<>();
		for (EstadoReserva estado : EstadoReserva.values()) {
			mapa.put(estado, 0L);
		}
		for (Reserva r : reservas.listar()) {
			mapa.put(r.estado(), mapa.get(r.estado()) + 1);
		}
		return mapa;
	}

	public Map<Usuario, Long> generarReporteReservasPorUsuario(long actorId) {
		controlAcceso.exigir(actorId, Rol.ADMINISTRADOR, Rol.RESPONSABLE);
		Map<Long, Long> conteoPorId = reservas.listar().stream()
				.collect(Collectors.groupingBy(Reserva::usuarioId, Collectors.counting()));

		Map<Usuario, Long> resultado = new LinkedHashMap<>();
		for (Usuario u : usuarios.listar()) {
			resultado.put(u, conteoPorId.getOrDefault(u.id(), 0L));
		}
		return resultado;
	}

	public Map<Recurso, Double> generarReporteUtilizacion(long actorId) {
		controlAcceso.exigir(actorId, Rol.ADMINISTRADOR, Rol.RESPONSABLE);
		Map<Long, Double> horasPorRecurso = new LinkedHashMap<>();
		for (Reserva r : reservas.listar()) {
			if (r.estado() == EstadoReserva.FINALIZADA) {
				double horas = Duration.between(r.fechaInicio(), r.fechaFin()).toMinutes() / 60.0;
				horasPorRecurso.merge(r.recursoId(), horas, Double::sum);
			}
		}

		Map<Recurso, Double> resultado = new LinkedHashMap<>();
		for (Recurso rec : recursos.listar()) {
			resultado.put(rec, horasPorRecurso.getOrDefault(rec.id(), 0.0));
		}
		return resultado;
	}

	public List<Map.Entry<Recurso, Long>> generarReporteRecursosMasSolicitados(long actorId) {
		controlAcceso.exigir(actorId, Rol.ADMINISTRADOR, Rol.RESPONSABLE);
		Map<Long, Long> solicitudesPorRecurso = reservas.listar().stream()
				.collect(Collectors.groupingBy(Reserva::recursoId, Collectors.counting()));

		Map<Recurso, Long> mapa = new LinkedHashMap<>();
		for (Recurso rec : recursos.listar()) {
			mapa.put(rec, solicitudesPorRecurso.getOrDefault(rec.id(), 0L));
		}

		return mapa.entrySet().stream()
				.sorted(Map.Entry.<Recurso, Long>comparingByValue().reversed()
						.thenComparing(e -> e.getKey().nombre()))
				.toList();
	}
}
