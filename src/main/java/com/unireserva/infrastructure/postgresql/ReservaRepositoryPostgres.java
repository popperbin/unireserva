package com.unireserva.infrastructure.postgresql;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

import com.unireserva.application.ReservaRepository;
import com.unireserva.domain.EstadoReserva;
import com.unireserva.domain.HistorialReserva;
import com.unireserva.domain.ReglaNegocioException;
import com.unireserva.domain.Reserva;

/** Implementacion JDBC sobre PostgreSQL del repositorio de reservas y su historial. */
public class ReservaRepositoryPostgres implements ReservaRepository {

	private final ConexionPostgres conexion;

	public ReservaRepositoryPostgres(ConexionPostgres conexion) {
		this.conexion = conexion;
	}

	@Override
	public Reserva guardar(Reserva r) {
		if (r.id() == 0) {
			long id = conexion.insertarDevolviendoId(
					"INSERT INTO reserva (usuario_id, recurso_id, fecha_inicio, fecha_fin, motivo, estado, fecha_creacion) "
							+ "VALUES (?, ?, ?, ?, ?, ?, ?) RETURNING id",
					ps -> {
						ps.setLong(1, r.usuarioId());
						ps.setLong(2, r.recursoId());
						ps.setTimestamp(3, Timestamp.valueOf(r.fechaInicio()));
						ps.setTimestamp(4, Timestamp.valueOf(r.fechaFin()));
						ps.setString(5, r.motivo());
						ps.setString(6, r.estado().name());
						ps.setTimestamp(7, Timestamp.valueOf(r.fechaCreacion()));
					});
			return new Reserva(id, r.usuarioId(), r.recursoId(), r.fechaInicio(), r.fechaFin(), r.motivo(),
					r.estado(), r.fechaCreacion());
		}
		int filas = conexion.actualizar(
				"UPDATE reserva SET usuario_id = ?, recurso_id = ?, fecha_inicio = ?, fecha_fin = ?, "
						+ "motivo = ?, estado = ?, fecha_creacion = ? WHERE id = ?",
				ps -> {
					ps.setLong(1, r.usuarioId());
					ps.setLong(2, r.recursoId());
					ps.setTimestamp(3, Timestamp.valueOf(r.fechaInicio()));
					ps.setTimestamp(4, Timestamp.valueOf(r.fechaFin()));
					ps.setString(5, r.motivo());
					ps.setString(6, r.estado().name());
					ps.setTimestamp(7, Timestamp.valueOf(r.fechaCreacion()));
					ps.setLong(8, r.id());
				});
		if (filas == 0)
			throw new ReglaNegocioException("La reserva " + r.id() + " no existe");
		return r;
	}

	@Override
	public Optional<Reserva> buscarPorId(long id) {
		return conexion.buscarUno(
				"SELECT id, usuario_id, recurso_id, fecha_inicio, fecha_fin, motivo, estado, fecha_creacion "
						+ "FROM reserva WHERE id = ?",
				ps -> ps.setLong(1, id),
				ReservaRepositoryPostgres::mapearReserva);
	}

	@Override
	public List<Reserva> listar() {
		return conexion.listar(
				"SELECT id, usuario_id, recurso_id, fecha_inicio, fecha_fin, motivo, estado, fecha_creacion "
						+ "FROM reserva ORDER BY id ASC",
				ps -> {},
				ReservaRepositoryPostgres::mapearReserva);
	}

	@Override
	public HistorialReserva agregarHistorial(HistorialReserva h) {
		long id = conexion.insertarDevolviendoId(
				"INSERT INTO historial_reserva (reserva_id, estado_anterior, estado_nuevo, fecha_cambio, usuario_responsable_id) "
						+ "VALUES (?, ?, ?, ?, ?) RETURNING id",
				ps -> {
					ps.setLong(1, h.reservaId());
					ps.setString(2, h.estadoAnterior().name());
					ps.setString(3, h.estadoNuevo().name());
					ps.setTimestamp(4, Timestamp.valueOf(h.fechaCambio()));
					ps.setLong(5, h.usuarioResponsableId());
				});
		return new HistorialReserva(id, h.reservaId(), h.estadoAnterior(), h.estadoNuevo(), h.fechaCambio(),
				h.usuarioResponsableId());
	}

	@Override
	public List<HistorialReserva> historialDe(long reservaId) {
		return conexion.listar(
				"SELECT id, reserva_id, estado_anterior, estado_nuevo, fecha_cambio, usuario_responsable_id "
						+ "FROM historial_reserva WHERE reserva_id = ? ORDER BY id ASC",
				ps -> ps.setLong(1, reservaId),
				ReservaRepositoryPostgres::mapearHistorial);
	}

	private static Reserva mapearReserva(ResultSet rs) throws SQLException {
		return new Reserva(
				rs.getLong("id"),
				rs.getLong("usuario_id"),
				rs.getLong("recurso_id"),
				rs.getTimestamp("fecha_inicio").toLocalDateTime(),
				rs.getTimestamp("fecha_fin").toLocalDateTime(),
				rs.getString("motivo"),
				EstadoReserva.valueOf(rs.getString("estado")),
				rs.getTimestamp("fecha_creacion").toLocalDateTime());
	}

	private static HistorialReserva mapearHistorial(ResultSet rs) throws SQLException {
		return new HistorialReserva(
				rs.getLong("id"),
				rs.getLong("reserva_id"),
				EstadoReserva.valueOf(rs.getString("estado_anterior")),
				EstadoReserva.valueOf(rs.getString("estado_nuevo")),
				rs.getTimestamp("fecha_cambio").toLocalDateTime(),
				rs.getLong("usuario_responsable_id"));
	}
}
