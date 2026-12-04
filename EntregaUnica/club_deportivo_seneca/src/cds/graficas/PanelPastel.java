package cds.graficas;

import java.awt.Color;
import java.awt.Graphics;

// Grafica de pastel. Se usa para mostrar como se reparten las victorias, derrotas y empates
// de un equipo o de un jugador durante la temporada.
public class PanelPastel extends PanelGrafica {

	// Dibuja una porcion por cada valor, de tamano proporcional a su parte del total.
	// A la derecha pone la leyenda con el color, la cantidad y el porcentaje de cada uno.
	@Override
	protected void dibujarDatos(Graphics g) {
		int ancho = getWidth();
		int alto = getHeight();
		int diametro = Math.min(ancho / 2, alto - 2 * MARGEN);
		int x = MARGEN;
		int y = MARGEN + (alto - 2 * MARGEN - diametro) / 2;
		double total = total();

		double acumulado = 0;
		for (int i = 0; i < valores.size(); i++) {
			int inicio = (int) Math.round(360 * acumulado / total);
			acumulado += valores.get(i).doubleValue();
			int fin = (int) Math.round(360 * acumulado / total);
			g.setColor(COLORES[i % COLORES.length]);
			g.fillArc(x, y, diametro, diametro, 90 + inicio, fin - inicio);
		}

		int xLeyenda = x + diametro + 25;
		for (int i = 0; i < valores.size(); i++) {
			int yLeyenda = y + 20 + i * 22;
			double valor = valores.get(i).doubleValue();
			g.setColor(COLORES[i % COLORES.length]);
			g.fillRect(xLeyenda, yLeyenda - 10, 12, 12);
			g.setColor(Color.BLACK);
			String porcentaje = String.format("%.0f%%", Double.valueOf(100 * valor / total));
			g.drawString(etiquetas.get(i) + ": " + formatear(valor) + " (" + porcentaje + ")", xLeyenda + 18, yLeyenda);
		}
	}
}
