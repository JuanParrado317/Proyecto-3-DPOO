package cds.graficas;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import cds.Club;
import cds.ReglaNegocioException;
import cds.academias.Academia;
import cds.conjunto.Equipo;
import cds.estadisticas.EstadisticasClub;
import cds.usuarios.Socio;

// Panel que reune las cuatro graficas del administrador, cada una con sus filtros.
// Las graficas se organizan en una cuadricula de 2x2: arriba de cada una van los filtros
// y al cambiar cualquier filtro la grafica se actualiza con los datos del club.
public class PanelGraficas extends JPanel implements ActionListener {

	private Club club;
	private EstadisticasClub estadisticas;

	// Jugadores de las academias, en el mismo orden en que aparecen en los combos de jugadores
	private ArrayList<Socio> jugadores = new ArrayList<Socio>();
	private ArrayList<Academia> academiasJugadores = new ArrayList<Academia>();

	private PanelPastel pastel = new PanelPastel();
	private JComboBox<String> cbPastelModo = new JComboBox<String>();
	private JComboBox<String> cbPastelEquipo = new JComboBox<String>();
	private JComboBox<String> cbPastelCompetencia = new JComboBox<String>();
	private JComboBox<String> cbPastelJugador = new JComboBox<String>();

	private PanelBarras barras = new PanelBarras();
	private JComboBox<String> cbBarrasModo = new JComboBox<String>();
	private JComboBox<String> cbBarrasEquipo = new JComboBox<String>();
	private JComboBox<LocalDate> cbBarrasDesde = new JComboBox<LocalDate>();
	private JLabel lblDesde = new JLabel("Desde:");

	private PanelLineas lineas = new PanelLineas();
	private JComboBox<String> cbLineasModo = new JComboBox<String>();
	private JComboBox<String> cbLineasJugador = new JComboBox<String>();
	private JComboBox<String> cbLineasEquipo = new JComboBox<String>();

	private PanelBarras complementaria = new PanelBarras();
	private JComboBox<String> cbComplementariaEquipo = new JComboBox<String>();

	// Crea los filtros y las graficas, las acomoda en la ventana y las dibuja por primera vez.
	public PanelGraficas(Club club) {
		this.club = club;
		this.estadisticas = new EstadisticasClub(club);
		llenarCombos();

		setLayout(new GridLayout(2, 2, 10, 10));

		JPanel filtrosPastel = new JPanel(new FlowLayout(FlowLayout.LEFT));
		filtrosPastel.add(new JLabel("Ver:"));
		filtrosPastel.add(cbPastelModo);
		filtrosPastel.add(cbPastelEquipo);
		filtrosPastel.add(cbPastelCompetencia);
		filtrosPastel.add(cbPastelJugador);
		add(crearCelda("Resultados de la temporada", filtrosPastel, pastel));

		JPanel filtrosBarras = new JPanel(new FlowLayout(FlowLayout.LEFT));
		filtrosBarras.add(new JLabel("Ver:"));
		filtrosBarras.add(cbBarrasModo);
		filtrosBarras.add(cbBarrasEquipo);
		filtrosBarras.add(lblDesde);
		filtrosBarras.add(cbBarrasDesde);
		add(crearCelda("Comparacion", filtrosBarras, barras));

		JPanel filtrosLineas = new JPanel(new FlowLayout(FlowLayout.LEFT));
		filtrosLineas.add(new JLabel("Ver:"));
		filtrosLineas.add(cbLineasModo);
		filtrosLineas.add(cbLineasJugador);
		filtrosLineas.add(cbLineasEquipo);
		add(crearCelda("Evolucion por semanas", filtrosLineas, lineas));

		JPanel filtrosComplementaria = new JPanel(new FlowLayout(FlowLayout.LEFT));
		filtrosComplementaria.add(new JLabel("Equipo:"));
		filtrosComplementaria.add(cbComplementariaEquipo);
		add(crearCelda("Compromiso con los entrenamientos", filtrosComplementaria, complementaria));

		cbPastelModo.addActionListener(this);
		cbPastelEquipo.addActionListener(this);
		cbPastelCompetencia.addActionListener(this);
		cbPastelJugador.addActionListener(this);
		cbBarrasModo.addActionListener(this);
		cbBarrasEquipo.addActionListener(this);
		cbBarrasDesde.addActionListener(this);
		cbLineasModo.addActionListener(this);
		cbLineasJugador.addActionListener(this);
		cbLineasEquipo.addActionListener(this);
		cbComplementariaEquipo.addActionListener(this);

		complementaria.setFormato("", "%");
		actualizarPastel();
		actualizarBarras();
		actualizarLineas();
		actualizarComplementaria();
	}

	// Llena los combos con las opciones de cada filtro: modos, equipos, jugadores y fechas con ventas.
	private void llenarCombos() {
		cbPastelModo.addItem("Equipo");
		cbPastelModo.addItem("Jugador individual");
		cbPastelCompetencia.addItem(EstadisticasClub.TODAS);
		cbPastelCompetencia.addItem(EstadisticasClub.INTERNOS);
		cbPastelCompetencia.addItem(EstadisticasClub.COMPETENCIAS);
		cbBarrasModo.addItem("Estadistica por jugador");
		cbBarrasModo.addItem("Ingresos netos (5 dias)");
		cbLineasModo.addItem("Ranking de jugador");
		cbLineasModo.addItem("Asistencia de equipo");

		for (Equipo e : club.getEquipos()) {
			cbPastelEquipo.addItem(e.getNombre());
			cbBarrasEquipo.addItem(e.getNombre());
			cbLineasEquipo.addItem(e.getNombre());
			cbComplementariaEquipo.addItem(e.getNombre());
		}

		for (Academia a : club.getAcademias()) {
			for (Socio s : estadisticas.jugadoresDe(a)) {
				jugadores.add(s);
				academiasJugadores.add(a);
				String texto = s.getNombre() + " (" + a.getNombre() + ")";
				cbPastelJugador.addItem(texto);
				cbLineasJugador.addItem(texto);
			}
		}

		ArrayList<LocalDate> fechas = estadisticas.fechasConVentas();
		for (LocalDate f : fechas) {
			cbBarrasDesde.addItem(f);
		}
		cbBarrasDesde.setSelectedIndex(Math.max(0, fechas.size() - 5));
	}

	// Arma el recuadro de una grafica: los filtros arriba y la grafica ocupando el resto.
	private JPanel crearCelda(String titulo, JPanel filtros, PanelGrafica grafica) {
		JPanel celda = new JPanel(new BorderLayout());
		celda.setBorder(BorderFactory.createTitledBorder(titulo));
		celda.add(filtros, BorderLayout.NORTH);
		celda.add(grafica, BorderLayout.CENTER);
		return celda;
	}

	// Cuando cambia cualquier filtro, se actualiza solo la grafica a la que pertenece ese filtro.
	@Override
	public void actionPerformed(ActionEvent e) {
		Object origen = e.getSource();
		if (origen == cbPastelModo || origen == cbPastelEquipo || origen == cbPastelCompetencia || origen == cbPastelJugador) {
			actualizarPastel();
		} else if (origen == cbBarrasModo || origen == cbBarrasEquipo || origen == cbBarrasDesde) {
			actualizarBarras();
		} else if (origen == cbLineasModo || origen == cbLineasJugador || origen == cbLineasEquipo) {
			actualizarLineas();
		} else if (origen == cbComplementariaEquipo) {
			actualizarComplementaria();
		}
	}

	// Actualiza el pastel: muestra los resultados de un equipo (filtrando por tipo de competencia)
	// o los de un jugador individual, segun lo que se escoja en el primer filtro.
	private void actualizarPastel() {
		boolean porEquipo = cbPastelModo.getSelectedIndex() == 0;
		cbPastelEquipo.setVisible(porEquipo);
		cbPastelCompetencia.setVisible(porEquipo);
		cbPastelJugador.setVisible(!porEquipo);
		revalidate();

		if (porEquipo) {
			Equipo equipo = club.buscarEquipo((String) cbPastelEquipo.getSelectedItem());
			String competencia = (String) cbPastelCompetencia.getSelectedItem();
			if (equipo != null) {
				pastel.setDatos(equipo.getNombre() + " - " + competencia, estadisticas.resultadosEquipo(equipo, competencia));
			}
		} else {
			int i = cbPastelJugador.getSelectedIndex();
			if (i >= 0) {
				pastel.setDatos((String) cbPastelJugador.getSelectedItem(),
						estadisticas.resultadosJugador(jugadores.get(i), academiasJugadores.get(i)));
			}
		}
	}

	// Actualiza las barras: compara la estadistica de los jugadores de un equipo
	// o los ingresos sin impuestos de tienda, cafeteria y mensualidades en 5 dias.
	private void actualizarBarras() {
		boolean porJugador = cbBarrasModo.getSelectedIndex() == 0;
		cbBarrasEquipo.setVisible(porJugador);
		lblDesde.setVisible(!porJugador);
		cbBarrasDesde.setVisible(!porJugador);
		revalidate();

		if (porJugador) {
			Equipo equipo = club.buscarEquipo((String) cbBarrasEquipo.getSelectedItem());
			if (equipo != null) {
				barras.setFormato("", "");
				barras.setDatos(estadisticas.nombreEstadistica(equipo) + " por jugador - " + equipo.getNombre(),
						estadisticas.estadisticaPorJugador(equipo));
			}
		} else {
			LocalDate desde = (LocalDate) cbBarrasDesde.getSelectedItem();
			try {
				barras.setFormato("$", "");
				barras.setDatos("Ingresos sin impuestos del " + desde + " al " + desde.plusDays(4),
						estadisticas.ingresosNetos(desde));
			} catch (ReglaNegocioException ex) {
				JOptionPane.showMessageDialog(this, ex.getMessage());
			}
		}
	}

	// Actualiza las lineas: muestra la evolucion del ranking de un jugador
	// o la asistencia semanal de un equipo a los entrenamientos.
	private void actualizarLineas() {
		boolean porRanking = cbLineasModo.getSelectedIndex() == 0;
		cbLineasJugador.setVisible(porRanking);
		cbLineasEquipo.setVisible(!porRanking);
		revalidate();

		if (porRanking) {
			int i = cbLineasJugador.getSelectedIndex();
			if (i >= 0) {
				lineas.setFormato("", "");
				lineas.setDatos("Ranking de " + cbLineasJugador.getSelectedItem(),
						estadisticas.rankingPorSemana(academiasJugadores.get(i), jugadores.get(i)));
			}
		} else {
			Equipo equipo = club.buscarEquipo((String) cbLineasEquipo.getSelectedItem());
			if (equipo != null) {
				lineas.setFormato("", "%");
				lineas.setDatos("Asistencia a entrenamientos - " + equipo.getNombre(),
						estadisticas.asistenciaPorSemana(equipo));
			}
		}
	}

	// Actualiza la grafica complementaria con el porcentaje de asistencia de cada jugador del equipo.
	private void actualizarComplementaria() {
		Equipo equipo = club.buscarEquipo((String) cbComplementariaEquipo.getSelectedItem());
		if (equipo != null) {
			complementaria.setDatos("% de entrenamientos asistidos por jugador - " + equipo.getNombre(),
					estadisticas.asistenciaPorJugador(equipo));
		}
	}
}
