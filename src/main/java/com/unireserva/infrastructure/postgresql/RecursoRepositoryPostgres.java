package com.unireserva.infrastructure.postgresql;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import com.unireserva.application.RecursoRepository;
import com.unireserva.domain.EstadoRecurso;
import com.unireserva.domain.Recurso;
import com.unireserva.domain.ReglaNegocioException;
import com.unireserva.domain.TipoRecurso;

/** Implementacion JDBC sobre PostgreSQL del repositorio de recursos. */
public class RecursoRepositoryPostgres implements RecursoRepository {

	private final ConexionPostgres conexion;

	public RecursoRepositoryPostgres(ConexionPostgres conexion) {
		this.conexion = conexion;
	}

	@Override
	public Recurso guardar(Recurso r) {
		String descripcion = r.descripcion() != null ? r.descripcion() : "";
		String ubicacion = r.ubicacion() != null ? r.ubicacion() : "";
		if (r.id() == 0) {
			long id = conexion.insertarDevolviendoId(
					"INSERT INTO recurso (nombre, tipo, descripcion, ubicacion, estado) VALUES (?, ?, ?, ?, ?) RETURNING id",
					ps -> {
						ps.setString(1, r.nombre());
						ps.setString(2, r.tipo().name());
						ps.setString(3, descripcion);
						ps.setString(4, ubicacion);
						ps.setString(5, r.estado().name());
					});
			return new Recurso(id, r.nombre(), r.tipo(), descripcion, ubicacion, r.estado());
		}
		int filas = conexion.actualizar(
				"UPDATE recurso SET nombre = ?, tipo = ?, descripcion = ?, ubicacion = ?, estado = ? WHERE id = ?",
				ps -> {
					ps.setString(1, r.nombre());
					ps.setString(2, r.tipo().name());
					ps.setString(3, descripcion);
					ps.setString(4, ubicacion);
					ps.setString(5, r.estado().name());
					ps.setLong(6, r.id());
				});
		if (filas == 0)
			throw new ReglaNegocioException("El recurso " + r.id() + " no existe");
		return new Recurso(r.id(), r.nombre(), r.tipo(), descripcion, ubicacion, r.estado());
	}

	@Override
	public Optional<Recurso> buscarPorId(long id) {
		return conexion.buscarUno(
				"SELECT id, nombre, tipo, descripcion, ubicacion, estado FROM recurso WHERE id = ?",
				ps -> ps.setLong(1, id),
				RecursoRepositoryPostgres::mapear);
	}

	@Override
	public List<Recurso> listar() {
		return conexion.listar(
				"SELECT id, nombre, tipo, descripcion, ubicacion, estado FROM recurso ORDER BY id ASC",
				ps -> {},
				RecursoRepositoryPostgres::mapear);
	}

	private static Recurso mapear(ResultSet rs) throws SQLException {
		return new Recurso(
				rs.getLong("id"),
				rs.getString("nombre"),
				TipoRecurso.valueOf(rs.getString("tipo")),
				rs.getString("descripcion"),
				rs.getString("ubicacion"),
				EstadoRecurso.valueOf(rs.getString("estado")));
	}
}
