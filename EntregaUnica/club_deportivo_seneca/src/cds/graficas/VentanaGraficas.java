package cds.graficas;

import javax.swing.JFrame;
import javax.swing.JOptionPane;

import cds.Club;
import cds.persistencia.ArchivoClub;

// Ventana que muestra el panel con las graficas. Desde la ventana del administrador se abre
// con new VentanaGraficas(club). El main sirve para probarla sola con los datos de datos/club.json.
public class VentanaGraficas extends JFrame {

	public VentanaGraficas(Club club) {
		setTitle("Club Deportivo Seneca - Graficas");
		setDefaultCloseOperation(DISPOSE_ON_CLOSE);
		add(new PanelGraficas(club));
		setSize(1200, 800);
		setLocationRelativeTo(null);
		setVisible(true);
	}

	public static void main(String[] args) {
		try {
			Club club = ArchivoClub.cargar("datos");
			VentanaGraficas ventana = new VentanaGraficas(club);
			ventana.setDefaultCloseOperation(EXIT_ON_CLOSE);
		} catch (Exception e) {
			JOptionPane.showMessageDialog(null, "No se pudieron cargar los datos: " + e.getMessage());
		}
	}
}
