package cds.interfaz;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.border.TitledBorder;
import cds.consola.Menu;

@SuppressWarnings("serial")
public class PanelMenu extends JPanel implements ActionListener {
	private static final String VOLVER = "volver";

	private VentanaPrincipal ventanaPrincipal;
	private JPanel pOpciones;
	private JButton butVolver;
	private TitledBorder borde;

	public PanelMenu(VentanaPrincipal ventanaPrincipal) {
		this.ventanaPrincipal = ventanaPrincipal;
		borde = new TitledBorder("");
		setBorder(borde);
		setLayout(new BorderLayout());

		pOpciones = new JPanel(new GridLayout(0, 1));
		add(pOpciones, BorderLayout.NORTH);

		butVolver = new JButton("Volver");
		butVolver.setActionCommand(VOLVER);
		butVolver.addActionListener(this);
		add(butVolver, BorderLayout.SOUTH);
	}

	public void mostrar(Menu menu, boolean puedeVolver) {
		borde.setTitle(menu.getTitulo());
		pOpciones.removeAll();
		for (int i = 0; i < menu.getCantidadOpciones(); i++) {
			JButton butOpcion = new JButton(menu.getTexto(i));
			butOpcion.setActionCommand(String.valueOf(i));
			butOpcion.addActionListener(this);
			pOpciones.add(butOpcion);
		}
		butVolver.setEnabled(puedeVolver);
		revalidate(); 
		repaint();
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		String comando = e.getActionCommand();
		if (comando.equals(VOLVER)) {
			ventanaPrincipal.volver();
		} else {
			ventanaPrincipal.ejecutarOpcion(Integer.parseInt(comando));
		}
	}
}
