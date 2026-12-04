package cds.graficas;

import java.awt.Color;
import java.awt.Graphics;

// Grafica de lineas. Se usa para ver como cambia algo semana a semana: el ranking de un
// jugador o la asistencia de un equipo a los entrenamientos.
public class PanelLineas extends PanelGrafica {

	// Dibuja los ejes, un punto por cada semana y una linea que une cada punto con el anterior.
	// El eje vertical va del valor mas bajo al mas alto para que los cambios se alcancen a ver.
	@Override
	protected void dibujarDatos(Graphics g) {
		int ancho = getWidth();
		int alto = getHeight();
		int izquierda = MARGEN + 25;
		int altoUtil = alto - 2 * MARGEN;

		double minimo = minimo();
		double maximo = maximo();
		if (maximo == minimo) {
			minimo = minimo - 1;
			maximo = maximo + 1;
		}

		g.setColor(Color.DARK_GRAY);
		g.drawLine(izquierda, MARGEN, izquierda, alto - MARGEN);
		g.drawLine(izquierda, alto - MARGEN, ancho - MARGEN, alto - MARGEN);
		g.drawString(formatear(maximo), 5, MARGEN + 5);
		g.drawString(formatear(minimo), 5, alto - MARGEN);

		int n = valores.size();
		int separacion = n > 1 ? (ancho - izquierda - MARGEN) / (n - 1) : 0;
		int paso = Math.max(1, 45 / Math.max(1, separacion));

		int xAnterior = -1;
		int yAnterior = -1;
		for (int i = 0; i < n; i++) {
			double valor = valores.get(i).doubleValue();
			int x = izquierda + i * separacion;
			int y = alto - MARGEN - (int) (altoUtil * (valor - minimo) / (maximo - minimo));

			g.setColor(COLORES[3]);
			if (xAnterior >= 0) {
				g.drawLine(xAnterior, yAnterior, x, y);
			}
			g.fillOval(x - 3, y - 3, 7, 7);

			if (i % paso == 0) {
				g.setColor(Color.BLACK);
				g.drawString(etiquetas.get(i), x - 12, alto - MARGEN + 15);
			}
			xAnterior = x;
			yAnterior = y;
		}
	}

	private double minimo() {
		double min = Double.MAX_VALUE;
		for (Double v : valores) {
			min = Math.min(min, v.doubleValue());
		}
		return min;
	}

	// En las lineas basta con que haya algun punto, porque una asistencia de 0% tambien se dibuja.
	@Override
	protected boolean hayDatos() {
		return !valores.isEmpty();
	}
}
