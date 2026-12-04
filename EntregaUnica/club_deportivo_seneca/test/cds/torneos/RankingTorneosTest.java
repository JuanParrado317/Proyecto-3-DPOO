package cds.torneos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.ArrayList;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import cds.Club;
import cds.ReglaNegocioException;
import cds.academias.Academia;
import cds.academias.Disciplina;
import cds.academias.Nivel;
import cds.competencias.Liga;
import cds.conjunto.CategoriaEdad;
import cds.conjunto.DeporteConjunto;
import cds.conjunto.Equipo;
import cds.usuarios.Socio;

@DisplayName("RankingTorneos")
class RankingTorneosTest {

	private static final LocalDate HOY = LocalDate.of(2026, 11, 11);
	private static final LocalDate INICIO = LocalDate.of(2026, 11, 21);
	private static final LocalDate LIMITE = INICIO.minusDays(3);
	private static final EspecialidadIndividual TENIS_INTERMEDIO = new EspecialidadIndividual(Disciplina.TENIS,Nivel.INTERMEDIO, false);
	private static final EspecialidadIndividual DOBLES_INTERMEDIO = new EspecialidadIndividual(Disciplina.TENIS, Nivel.INTERMEDIO, true);

	private Club club;
	private Academia tenis;
	private RankingTorneos ranking;
	private int documentos;

	@BeforeEach
	void setUp() throws ReglaNegocioException {
		club = new Club();
		tenis = new Academia("Tenis", Disciplina.TENIS, 2);
		club.registrarAcademia(tenis);
		ranking = new RankingTorneos(club);
		documentos = 0;
	}

	private Socio jugador(String login, Nivel nivel, double puntaje) throws ReglaNegocioException {
		Socio s = sinAcademia(login);
		tenis.inscribirSocio(s, nivel, HOY).restaurarRanking(puntaje, new ArrayList<>());
		return s;
	}

	private Socio sinAcademia(String login) {
		documentos++;
		return new Socio(login, "1", login, "D" + documentos, LocalDate.of(2000, 1, 1));
	}

	private Torneo torneo(EspecialidadIndividual especialidad) throws ReglaNegocioException {
		return new TorneoCompetitivo("Abierto", especialidad, 10, INICIO, LIMITE, 50000);
	}

	@Nested
	@DisplayName("Puntaje de  participante")
	class Puntaje {

		@Test
		@DisplayName("un jugador individual tiene el puntaje de su academia nivel correspondiente")
		void individual() throws ReglaNegocioException {
			Socio luis = jugador("luis", Nivel.INTERMEDIO, 1200);
			assertEquals(1200, ranking.puntaje(new JugadorTorneo(luis), TENIS_INTERMEDIO));
		}

		@Test
		@DisplayName("jugador inscrito en otro nivel tiene puntaje 0")
		void otroNivel() throws ReglaNegocioException {
			Socio luis = jugador("luis", Nivel.PRINCIPIANTE, 1200);
			assertEquals(0, ranking.puntaje(new JugadorTorneo(luis), TENIS_INTERMEDIO));
		}

		@Test
		@DisplayName("un jugador que no esta en la academia tiene puntaje 0")
		void sinAcademia() {
			Socio luis = RankingTorneosTest.this.sinAcademia("luis");
			assertEquals(0, ranking.puntaje(new JugadorTorneo(luis), TENIS_INTERMEDIO));
		}

		@Test
		@DisplayName("una pareja tiene el promedio de sus dos jugadores")
		void pareja() throws ReglaNegocioException {
			Socio luis = jugador("luis", Nivel.INTERMEDIO, 1200);
			Socio santiago = jugador("santiago", Nivel.INTERMEDIO, 1000);
			assertEquals(1100, ranking.puntaje(new ParejaTorneo(luis, santiago), DOBLES_INTERMEDIO));
		}

		@Test
		@DisplayName("un equipo suma sus puntos en todas las ligas")
		void equipo() throws ReglaNegocioException {
			Equipo equipo1 = new Equipo("Equipo1", DeporteConjunto.FUTBOL, CategoriaEdad.SUB_15, 20);
			Liga liga1 = new Liga("Liga1", "Club", 2026, DeporteConjunto.FUTBOL, CategoriaEdad.SUB_15, 7, 3, 1);
			Liga liga2 = new Liga("Liga2", "Club", 2026, DeporteConjunto.FUTBOL, CategoriaEdad.SUB_15, 7, 3, 1);
			club.registrarCompetencia(liga1);
			club.registrarCompetencia(liga2);
			liga1.restaurarPuntos(equipo1, 9);
			liga2.restaurarPuntos(equipo1, 4);
			EspecialidadConjunto futbol = new EspecialidadConjunto(DeporteConjunto.FUTBOL, CategoriaEdad.SUB_15);

			assertEquals(13, ranking.puntaje(new EquipoTorneo(equipo1), futbol));
			assertEquals(13, ranking.desempenoEquipo(equipo1));
		}
	}

	@Nested
	@DisplayName("Cupo preferencial")
	class Preferencial {

		@Test
		@DisplayName("solo los K mejores del nivel son preferenciales")
		void topK() throws ReglaNegocioException {
			Socio luis = jugador("luis", Nivel.INTERMEDIO, 1400);
			Socio santiago = jugador("santiago", Nivel.INTERMEDIO, 1300);
			Socio nicolas = jugador("nicolas", Nivel.INTERMEDIO, 1200);
			jugador("juandavid", Nivel.INTERMEDIO, 1100);
			Torneo t = torneo(TENIS_INTERMEDIO);

			assertTrue(ranking.esPreferencial(new JugadorTorneo(luis), t));
			assertTrue(ranking.esPreferencial(new JugadorTorneo(santiago), t));
			assertFalse(ranking.esPreferencial(new JugadorTorneo(nicolas), t));
		}

		@Test
		@DisplayName("los jugadores de otro nivel no cuentan para  umbral")
		void otroNivelNoCuenta() throws ReglaNegocioException {
			jugador("ana", Nivel.AVANZADO, 2000);
			jugador("beto", Nivel.AVANZADO, 1900);
			jugador("luis", Nivel.INTERMEDIO, 1400);
			Socio santiago = jugador("santiago", Nivel.INTERMEDIO, 1300);

			assertTrue(ranking.esPreferencial(new JugadorTorneo(santiago), torneo(TENIS_INTERMEDIO)));
		}

		@Test
		@DisplayName("dos jugadores empatados en el ultimo puesto son preferenciales los dos")
		void empateEnUmbral() throws ReglaNegocioException {
			jugador("luis", Nivel.INTERMEDIO, 1400);
			Socio santiago = jugador("santiago", Nivel.INTERMEDIO, 1300);
			Socio nicolas = jugador("nicolas", Nivel.INTERMEDIO, 1300);
			Torneo t = torneo(TENIS_INTERMEDIO);

			assertTrue(ranking.esPreferencial(new JugadorTorneo(santiago), t));
			assertTrue(ranking.esPreferencial(new JugadorTorneo(nicolas), t));
		}

		@Test
		@DisplayName("sin puntaje nunca es preferencial, aunque sobren cupos")
		void sinPuntaje() throws ReglaNegocioException {
			jugador("luis", Nivel.INTERMEDIO, 0);
			Socio santiago = sinAcademia("santiago");
			assertFalse(ranking.esPreferencial(new JugadorTorneo(santiago), torneo(TENIS_INTERMEDIO)));
		}

		@Test
		@DisplayName("con menos jugadores que cupos preferenciales, todos los que tienen puntaje entran")
		void menosJugadoresQueCupos() throws ReglaNegocioException {
			Socio luis = jugador("luis", Nivel.INTERMEDIO, 1000);
			assertTrue(ranking.esPreferencial(new JugadorTorneo(luis), torneo(TENIS_INTERMEDIO)));
		}

		@Test
		@DisplayName("en dobles el umbral es el jugador numero 2K y se compara el promedio de la pareja")
		void dobles() throws ReglaNegocioException {
			jugador("luis", Nivel.INTERMEDIO, 1400);
			jugador("santiago", Nivel.INTERMEDIO, 1300);
			Socio nicolas = jugador("nicolas", Nivel.INTERMEDIO, 1200);
			Socio juandavid = jugador("juandavid", Nivel.INTERMEDIO, 1100);
			Socio ana = jugador("ana", Nivel.INTERMEDIO, 1000);
			Torneo t = torneo(DOBLES_INTERMEDIO);

			assertTrue(ranking.esPreferencial(new ParejaTorneo(nicolas, ana), t));
			assertFalse(ranking.esPreferencial(new ParejaTorneo(juandavid, ana), t)); 
		}
	}
}
