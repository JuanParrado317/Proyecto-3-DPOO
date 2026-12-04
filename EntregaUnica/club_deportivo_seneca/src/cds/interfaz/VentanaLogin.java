package cds.interfaz;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import cds.Club;
import cds.ReglaNegocioException;
import cds.consola.ConsolaBase;
import cds.persistencia.ArchivoClub;
import cds.usuarios.Usuario;


@SuppressWarnings("serial")
public class VentanaLogin extends JFrame implements ActionListener {
	private static final String INGRESAR = "ingresar";

	private Club mundo;
	private JTextField txtLogin;
	private JTextField txtPassword;
	private JButton butIngresar;

	public VentanaLogin(Club club) {
		this.mundo = club;
		setLayout(new BorderLayout());

		txtLogin = new JTextField(15);
		JPanel pLogin = new JPanel(new FlowLayout(FlowLayout.LEFT));
		pLogin.add(new JLabel("Login"));
		pLogin.add(txtLogin);

		txtPassword = new JTextField(15);
		txtPassword.setActionCommand(INGRESAR);
		txtPassword.addActionListener(this); 
		JPanel pPassword = new JPanel(new FlowLayout(FlowLayout.LEFT));
		pPassword.add(new JLabel("Password"));
		pPassword.add(txtPassword);

		JPanel pFormulario = new JPanel(new GridLayout(2, 1));
		pFormulario.add(pLogin);
		pFormulario.add(pPassword);
		add(pFormulario, BorderLayout.CENTER);

		JPanel pBotones = new JPanel(new FlowLayout());
		butIngresar = new JButton("Ingresar");
		butIngresar.setActionCommand(INGRESAR);
		butIngresar.addActionListener(this);
		pBotones.add(butIngresar);
		add(pBotones, BorderLayout.SOUTH);

		setTitle("Club Deportivo Seneca - Iniciar sesion");
		setDefaultCloseOperation(EXIT_ON_CLOSE);
		pack();
		setLocationRelativeTo(null);
		setVisible(true);
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		if (e.getActionCommand().equals(INGRESAR)) {
			try {
				Usuario usuario = mundo.autenticar(txtLogin.getText().trim(), txtPassword.getText());
				new VentanaPrincipal(mundo, usuario);
				dispose(); 
			} catch (ReglaNegocioException ex) {
				JOptionPane.showMessageDialog(this, ex.getMessage(), "No se pudo ingresar",
						JOptionPane.WARNING_MESSAGE);
				txtPassword.setText("");
			}
		}
	}

	public static void main(String[] args) {
		try {
			Club club = ArchivoClub.cargar(ConsolaBase.CARPETA_DATOS);
			new VentanaLogin(club);
		} catch (IOException | ReglaNegocioException e) {
			System.out.println("No se pudieron cargar los datos de '" + ConsolaBase.CARPETA_DATOS + "': "
					+ e.getMessage());
		}
	}
}
