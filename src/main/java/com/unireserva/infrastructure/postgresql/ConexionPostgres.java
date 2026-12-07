package com.unireserva.infrastructure.postgresql;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

import com.unireserva.domain.ReglaNegocioException;

/**
 * Administra conexiones JDBC a PostgreSQL y la conexion activa en ThreadLocal durante una transaccion.
 */
public class ConexionPostgres {

	@FunctionalInterface
	public interface SqlFuncion<T, R> {
		R aplicar(T valor) throws SQLException;
	}

	@FunctionalInterface
	public interface SqlConsumidor<T> {
		void aceptar(T valor) throws SQLException;
	}

	private final ConfiguracionPostgres configuracion;
	private final ThreadLocal<Connection> conexionTransaccional = new ThreadLocal<>();
	private final ThreadLocal<Integer> profundidad = ThreadLocal.withInitial(() -> 0);

	public ConexionPostgres(ConfiguracionPostgres configuracion) {
		this.configuracion = configuracion;
	}

	public <T> T usarConexion(SqlFuncion<Connection, T> accion) {
		Connection activa = conexionTransaccional.get();
		if (activa != null) {
			try {
				return accion.aplicar(activa);
			} catch (SQLException e) {
				throw traducirSqlException(e);
			}
		}
		try (Connection conn = abrirConexion()) {
			return accion.aplicar(conn);
		} catch (SQLException e) {
			throw traducirSqlException(e);
		}
	}

	public long insertarDevolviendoId(String sql, SqlConsumidor<PreparedStatement> parametros) {
		return usarConexion(conn -> {
			try (PreparedStatement ps = conn.prepareStatement(sql)) {
				parametros.aceptar(ps);
				try (ResultSet rs = ps.executeQuery()) {
					if (!rs.next())
						throw new PersistenciaException("PostgreSQL no devolvio el id generado");
					return rs.getLong(1);
				}
			}
		});
	}

	public int actualizar(String sql, SqlConsumidor<PreparedStatement> parametros) {
		return usarConexion(conn -> {
			try (PreparedStatement ps = conn.prepareStatement(sql)) {
				parametros.aceptar(ps);
				return ps.executeUpdate();
			}
		});
	}

	public <T> Optional<T> buscarUno(String sql, SqlConsumidor<PreparedStatement> parametros,
			SqlFuncion<ResultSet, T> mapeador) {
		return usarConexion(conn -> {
			try (PreparedStatement ps = conn.prepareStatement(sql)) {
				parametros.aceptar(ps);
				try (ResultSet rs = ps.executeQuery()) {
					return rs.next() ? Optional.of(mapeador.aplicar(rs)) : Optional.empty();
				}
			}
		});
	}

	public <T> List<T> listar(String sql, SqlConsumidor<PreparedStatement> parametros,
			SqlFuncion<ResultSet, T> mapeador) {
		return usarConexion(conn -> {
			try (PreparedStatement ps = conn.prepareStatement(sql)) {
				parametros.aceptar(ps);
				try (ResultSet rs = ps.executeQuery()) {
					List<T> resultados = new ArrayList<>();
					while (rs.next())
						resultados.add(mapeador.aplicar(rs));
					return List.copyOf(resultados);
				}
			}
		});
	}

	public <T> T enTransaccion(Supplier<T> accion) {
		if (conexionTransaccional.get() != null) {
			profundidad.set(profundidad.get() + 1);
			try {
				return accion.get();
			} finally {
				profundidad.set(profundidad.get() - 1);
			}
		}
		Connection conn = null;
		boolean autoCommitOriginal = true;
		try {
			conn = abrirConexion();
			autoCommitOriginal = conn.getAutoCommit();
			conn.setAutoCommit(false);
			conexionTransaccional.set(conn);
			profundidad.set(1);
			T resultado = accion.get();
			conn.commit();
			return resultado;
		} catch (RuntimeException | Error e) {
			revertirSilenciosamente(conn, e);
			throw e;
		} catch (SQLException e) {
			revertirSilenciosamente(conn, e);
			throw traducirSqlException(e);
		} finally {
			conexionTransaccional.remove();
			profundidad.remove();
			cerrarTransaccional(conn, autoCommitOriginal);
		}
	}

	private Connection abrirConexion() throws SQLException {
		try {
			return DriverManager.getConnection(configuracion.url(), configuracion.usuario(), configuracion.contrasena());
		} catch (SQLException e) {
			String indicacion = switch (e.getSQLState()) {
				case "28P01", "28000" -> "Revisa UNIRESERVA_DB_USER, UNIRESERVA_DB_PASSWORD y el acceso del usuario.";
				case "3D000" -> "La base de datos no existe. Creala o corrige UNIRESERVA_DB_URL.";
				case "42501" -> "El usuario no tiene permiso para conectarse a la base de datos.";
				case "08001", "08006", "57P03" -> "Verifica que el servidor este activo y revisa el host y puerto en UNIRESERVA_DB_URL.";
				case null, default -> "Revisa UNIRESERVA_DB_URL, UNIRESERVA_DB_USER y UNIRESERVA_DB_PASSWORD.";
			};
			throw new PersistenciaException(
					"No se pudo conectar a PostgreSQL. " + indicacion
							+ " Configura la conexion en .env o como variables de entorno. Consulta el README.",
					e);
		}
	}

	private static void revertirSilenciosamente(Connection conn, Throwable original) {
		if (conn == null)
			return;
		try {
			conn.rollback();
		} catch (SQLException rollbackError) {
			original.addSuppressed(rollbackError);
		}
	}

	private static void cerrarTransaccional(Connection conn, boolean autoCommitOriginal) {
		if (conn == null)
			return;
		try {
			conn.setAutoCommit(autoCommitOriginal);
		} catch (SQLException ignored) {
		}
		try {
			conn.close();
		} catch (SQLException ignored) {
		}
	}

	public static RuntimeException traducirSqlException(SQLException e) {
		String estado = e.getSQLState();
		if ("23P01".equals(estado))
			return new ReglaNegocioException("El recurso ya tiene una reserva aprobada en ese horario");
		if ("23505".equals(estado))
			return new ReglaNegocioException("Registro duplicado: ya existe un valor unico equivalente");
		if ("23503".equals(estado) || "23001".equals(estado))
			return new ReglaNegocioException("Referencia invalida: el registro relacionado no existe o esta en uso");
		if ("22001".equals(estado))
			return new ReglaNegocioException("El texto ingresado supera la longitud maxima permitida");
		if ("23514".equals(estado))
			return new ReglaNegocioException("Los datos incumplen una restriccion de integridad");
		return new PersistenciaException("Error de persistencia en PostgreSQL: " + e.getMessage(), e);
	}
}
