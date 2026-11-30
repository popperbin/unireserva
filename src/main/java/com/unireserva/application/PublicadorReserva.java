package com.unireserva.application;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Sujeto en el patron Observer.
 * Recibe RegistroHistorial obligatoriamente en el constructor para garantizar
 * que el historial se registre siempre antes de cualquier observador adicional.
 */
public class PublicadorReserva {

	private final RegistroHistorial historial;
	private final List<ObservadorReserva> suscriptores = new ArrayList<>();

	public PublicadorReserva(RegistroHistorial historial) {
		this.historial = Objects.requireNonNull(historial, "El historial es obligatorio");
	}

	public void suscribir(ObservadorReserva observador) {
		if (observador != null && !suscriptores.contains(observador)) {
			suscriptores.add(observador);
		}
	}

	public void publicar(CambioEstado cambio) {
		historial.alCambiar(cambio);
		for (ObservadorReserva observador : suscriptores) {
			observador.alCambiar(cambio);
		}
	}
}
