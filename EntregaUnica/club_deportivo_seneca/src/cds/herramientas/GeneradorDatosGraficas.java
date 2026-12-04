package cds.herramientas;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import cds.Club;
import cds.academias.Academia;
import cds.academias.Modalidad;
import cds.academias.PartidoPractica;
import cds.conjunto.Equipo;
import cds.conjunto.MiembroEquipo;
import cds.conjunto.PartidoInterno;
import cds.entrenamiento.Asistencia;
import cds.entrenamiento.EstadoAsistencia;
import cds.entrenamiento.SesionEntrenamiento;
import cds.partidos.EstadisticaFutbol;
import cds.persistencia.ArchivoClub;
import cds.usuarios.Entrenador;
import cds.usuarios.Socio;
import cds.usuarios.Usuario;
import cds.ventas.Mensualidad;
import cds.ventas.TiendaCafeteria;
import cds.ventas.VentaCafeteria;
import cds.ventas.VentaTienda;

/**
 * Agrega a datos/club.json la informacion historica que necesitan las graficas del Proyecto 3:
 * partidos internos con goles, partidos de practica (evolucion del ranking), sesiones de
 * entrenamiento semanales (asistencia), ventas diarias y mensualidades pagadas.
 *
 * Usa las clases del dominio, asi que los datos quedan coherentes con las reglas del sistema.
 * Se ejecuta una sola vez (Run As > Java Application). Para volver a empezar:
 * git restore datos/club.json
 *
 * Generado con apoyo de IAG (datos mock-up, permitido en el Nivel 3); ver anexo de prompts.
 */
public class GeneradorDatosGraficas {

	private static final String CARPETA = "datos";
	private static final LocalDate HOY = LocalDate.of(2026, 12, 3);
	private static final Random azar = new Random(2026);

	public static void main(String[] args) throws Exception {
		Club club = ArchivoClub.cargar(CARPETA);
		if (club.getPartidos().size() > 10) {
			System.out.println("Los datos de las graficas ya estaban generados. Use 'git restore datos/club.json' para regenerarlos.");
			return;
		}
		int partidos = generarPartidosFutbol(club);
		int practicas = generarPracticasTenis(club);
		int sesiones = generarSesiones(club);
		int ventas = generarVentas(club);
		int mensualidades = generarMensualidades(club);
		ArchivoClub.guardar(club, CARPETA);
		System.out.println("Partidos de futbol: " + partidos);
		System.out.println("Partidos de practica (tenis): " + practicas);
		System.out.println("Sesiones de entrenamiento: " + sesiones);
		System.out.println("Ventas de tienda y cafeteria: " + ventas);
		System.out.println("Mensualidades pagadas: " + mensualidades);
	}

	// ------------------------------------------------------------------
	// Partidos internos Seneca Rojo vs Seneca Azul (V/D/E y goles)
	// ------------------------------------------------------------------

	private static int generarPartidosFutbol(Club club) throws Exception {
		Equipo rojo = club.buscarEquipo("Seneca Rojo");
		Equipo azul = club.buscarEquipo("Seneca Azul");
		int creados = 0;
		// un partido cada sabado; el 2026-11-08 ya existe en los datos originales
		for (LocalDate fecha = LocalDate.of(2026, 9, 12); fecha.isBefore(HOY); fecha = fecha.plusWeeks(1)) {
			if (fecha.equals(LocalDate.of(2026, 11, 7))) {
				continue;
			}
			boolean rojoLocal = creados % 2 == 0;
			Equipo local = rojoLocal ? rojo : azul;
			Equipo visitante = rojoLocal ? azul : rojo;
			PartidoInterno partido = PartidoInterno.restaurar(local, visitante, fecha);
			List<Socio> jugadoresLocal = habilitados(local);
			List<Socio> jugadoresVisitante = habilitados(visitante);
			for (Socio s : jugadoresLocal) {
				partido.agregarParticipante(s);
			}
			for (Socio s : jugadoresVisitante) {
				partido.agregarParticipante(s);
			}
			int golesLocal = azar.nextInt(4);
			int golesVisitante = azar.nextInt(4);
			registrarGoles(partido, jugadoresLocal, golesLocal);
			registrarGoles(partido, jugadoresVisitante, golesVisitante);
			partido.restaurarEstado(golesLocal, golesVisitante, true);
			club.registrarPartido(partido);
			creados++;
		}
		return creados;
	}

	private static List<Socio> habilitados(Equipo equipo) {
		List<Socio> lista = new ArrayList<Socio>();
		for (MiembroEquipo m : equipo.getMiembros()) {
			if (equipo.puedeAlinear(m.getSocio())) {
				lista.add(m.getSocio());
			}
		}
		return lista;
	}

	/** Reparte los goles entre los jugadores de campo (los primeros de la lista marcan mas). */
	private static void registrarGoles(PartidoInterno partido, List<Socio> jugadores, int goles) throws Exception {
		int[] golesPorJugador = new int[jugadores.size()];
		for (int i = 0; i < goles; i++) {
			int elegido = 1 + Math.min(azar.nextInt(jugadores.size() - 1), azar.nextInt(jugadores.size() - 1));
			golesPorJugador[elegido]++;
		}
		for (int i = 0; i < jugadores.size(); i++) {
			int asistencias = golesPorJugador[i] > 0 || azar.nextInt(4) != 0 ? 0 : 1;
			partido.registrarEstadistica(new EstadisticaFutbol(jugadores.get(i), golesPorJugador[i], asistencias, 0, 0));
		}
	}

	// ------------------------------------------------------------------
	// Partidos de practica en la Academia de Tenis (evolucion del ranking y V/D individual)
	// ------------------------------------------------------------------

	private static int generarPracticasTenis(Club club) throws Exception {
		Academia tenis = club.buscarAcademia("Academia de Tenis");
		Socio ana = socio(club, "ana");
		Socio beto = socio(club, "beto");
		Socio hugo = socio(club, "hugo");
		Socio carlos = socio(club, "carlos");
		// parejas con niveles compatibles (diferencia de maximo un nivel)
		Socio[][] parejas = { { ana, carlos }, { ana, beto }, { beto, hugo }, { carlos, beto } };
		// probabilidad de que gane el primero de cada pareja
		double[] ventaja = { 0.65, 0.40, 0.35, 0.45 };
		int creados = 0;
		for (LocalDate semana = LocalDate.of(2026, 9, 7); semana.isBefore(HOY.minusDays(3)); semana = semana.plusWeeks(1)) {
			for (int i = 0; i < parejas.length; i++) {
				if (azar.nextInt(4) == 0) {
					continue; // no todas las parejas juegan todas las semanas
				}
				LocalDate fecha = semana.plusDays(i);
				PartidoPractica partido = new PartidoPractica(fecha, tenis, Modalidad.SENCILLOS);
				partido.agregarParticipante(parejas[i][0]);
				partido.agregarParticipante(parejas[i][1]);
				boolean ganaPrimero = azar.nextDouble() < ventaja[i];
				int perdedor = azar.nextInt(2);
				partido.finalizar(ganaPrimero ? 2 : perdedor, ganaPrimero ? perdedor : 2);
				club.registrarPartido(partido);
				creados++;
			}
		}
		return creados;
	}

	// ------------------------------------------------------------------
	// Sesiones de entrenamiento semanales (asistencia por semana)
	// ------------------------------------------------------------------

	private static int generarSesiones(Club club) throws Exception {
		Entrenador leo = (Entrenador) club.buscarUsuario("leo");
		Entrenador sara = (Entrenador) club.buscarUsuario("sara");
		int creadas = 0;
		creadas += sesionesDe(club, club.buscarEquipo("Seneca Rojo"), DayOfWeek.TUESDAY, leo, 0.85, -0.01);
		creadas += sesionesDe(club, club.buscarEquipo("Seneca Azul"), DayOfWeek.THURSDAY, leo, 0.60, 0.025);
		creadas += sesionesDe(club, club.buscarEquipo("Seneca Basket"), DayOfWeek.WEDNESDAY, sara, 0.75, 0.0);
		return creadas;
	}

	/** Crea una sesion por semana; la probabilidad de asistir cambia un poco cada semana para que se vea una tendencia. */
	private static int sesionesDe(Club club, Equipo equipo, DayOfWeek dia, Entrenador responsable,
			double probabilidadInicial, double cambioSemanal) {
		int creadas = 0;
		LocalDate fecha = LocalDate.of(2026, 9, 1);
		while (fecha.getDayOfWeek() != dia) {
			fecha = fecha.plusDays(1);
		}
		double probabilidad = probabilidadInicial;
		for (; fecha.isBefore(HOY); fecha = fecha.plusWeeks(1)) {
			if (yaHaySesion(club, equipo, fecha)) {
				continue;
			}
			SesionEntrenamiento sesion = new SesionEntrenamiento(fecha, LocalTime.of(18, 0), 90, responsable, null, equipo, null);
			for (MiembroEquipo m : equipo.getMiembros()) {
				Asistencia a = sesion.restaurarConvocado(m.getSocio());
				double r = azar.nextDouble();
				if (!m.getSocio().estaHabilitado() || r > probabilidad + 0.08) {
					a.registrarEstado(EstadoAsistencia.FALTO);
				} else if (r > probabilidad) {
					a.registrarEstado(EstadoAsistencia.LLEGO_TARDE);
				} else {
					a.registrarEstado(EstadoAsistencia.ASISTIO);
				}
			}
			sesion.finalizar();
			club.registrarSesion(sesion);
			creadas++;
			probabilidad = Math.max(0.3, Math.min(0.95, probabilidad + cambioSemanal));
		}
		return creadas;
	}

	private static boolean yaHaySesion(Club club, Equipo equipo, LocalDate fecha) {
		for (SesionEntrenamiento s : club.getSesiones()) {
			if (s.getEquipo() == equipo && s.getFecha().equals(fecha)) {
				return true;
			}
		}
		return false;
	}

	// ------------------------------------------------------------------
	// Ventas diarias de tienda y cafeteria (ultimas dos semanas)
	// ------------------------------------------------------------------

	private static int generarVentas(Club club) throws Exception {
		TiendaCafeteria tienda = club.getTienda();
		List<Socio> socios = socios(club);
		String[] articulos = { "Balon de futbol", "Camiseta del club", "Raqueta de tenis" };
		String[] productos = { "Tinto", "Latte", "Jugo de naranja", "Brownie" };
		int creadas = 0;
		for (LocalDate fecha = HOY.minusDays(13); !fecha.isAfter(HOY); fecha = fecha.plusDays(1)) {
			boolean finDeSemana = fecha.getDayOfWeek() == DayOfWeek.SATURDAY || fecha.getDayOfWeek() == DayOfWeek.SUNDAY;
			int ventasTienda = azar.nextInt(finDeSemana ? 4 : 2);
			for (int i = 0; i < ventasTienda; i++) {
				VentaTienda v = new VentaTienda(fecha, socios.get(azar.nextInt(socios.size())));
				v.agregarLinea(tienda.buscarArticulo(articulos[azar.nextInt(articulos.length)]), 1 + azar.nextInt(2));
				tienda.restaurarVenta(v, 0, true, true);
				creadas++;
			}
			int ventasCafeteria = 3 + azar.nextInt(finDeSemana ? 8 : 5);
			for (int i = 0; i < ventasCafeteria; i++) {
				VentaCafeteria v = new VentaCafeteria(fecha, socios.get(azar.nextInt(socios.size())));
				v.agregarLinea(tienda.buscarProducto(productos[azar.nextInt(productos.length)]), 1 + azar.nextInt(3));
				if (azar.nextInt(3) == 0) {
					v.agregarLinea(tienda.buscarProducto("Brownie"), 1);
				}
				v.setPorcentajePropina(azar.nextBoolean() ? VentaCafeteria.PROPINA_SUGERIDA : 0);
				tienda.restaurarVenta(v, 0, true, true);
				creadas++;
			}
		}
		return creadas;
	}

	// ------------------------------------------------------------------
	// Mensualidades de octubre a diciembre (las pendientes de ana y carlos se dejan como estan)
	// ------------------------------------------------------------------

	private static int generarMensualidades(Club club) throws Exception {
		TiendaCafeteria tienda = club.getTienda();
		int pagadas = 0;
		YearMonth[] meses = { YearMonth.of(2026, 10), YearMonth.of(2026, 11), YearMonth.of(2026, 12) };
		for (Socio s : socios(club)) {
			for (YearMonth mes : meses) {
				if (existeMensualidad(tienda, s, mes)) {
					continue;
				}
				boolean conDatosDemo = s.getLogin().equals("ana") || s.getLogin().equals("carlos");
				if (conDatosDemo && !mes.equals(YearMonth.of(2026, 10))) {
					continue;
				}
				Mensualidad m = new Mensualidad(s, mes, 150000);
				int diaMaximo = mes.equals(YearMonth.of(2026, 12)) ? 3 : 10;
				if (mes.equals(YearMonth.of(2026, 12)) && azar.nextInt(10) < 3) {
					tienda.registrarMensualidad(m); // aun sin pagar
					continue;
				}
				m.pagar(mes.atDay(1 + azar.nextInt(diaMaximo)));
				tienda.registrarMensualidad(m);
				pagadas++;
			}
		}
		return pagadas;
	}

	private static boolean existeMensualidad(TiendaCafeteria tienda, Socio s, YearMonth mes) {
		for (Mensualidad m : tienda.getMensualidades()) {
			if (m.getSocio() == s && m.getMes().equals(mes)) {
				return true;
			}
		}
		return false;
	}

	// ------------------------------------------------------------------

	private static List<Socio> socios(Club club) {
		List<Socio> lista = new ArrayList<Socio>();
		for (Usuario u : club.getUsuarios()) {
			if (u.getClass() == Socio.class) {
				lista.add((Socio) u);
			}
		}
		return lista;
	}

	private static Socio socio(Club club, String login) {
		return (Socio) club.buscarUsuario(login);
	}
}
