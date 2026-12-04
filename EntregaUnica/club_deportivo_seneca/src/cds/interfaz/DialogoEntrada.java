package cds.interfaz;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

@SuppressWarnings("serial")
public class DialogoEntrada extends JDialog implements ActionListener {
	private static final String ACEPTAR = "aceptar";
	private static final String CANCELAR = "cancelar";

	private JTextField txtValor;
	private JComboBox<String> cbbOpciones;
	private JButton butAceptar;
	private JButton butCancelar;
	private String respuesta;
	private int indiceElegido;

	public DialogoEntrada(JFrame ventana, String mensaje, String[] opciones) {
		super(ventana, "Club Deportivo Seneca", true);
		respuesta = null;
		indiceElegido = -1;
		setLayout(new BorderLayout());

		JPanel pMensaje = new JPanel(new FlowLayout(FlowLayout.LEFT));
		pMensaje.add(new JLabel(mensaje));
		add(pMensaje, BorderLayout.NORTH);

		JPanel pValor = new JPanel(new FlowLayout(FlowLayout.LEFT));
		if (opciones == null) {
			txtValor = new JTextField(30);
			txtValor.setActionCommand(ACEPTAR);
			txtValor.addActionListener(this);
			pValor.add(txtValor);
		} else {
			cbbOpciones = new JComboBox<String>(opciones);
			pValor.add(cbbOpciones);
		}
		add(pValor, BorderLayout.CENTER);

		JPanel pBotones = new JPanel(new FlowLayout());
		butAceptar = new JButton("Aceptar");
		butAceptar.setActionCommand(ACEPTAR);
		butAceptar.addActionListener(this);
		pBotones.add(butAceptar);
		butCancelar = new JButton("Cancelar");
		butCancelar.setActionCommand(CANCELAR);
		butCancelar.addActionListener(this);
		pBotones.add(butCancelar);
		add(pBotones, BorderLayout.SOUTH);

		pack();
		setLocationRelativeTo(null);
		setDefaultCloseOperation(DISPOSE_ON_CLOSE);
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		String comando = e.getActionCommand();
		if (comando.equals(ACEPTAR)) {
			if (txtValor != null) {
				respuesta = txtValor.getText().trim();
			} else {
				indiceElegido = cbbOpciones.getSelectedIndex();
			}
		}
		dispose(); 
	}

	public String getRespuesta() {
		return respuesta;
	}

	public int getIndiceElegido() {
		return indiceElegido;
	}
}

