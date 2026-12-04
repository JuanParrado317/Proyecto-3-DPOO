package cds.interfaz;

import java.awt.BorderLayout;
import javax.swing.DefaultListModel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.border.TitledBorder;

@SuppressWarnings("serial")
public class PanelSalida extends JPanel {
	private JList<String> listaLineas;
	private DefaultListModel<String> dataModel;

	public PanelSalida() {
		setBorder(new TitledBorder("Resultados"));
		setLayout(new BorderLayout());
		dataModel = new DefaultListModel<>();
		listaLineas = new JList<>(dataModel);
		JScrollPane scroll = new JScrollPane(listaLineas);
		scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
		scroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
		add(scroll);
	}

	public void mostrar(String texto) {
		dataModel.clear();
		for (String linea : texto.split("\n")) {
			dataModel.addElement(linea);
		}
	}
}