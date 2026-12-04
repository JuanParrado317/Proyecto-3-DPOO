package cds.graficas;

import java.awt.Color;
import java.awt.Graphics;

// Grafica de barras. Se usa para comparar una estadistica entre los jugadores de un equipo,
// los ingresos por rubro y el porcentaje de asistencia de cada jugador.
public class PanelBarras extends PanelGrafica {

	// Dibuja una barra por cada valor, con su altura proporcional al valor mas grande.
	// Encima de cada barra va el valor y debajo el nombre.
	@Override
	protected void dibujarDatos(Graphics g) {
		int ancho = getWidth();
		int alto = getHeight();
		int anchoBarra = (ancho - 2 * MARGEN) / valores.size();
		double maximo = maximo();

		g.setColor(Color.DARK_GRAY);
		g.drawLine(MARGEN, alto - MARGEN, ancho - MARGEN, alto - MARGEN);

		for (int i = 0; i < valores.size(); i++) {
			double valor = valores.get(i).doubleValue();
			int altoBarra = (int) ((alto - 2 * MARGEN - 15) * valor / maximo);
			int x = MARGEN + i * anchoBarra;
			int y = alto - MARGEN - altoBarra;

			g.setColor(COLORES[3 + i % 3]);
			g.fillRect(x + 5, y, anchoBarra - 10, altoBarra);

			g.setColor(Color.BLACK);
			g.drawString(formatear(valor), x + 5, y - 3);
			int caracteres = Math.max(3, anchoBarra / 7);
			g.drawString(recortar(etiquetas.get(i), caracteres), x + 5, alto - MARGEN + 15);
		}
	}
}
