package com.unireserva.infrastructure.postgresql;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;

import com.unireserva.application.NotificacionRepository;
import com.unireserva.domain.EstadoReserva;
import com.unireserva.domain.Notificacion;

/** Implementacion JDBC sobre PostgreSQL del repositorio de notificaciones. */
public class NotificacionRepositoryPostgres implements NotificacionRepository {

	private final ConexionPostgres conexion;

	public NotificacionRepositoryPostgres(ConexionPostgres conexion) {
		this.conexion = conexion;
	}

	@Override
	public Notificacion guardar(Notificacion n) {
		long id = conexion.insertarDevolviendoId(
				"INSERT INTO notificacion (usuario_id, reserva_id, mensaje, fecha, estado_reserva) "
						+ "VALUES (?, ?, ?, ?, ?) RETURNING id",
				ps -> {
					ps.setLong(1, n.usuarioId());
					ps.setLong(2, n.reservaId());
					ps.setString(3, n.mensaje());
					ps.setTimestamp(4, Timestamp.valueOf(n.fecha()));
					ps.setString(5, n.estadoReserva().name());
				});
		return new Notificacion(id, n.usuarioId(), n.reservaId(), n.mensaje(), n.fecha(), n.estadoReserva());
	}

	@Override
	public List<Notificacion> listarPorUsuario(long usuarioId) {
		return conexion.listar(
				"SELECT id, usuario_id, reserva_id, mensaje, fecha, estado_reserva "
						+ "FROM notificacion WHERE usuario_id = ? ORDER BY id ASC",
				ps -> ps.setLong(1, usuarioId),
				NotificacionRepositoryPostgres::mapear);
	}

	private static Notificacion mapear(ResultSet rs) throws SQLException {
		return new Notificacion(
				rs.getLong("id"),
				rs.getLong("usuario_id"),
				rs.getLong("reserva_id"),
				rs.getString("mensaje"),
				rs.getTimestamp("fecha").toLocalDateTime(),
				EstadoReserva.valueOf(rs.getString("estado_reserva")));
	}
}
