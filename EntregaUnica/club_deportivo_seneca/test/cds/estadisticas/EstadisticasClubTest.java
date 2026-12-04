package cds.estadisticas;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import cds.Club;
import cds.ReglaNegocioException;
import cds.catalogo.Articulo;
import cds.catalogo.Snack;
import cds.conjunto.CategoriaEdad;
import cds.conjunto.DeporteConjunto;
import cds.conjunto.Equipo;
import cds.conjunto.PartidoInterno;
import cds.partidos.EstadisticaBaloncesto;
import cds.usuarios.Socio;
import cds.ventas.VentaCafeteria;
import cds.ventas.VentaTienda;

@DisplayName("EstadisticasClub")
class EstadisticasClubTest {

	private static final LocalDate DIA_1 = LocalDate.of(2026, 11, 2);

	private Club club;
	private EstadisticasClub estadisticas;
	private int documentos;

	@BeforeEach
	void setUp() {
		club = new Club();
		estadisticas = new EstadisticasClub(club);
		documentos = 0;
	}

	private Socio socio(String login) throws ReglaNegocioException {
		documentos++;
		Socio s = new Socio(login, "1", login, "D" + documentos, LocalDate.of(2000, 1, 1));
		club.registrarUsuario(s);
		return s;
	}

	private Equipo equipo(String nombre) throws ReglaNegocioException {
		Equipo e = new Equipo(nombre, DeporteConjunto.BALONCESTO, CategoriaEdad.MAYORES, 12);
		club.registrarEquipo(e);
		for (int i = 1; i <= 5; i++) {
			club.inscribirJugador(e, socio(nombre + i), "Base", i, DIA_1);
		}
		return e;
	}

	private PartidoInterno jugar(Equipo local, Equipo visitante, int dia, int marcadorLocal, int marcadorVisitante)
			throws ReglaNegocioException {
		PartidoInterno p = club.registrarPartidoInterno(local, visitante, DIA_1.plusDays(dia));
		p.finalizar(marcadorLocal, marcadorVisitante);
		return p;
	}

	private void ventaTienda(LocalDate fecha, double precio) throws ReglaNegocioException {
		VentaTienda v = new VentaTienda(fecha, socio("c" + documentos));
		v.agregarLinea(new Articulo("Balon", "Implementos", precio), 1);
		v.confirmar();
		club.getTienda().registrarVenta(v);
	}

	@Nested
	@DisplayName("Resultados de un equipo")
	class ResultadosEquipo {

		@Test
		@DisplayName("cuenta victorias y derrotas como local y como visitante")
		void cuenta() throws ReglaNegocioException {
			Equipo equipo1 = equipo("Equipo1");
			Equipo equipo2 = equipo("Equipo2");
			jugar(equipo1, equipo2, 0, 80, 70);
			jugar(equipo2, equipo1, 1, 90, 60);
			jugar(equipo2, equipo1, 2, 70, 75);

			Map<String, Double> r = estadisticas.resultadosEquipo(equipo1, EstadisticasClub.TODAS);

			assertEquals(2, r.get("Victorias"));
			assertEquals(1, r.get("Derrotas"));
			assertEquals(0, r.get("Empates"));
		}

		@Test
		@DisplayName("el filtro de competencias externas deja fuera los partidos internos")
		void filtro() throws ReglaNegocioException {
			Equipo equipo1 = equipo("Equipo1");
			Equipo equipo2 = equipo("Equipo2");
			jugar(equipo1, equipo2, 0, 80, 70);

			assertEquals(1, estadisticas.resultadosEquipo(equipo1, EstadisticasClub.INTERNOS).get("Victorias"));
			assertEquals(0, estadisticas.resultadosEquipo(equipo1, EstadisticasClub.COMPETENCIAS).get("Victorias"));
		}
	}

	@Test
	@DisplayName("suma la estadistica principal de cada jugador en todos los partidos")
	void estadisticaPorJugador() throws ReglaNegocioException {
		Equipo equipo1 = equipo("Equipo1");
		Equipo equipo2 = equipo("Equipo2");
		Socio luis = equipo1.getMiembros().get(0).getSocio();
		for (int dia = 0; dia < 2; dia++) {
			PartidoInterno p = club.registrarPartidoInterno(equipo1, equipo2, DIA_1.plusDays(dia));
			p.agregarParticipante(luis);
			p.registrarEstadistica(new EstadisticaBaloncesto(luis, 10 + dia * 5, 0));
			p.finalizar(80, 70);
		}

		Map<String, Double> puntos = estadisticas.estadisticaPorJugador(equipo1);

		assertEquals("Puntos", estadisticas.nombreEstadistica(equipo1));
		assertEquals(25, puntos.get(luis.getNombre()));
		assertEquals(0, puntos.get(equipo1.getMiembros().get(1).getSocio().getNombre()));
	}

	@Nested
	@DisplayName("Ingresos netos en 5 dias")
	class IngresosNetos {

		@Test
		@DisplayName("la tienda se cuenta sin el IVA")
		void sinImpuestos() throws ReglaNegocioException {
			ventaTienda(DIA_1, 100000);

			assertEquals(100000, estadisticas.ingresosNetos(DIA_1).get("Tienda"), 0.001);
		}

		@Test
		@DisplayName("la cafeteria se cuenta sin impuestos ni propina")
		void cafeteriaSinPropina() throws ReglaNegocioException {
			VentaCafeteria v = new VentaCafeteria(DIA_1, socio("luis"));
			v.agregarLinea(new Snack("Galleta", 10000), 1);
			v.confirmar();
			club.getTienda().registrarVenta(v);

			assertEquals(10000, estadisticas.ingresosNetos(DIA_1).get("Cafeteria"), 0.001);
		}

		@Test
		@DisplayName("solo cuenta del dia inicial al quinto dia")
		void rangoDeCincoDias() throws ReglaNegocioException {
			ventaTienda(DIA_1.minusDays(1), 50000);
			ventaTienda(DIA_1.plusDays(4), 100000);
			ventaTienda(DIA_1.plusDays(5), 70000);
			club.generarMensualidad(socio("luis"), YearMonth.of(2026, 11), 150000).pagar(DIA_1.plusDays(2));

			Map<String, Double> ingresos = estadisticas.ingresosNetos(DIA_1);

			assertEquals(100000, ingresos.get("Tienda"), 0.001);
			assertEquals(150000, ingresos.get("Mensualidades"), 0.001);
		}
	}
}
