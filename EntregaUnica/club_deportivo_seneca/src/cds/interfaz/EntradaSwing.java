package cds.interfaz;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.function.Function;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import cds.ReglaNegocioException;
import cds.consola.Entrada;

public class EntradaSwing extends Entrada {
	private JFrame ventana;

	public EntradaSwing(JFrame ventana) {
		super();
		this.ventana = ventana;
	}


	private String pedir(String mensaje) throws ReglaNegocioException {
		DialogoEntrada dialogo = new DialogoEntrada(ventana, mensaje, null);
		dialogo.setVisible(true); 
		if (dialogo.getRespuesta() == null) {
			throw new ReglaNegocioException("Operacion cancelada");
		}
		return dialogo.getRespuesta();
	}


	private int pedirOpcion(String mensaje, String[] opciones) throws ReglaNegocioException {
		DialogoEntrada dialogo = new DialogoEntrada(ventana, mensaje, opciones);
		dialogo.setVisible(true);
		if (dialogo.getIndiceElegido() == -1) {
			throw new ReglaNegocioException("Operacion cancelada");
		}
		return dialogo.getIndiceElegido();
	}

	private void avisar(String mensaje) {
		JOptionPane.showMessageDialog(ventana, mensaje, "Dato invalido", JOptionPane.WARNING_MESSAGE);
	}

	@Override
	public String texto(String mensaje) throws ReglaNegocioException {
		while (true) {
			String valor = pedir(mensaje);
			if (!valor.isEmpty()) {
				return valor;
			}
			avisar("El valor no puede estar vacio.");
		}
	}

	@Override
	public String textoOpcional(String mensaje) throws ReglaNegocioException {
		return pedir(mensaje + " (puede dejarlo vacio)");
	}

	@Override
	public int entero(String mensaje, int minimo, int maximo) throws ReglaNegocioException {
		while (true) {
			String valor = pedir(mensaje + " [" + minimo + "-" + maximo + "]");
			try {
				int numero = Integer.parseInt(valor);
				if (numero >= minimo && numero <= maximo) {
					return numero;
				}
				avisar("Debe estar entre " + minimo + " y " + maximo + ".");
			} catch (NumberFormatException e) {
				avisar("Escriba un numero entero.");
			}
		}
	}

	@Override
	public double decimal(String mensaje, double minimo, double maximo) throws ReglaNegocioException {
		while (true) {
			String valor = pedir(mensaje).replace(',', '.');
			try {
				double numero = Double.parseDouble(valor);
				if (numero >= minimo && numero <= maximo) {
					return numero;
				}
				avisar("Debe estar entre " + minimo + " y " + maximo + ".");
			} catch (NumberFormatException e) {
				avisar("Escriba un numero (ej: 15000 o 0.5).");
			}
		}
	}

	@Override
	public LocalDate fecha(String mensaje) throws ReglaNegocioException {
		while (true) {
			String valor = pedir(mensaje + " (AAAA-MM-DD)");
			try {
				return LocalDate.parse(valor);
			} catch (DateTimeParseException e) {
				avisar("Fecha invalida. Ejemplo: 2026-11-20");
			}
		}
	}

	@Override
	public LocalDate fechaOHoy(String mensaje) throws ReglaNegocioException {
		while (true) {
			String valor = pedir(mensaje + " (AAAA-MM-DD, vacio = hoy)");
			if (valor.isEmpty()) {
				return LocalDate.now();
			}
			try {
				return LocalDate.parse(valor);
			} catch (DateTimeParseException e) {
				avisar("Fecha invalida. Ejemplo: 2026-11-20");
			}
		}
	}

	@Override
	public LocalTime hora(String mensaje) throws ReglaNegocioException {
		while (true) {
			String valor = pedir(mensaje + " (HH:MM)");
			try {
				return LocalTime.parse(valor.length() == 4 ? "0" + valor : valor);
			} catch (DateTimeParseException e) {
				avisar("Hora invalida. Ejemplo: 08:30");
			}
		}
	}

	@Override
	public boolean siNo(String mensaje) throws ReglaNegocioException {
		String[] opciones = { "Si", "No" };
		return pedirOpcion(mensaje, opciones) == 0;
	}

	@Override
	public <T> T elegir(String titulo, List<T> opciones, Function<T, String> descripcion) throws ReglaNegocioException {
		if (opciones.isEmpty()) {
			throw new ReglaNegocioException("No hay " + titulo.toLowerCase() + " disponibles");
		}
		String[] textos = new String[opciones.size()];
		for (int i = 0; i < opciones.size(); i++) {
			textos[i] = descripcion.apply(opciones.get(i));
		}
		return opciones.get(pedirOpcion(titulo + ":", textos));
	}

	@Override
	public <E extends Enum<E>> E elegirEnum(String titulo, E[] valores) throws ReglaNegocioException {
		String[] textos = new String[valores.length];
		for (int i = 0; i < valores.length; i++) {
			textos[i] = valores[i].name();
		}
		return valores[pedirOpcion(titulo + ":", textos)];
	}
}
