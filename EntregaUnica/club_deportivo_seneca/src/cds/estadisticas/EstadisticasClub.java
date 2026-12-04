package cds.estadisticas;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;

import cds.Club;
import cds.ReglaNegocioException;
import cds.academias.Academia;
import cds.academias.InscripcionAcademia;
import cds.academias.Modalidad;
import cds.academias.PartidoPractica;
import cds.academias.RegistroRanking;
import cds.competencias.PartidoCompetencia;
import cds.conjunto.Equipo;
import cds.conjunto.MiembroEquipo;
import cds.conjunto.PartidoInterno;
import cds.entrenamiento.Asistencia;
import cds.entrenamiento.EstadoAsistencia;
import cds.entrenamiento.SesionEntrenamiento;
import cds.partidos.EstadisticaBaloncesto;
import cds.partidos.EstadisticaFutbol;
import cds.partidos.EstadisticaIndividual;
import cds.partidos.EstadisticaRaqueta;
import cds.partidos.EstadisticaTenisMesa;
import cds.partidos.EstadisticaVoleibol;
import cds.partidos.Partido;
import cds.usuarios.Socio;
import cds.ventas.ResumenVentas;
import cds.ventas.Rubro;
import cds.ventas.Venta;

// Clase que calcula los datos que muestran las graficas a partir de la informacion del club.
// No dibuja nada, solo devuelve los valores listos (nombre -> valor) para que cada grafica los pinte.
public class EstadisticasClub {

	public static final String TODAS = "Todas";
	public static final String INTERNOS = "Partidos internos";
	public static final String COMPETENCIAS = "Competencias externas";

	private static final DateTimeFormatter FORMATO_SEMANA = DateTimeFormatter.ofPattern("dd/MM");

	private final Club club;

	public EstadisticasClub(Club club) {
		this.club = club;
	}

	// Cuenta las victorias, derrotas y empates de un equipo en la temporada.
	// Se puede filtrar para ver solo los partidos internos, solo las competencias externas o todos.
	public Map<String, Double> resultadosEquipo(Equipo equipo, String tipoCompetencia) {
		int victorias = 0;
		int derrotas = 0;
		int empates = 0;
		for (Partido p : club.partidosJugados()) {
			int aFavor;
			int enContra;
			if (p instanceof PartidoInterno && !tipoCompetencia.equals(COMPETENCIAS)) {
				PartidoInterno interno = (PartidoInterno) p;
				if (interno.getLocal() == equipo) {
					aFavor = p.getMarcadorLocal();
					enContra = p.getMarcadorVisitante();
				} else if (interno.getVisitante() == equipo) {
					aFavor = p.getMarcadorVisitante();
					enContra = p.getMarcadorLocal();
				} else {
					continue;
				}
			} else if (p instanceof PartidoCompetencia && !tipoCompetencia.equals(INTERNOS)) {
				PartidoCompetencia externo = (PartidoCompetencia) p;
				if (externo.getNomina() == null || externo.getNomina().getEquipo() != equipo) {
					continue;
				}
				aFavor = p.getMarcadorLocal();
				enContra = p.getMarcadorVisitante();
			} else {
				continue;
			}
			if (aFavor > enContra) {
				victorias++;
			} else if (aFavor < enContra) {
				derrotas++;
			} else {
				empates++;
			}
		}
		return resultados(victorias, derrotas, empates);
	}

	// Cuenta las victorias y derrotas de un jugador de disciplina individual en los partidos
	// de practica de su academia. En estas disciplinas no hay empates.
	public Map<String, Double> resultadosJugador(Socio socio, Academia academia) {
		int victorias = 0;
		int derrotas = 0;
		for (Partido p : club.partidosJugados()) {
			if (!(p instanceof PartidoPractica)) {
				continue;
			}
			PartidoPractica practica = (PartidoPractica) p;
			if (academia != null && practica.getAcademia() != academia) {
				continue;
			}
			int posicion = p.getParticipantes().indexOf(socio);
			if (posicion < 0) {
				continue;
			}
			int porLado = practica.getModalidad() == Modalidad.DOBLES ? 2 : 1;
			boolean esLocal = posicion < porLado;
			boolean ganoLocal = p.getMarcadorLocal() > p.getMarcadorVisitante();
			if (esLocal == ganoLocal) {
				victorias++;
			} else {
				derrotas++;
			}
		}
		return resultados(victorias, derrotas, 0);
	}

	private Map<String, Double> resultados(int victorias, int derrotas, int empates) {
		Map<String, Double> datos = new LinkedHashMap<String, Double>();
		datos.put("Victorias", (double) victorias);
		datos.put("Derrotas", (double) derrotas);
		datos.put("Empates", (double) empates);
		return datos;
	}

	// Devuelve el nombre de la estadistica que se compara segun el deporte del equipo
	// (goles en futbol, puntos en baloncesto y aces en voleibol).
	public String nombreEstadistica(Equipo equipo) {
		switch (equipo.getDeporte()) {
		case FUTBOL:
			return "Goles";
		case BALONCESTO:
			return "Puntos";
		default:
			return "Aces";
		}
	}

	// Suma, para cada jugador del equipo, su estadistica principal en todos los partidos jugados.
	// Sirve para comparar el desempeno de los jugadores en la grafica de barras.
	public Map<String, Double> estadisticaPorJugador(Equipo equipo) {
		Map<String, Double> datos = new LinkedHashMap<String, Double>();
		for (MiembroEquipo m : equipo.getMiembros()) {
			datos.put(m.getSocio().getNombre(), 0.0);
		}
		for (Partido p : club.partidosJugados()) {
			for (EstadisticaIndividual e : p.getEstadisticas()) {
				if (!equipo.tieneJugador(e.getJugador())) {
					continue;
				}
				String nombre = e.getJugador().getNombre();
				datos.put(nombre, datos.get(nombre) + valorPrincipal(e));
			}
		}
		return datos;
	}

	private int valorPrincipal(EstadisticaIndividual e) {
		if (e instanceof EstadisticaFutbol) {
			return ((EstadisticaFutbol) e).getGoles();
		}
		if (e instanceof EstadisticaBaloncesto) {
			return ((EstadisticaBaloncesto) e).getPuntos();
		}
		if (e instanceof EstadisticaVoleibol) {
			return ((EstadisticaVoleibol) e).getAces();
		}
		if (e instanceof EstadisticaRaqueta) {
			return ((EstadisticaRaqueta) e).getAces();
		}
		if (e instanceof EstadisticaTenisMesa) {
			return ((EstadisticaTenisMesa) e).getPuntosTotales();
		}
		return 0;
	}

	// Calcula lo que se recibio en tienda, cafeteria y mensualidades durante 5 dias
	// a partir de la fecha dada, ya descontando los impuestos y las propinas.
	public Map<String, Double> ingresosNetos(LocalDate desde) throws ReglaNegocioException {
		LocalDate hasta = desde.plusDays(4);
		Map<String, Double> datos = new LinkedHashMap<String, Double>();
		String[] nombres = { "Tienda", "Cafeteria", "Mensualidades" };
		Rubro[] rubros = { Rubro.TIENDA, Rubro.CAFETERIA, Rubro.MENSUALIDAD };
		for (int i = 0; i < rubros.length; i++) {
			ResumenVentas resumen = club.resumenVentas(rubros[i], desde, hasta);
			datos.put(nombres[i], resumen.getTotal() - resumen.getImpuestos() - resumen.getPropinas());
		}
		return datos;
	}

	// Devuelve como iba el puntaje de ranking del jugador al final de cada semana,
	// para ver en la grafica de lineas si va subiendo o bajando.
	public Map<String, Double> rankingPorSemana(Academia academia, Socio socio) {
		Map<LocalDate, Double> porSemana = new TreeMap<LocalDate, Double>();
		for (RegistroRanking r : club.evolucionRanking(academia, socio)) {
			porSemana.put(inicioSemana(r.getFecha()), r.getPuntaje());
		}
		return conEtiquetas(porSemana);
	}

	// Calcula el porcentaje de jugadores convocados que fueron a los entrenamientos del equipo
	// cada semana. Llegar tarde tambien cuenta como asistencia.
	public Map<String, Double> asistenciaPorSemana(Equipo equipo) {
		Map<LocalDate, Integer> convocados = new TreeMap<LocalDate, Integer>();
		Map<LocalDate, Integer> asistieron = new TreeMap<LocalDate, Integer>();
		for (SesionEntrenamiento s : club.getSesiones()) {
			if (s.getEquipo() != equipo || !s.isFinalizado()) {
				continue;
			}
			LocalDate semana = inicioSemana(s.getFecha());
			if (!convocados.containsKey(semana)) {
				convocados.put(semana, 0);
				asistieron.put(semana, 0);
			}
			for (Asistencia a : s.getConvocados()) {
				convocados.put(semana, convocados.get(semana) + 1);
				if (asistio(a)) {
					asistieron.put(semana, asistieron.get(semana) + 1);
				}
			}
		}
		Map<LocalDate, Double> porSemana = new TreeMap<LocalDate, Double>();
		for (LocalDate semana : convocados.keySet()) {
			if (convocados.get(semana) > 0) {
				porSemana.put(semana, 100.0 * asistieron.get(semana) / convocados.get(semana));
			}
		}
		return conEtiquetas(porSemana);
	}

	private LocalDate inicioSemana(LocalDate fecha) {
		return fecha.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
	}

	// Cambia las fechas de las semanas por un texto corto (dia/mes) para mostrarlo en la grafica.
	private Map<String, Double> conEtiquetas(Map<LocalDate, Double> porSemana) {
		Map<String, Double> datos = new LinkedHashMap<String, Double>();
		for (LocalDate semana : porSemana.keySet()) {
			datos.put(semana.format(FORMATO_SEMANA), porSemana.get(semana));
		}
		return datos;
	}

	private boolean asistio(Asistencia a) {
		return a.getEstado() == EstadoAsistencia.ASISTIO || a.getEstado() == EstadoAsistencia.LLEGO_TARDE;
	}

	// Grafica complementaria: porcentaje de entrenamientos a los que fue cada jugador del equipo.
	// Le sirve al entrenador para ver quienes estan faltando mas.
	public Map<String, Double> asistenciaPorJugador(Equipo equipo) {
		Map<String, Double> datos = new LinkedHashMap<String, Double>();
		for (MiembroEquipo m : equipo.getMiembros()) {
			Socio s = m.getSocio();
			int convocado = 0;
			int asistio = 0;
			for (SesionEntrenamiento sesion : club.getSesiones()) {
				if (sesion.getEquipo() != equipo || !sesion.isFinalizado()) {
					continue;
				}
				for (Asistencia a : sesion.getConvocados()) {
					if (a.getSocio() == s) {
						convocado++;
						if (asistio(a)) {
							asistio++;
						}
					}
				}
			}
			double porcentaje = 0;
			if (convocado > 0) {
				porcentaje = 100.0 * asistio / convocado;
			}
			datos.put(s.getNombre(), porcentaje);
		}
		return datos;
	}

	// Metodos para llenar los filtros de las graficas: los dias que tienen ventas registradas
	// (para escoger desde cuando se cuentan los 5 dias de ingresos) y los jugadores de una academia.

	public ArrayList<LocalDate> fechasConVentas() {
		LocalDate primera = null;
		LocalDate ultima = null;
		for (Venta v : club.getTienda().getVentas()) {
			if (primera == null || v.getFecha().isBefore(primera)) {
				primera = v.getFecha();
			}
			if (ultima == null || v.getFecha().isAfter(ultima)) {
				ultima = v.getFecha();
			}
		}
		ArrayList<LocalDate> fechas = new ArrayList<LocalDate>();
		if (primera == null) {
			fechas.add(LocalDate.now().minusDays(4));
			return fechas;
		}
		for (LocalDate f = primera; !f.isAfter(ultima); f = f.plusDays(1)) {
			fechas.add(f);
		}
		return fechas;
	}

	public ArrayList<Socio> jugadoresDe(Academia academia) {
		ArrayList<Socio> lista = new ArrayList<Socio>();
		for (InscripcionAcademia i : academia.getInscripciones()) {
			lista.add(i.getSocio());
		}
		return lista;
	}
}
