package com.unireserva.infrastructure.postgresql;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import com.unireserva.application.UsuarioRepository;
import com.unireserva.domain.ReglaNegocioException;
import com.unireserva.domain.Rol;
import com.unireserva.domain.Usuario;

/** Implementacion JDBC sobre PostgreSQL del repositorio de usuarios. */
public class UsuarioRepositoryPostgres implements UsuarioRepository {

	private final ConexionPostgres conexion;

	public UsuarioRepositoryPostgres(ConexionPostgres conexion) {
		this.conexion = conexion;
	}

	@Override
	public Usuario guardar(Usuario u) {
		if (u.id() == 0) {
			long id = conexion.insertarDevolviendoId(
					"INSERT INTO usuario (nombre, correo, rol, activo) VALUES (?, ?, ?, ?) RETURNING id",
					ps -> {
						ps.setString(1, u.nombre());
						ps.setString(2, u.correo());
						ps.setString(3, u.rol().name());
						ps.setBoolean(4, u.activo());
					});
			return new Usuario(id, u.nombre(), u.correo(), u.rol(), u.activo());
		}
		int filas = conexion.actualizar(
				"UPDATE usuario SET nombre = ?, correo = ?, rol = ?, activo = ? WHERE id = ?",
				ps -> {
					ps.setString(1, u.nombre());
					ps.setString(2, u.correo());
					ps.setString(3, u.rol().name());
					ps.setBoolean(4, u.activo());
					ps.setLong(5, u.id());
				});
		if (filas == 0)
			throw new ReglaNegocioException("El usuario " + u.id() + " no existe");
		return u;
	}

	@Override
	public Optional<Usuario> buscarPorId(long id) {
		return conexion.buscarUno(
				"SELECT id, nombre, correo, rol, activo FROM usuario WHERE id = ?",
				ps -> ps.setLong(1, id),
				UsuarioRepositoryPostgres::mapear);
	}

	@Override
	public List<Usuario> listar() {
		return conexion.listar(
				"SELECT id, nombre, correo, rol, activo FROM usuario ORDER BY id ASC",
				ps -> {},
				UsuarioRepositoryPostgres::mapear);
	}

	private static Usuario mapear(ResultSet rs) throws SQLException {
		return new Usuario(
				rs.getLong("id"),
				rs.getString("nombre"),
				rs.getString("correo"),
				Rol.valueOf(rs.getString("rol")),
				rs.getBoolean("activo"));
	}
}
