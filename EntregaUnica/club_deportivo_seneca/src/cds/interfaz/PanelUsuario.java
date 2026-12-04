package cds.interfaz;

import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

@SuppressWarnings("serial")
public class PanelUsuario extends JPanel implements ActionListener {
	private static final String SALIR = "salir";

	private VentanaPrincipal ventanaPrincipal;
	private JButton butSalir;

	public PanelUsuario(VentanaPrincipal ventanaPrincipal, String nombre, String rol) {
		this.ventanaPrincipal = ventanaPrincipal;
		setLayout(new FlowLayout(FlowLayout.LEFT));
		add(new JLabel("Usuario: " + nombre + " (" + rol + ")"));

		butSalir = new JButton("Salir");
		butSalir.setActionCommand(SALIR);
		butSalir.addActionListener(this);
		add(butSalir);
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		if (e.getActionCommand().equals(SALIR)) {
			ventanaPrincipal.salir();
		}
	}
}
