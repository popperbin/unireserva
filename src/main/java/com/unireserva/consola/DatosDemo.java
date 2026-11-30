package com.unireserva.consola;

import com.unireserva.application.RecursoRepository;
import com.unireserva.application.UsuarioRepository;
import com.unireserva.domain.EstadoRecurso;
import com.unireserva.domain.Recurso;
import com.unireserva.domain.Rol;
import com.unireserva.domain.TipoRecurso;
import com.unireserva.domain.Usuario;

/**
 * Carga de datos de demostracion acordada (§4, seccion 4).
 * Crea 1 administrador, 1 responsable, 2 solicitantes y recursos ficticios.
 */
public final class DatosDemo {

	private DatosDemo() {}

	public static void cargar(UsuarioRepository usuarios, RecursoRepository recursos) {
		usuarios.guardar(new Usuario(0, "Mateo Avellaneda", "mateo@universidad.edu.co", Rol.ADMINISTRADOR, true));
		usuarios.guardar(new Usuario(0, "Nicolain de Castro", "nicolain@universidad.edu.co", Rol.RESPONSABLE, true));
		usuarios.guardar(new Usuario(0, "Carlos Perez", "carlos@universidad.edu.co", Rol.SOLICITANTE, true));
		usuarios.guardar(new Usuario(0, "Ana Gomez", "ana@universidad.edu.co", Rol.SOLICITANTE, true));

		recursos.guardar(new Recurso(0, "Auditorio Mayor", TipoRecurso.AUDITORIO, "Capacidad 200 personas con audio", "Edificio Central Piso 1", EstadoRecurso.DISPONIBLE));
		recursos.guardar(new Recurso(0, "Sala de Juntas 1", TipoRecurso.SALA, "Mesa ejecutiva para 12 personas", "Edificio Administrativo Piso 2", EstadoRecurso.DISPONIBLE));
		recursos.guardar(new Recurso(0, "Laboratorio de Computo A", TipoRecurso.LABORATORIO, "30 equipos Core i7", "Bloque Ingenieria Piso 3", EstadoRecurso.DISPONIBLE));
		recursos.guardar(new Recurso(0, "Proyector Laser Epson", TipoRecurso.PROYECTOR, "Full HD HDMI/Wireless", "Prestamo Audiovisuales", EstadoRecurso.DISPONIBLE));
		recursos.guardar(new Recurso(0, "Vehiculo Institucional 1", TipoRecurso.VEHICULO, "Camioneta 4x4", "Parqueadero Principal", EstadoRecurso.MANTENIMIENTO));
	}
}
