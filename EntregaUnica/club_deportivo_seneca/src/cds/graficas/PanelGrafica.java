package cds.graficas;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.swing.JPanel;

// Clase base de todas las graficas. Guarda los datos que se van a dibujar, pinta el titulo
// y muestra un mensaje cuando no hay datos. Cada tipo de grafica solo dibuja su parte.
public abstract class PanelGrafica extends JPanel {

	protected static final Color[] COLORES = {
			new Color(46, 125, 50),
			new Color(198, 40, 40),
			new Color(120, 120, 120),
			new Color(21, 101, 192),
			new Color(0, 131, 143),
			new Color(106, 27, 154),
			new Color(239, 108, 0),
			new Color(55, 71, 79) };

	protected static final int MARGEN = 40;

	protected String titulo = "";
	protected List<String> etiquetas = new ArrayList<String>();
	protected List<Double> valores = new ArrayList<Double>();
	private String prefijo = "";
	private String sufijo = "";

	public PanelGrafica() {
		setBackground(Color.WHITE);
	}

	// Cambia los datos de la grafica (por ejemplo cuando se cambia un filtro) y la vuelve a pintar.
	public void setDatos(String titulo, Map<String, Double> datos) {
		this.titulo = titulo;
		etiquetas = new ArrayList<String>(datos.keySet());
		valores = new ArrayList<Double>(datos.values());
		repaint();
	}

	// Define el texto que acompana los valores, por ejemplo "$" para dinero o "%" para porcentajes.
	public void setFormato(String prefijo, String sufijo) {
		this.prefijo = prefijo;
		this.sufijo = sufijo;
		repaint();
	}

	// Dibuja el titulo y, si hay datos, la grafica. Si no hay datos muestra un aviso en el centro.
	@Override
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);
		g.setColor(Color.BLACK);
		g.setFont(g.getFont().deriveFont(Font.BOLD, 14f));
		g.drawString(titulo, MARGEN, 22);
		g.setFont(g.getFont().deriveFont(Font.PLAIN, 11f));
		if (!hayDatos()) {
			g.setColor(Color.GRAY);
			g.drawString("No hay datos para este filtro", getWidth() / 2 - 80, getHeight() / 2);
			return;
		}
		dibujarDatos(g);
	}

	protected abstract void dibujarDatos(Graphics g);

	// Indica si hay algo que dibujar. Barras y pastel necesitan al menos un valor mayor que cero.
	protected boolean hayDatos() {
		return !valores.isEmpty() && maximo() > 0;
	}

	// Metodos de apoyo que usan todas las graficas: maximo, total, formato de los numeros
	// y recortar nombres largos para que quepan.

	protected double maximo() {
		double max = 0;
		for (Double v : valores) {
			max = Math.max(max, v.doubleValue());
		}
		return max;
	}

	protected double total() {
		double suma = 0;
		for (Double v : valores) {
			suma += v.doubleValue();
		}
		return suma;
	}

	protected String formatear(double valor) {
		return prefijo + String.format("%,.0f", Double.valueOf(valor)) + sufijo;
	}

	protected String recortar(String texto, int maxCaracteres) {
		if (texto.length() <= maxCaracteres) {
			return texto;
		}
		return texto.substring(0, Math.max(1, maxCaracteres - 1)) + ".";
	}
}
