package com.unireserva.consola;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Utilitario de lectura de consola para desacoplar el parsing de la lógica de menús.
 */
public class Entrada {

	private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
	private final BufferedReader lector;
	private final PrintStream salida;

	public Entrada(BufferedReader lector, PrintStream salida) {
		this.lector = lector;
		this.salida = salida;
	}

	public String leerCadena(String prompt) throws IOException {
		salida.print(prompt + ": ");
		String linea = lector.readLine();
		if (linea == null) {
			return "";
		}
		return linea.replace("\uFEFF", "").trim();
	}

	public long leerLong(String prompt) throws IOException {
		while (true) {
			String texto = leerCadena(prompt);
			try {
				return Long.parseLong(texto);
			} catch (NumberFormatException e) {
				salida.println("Debe ingresar un numero valido.");
			}
		}
	}

	public LocalDateTime leerFechaHora(String prompt) throws IOException {
		while (true) {
			salida.println(prompt + " (Formato: aaaa-MM-dd HH:mm, ej: 2026-12-01 08:00)");
			String texto = leerCadena("> ");
			try {
				return LocalDateTime.parse(texto, FORMATO_FECHA);
			} catch (DateTimeParseException e) {
				salida.println("Formato invalido. Intente nuevamente.");
			}
		}
	}
}
