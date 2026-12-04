package cds.torneos;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.io.File;
import java.nio.file.Files;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import cds.Club;
import cds.ReglaNegocioException;
import cds.academias.Academia;
import cds.academias.Disciplina;
import cds.academias.Nivel;
import cds.conjunto.CategoriaEdad;
import cds.conjunto.DeporteConjunto;
import cds.conjunto.Equipo;
import cds.persistencia.ArchivoClub;
import cds.usuarios.Socio;

@DisplayName("Inscripcion con consentimiento de la pareja y del equipo")

class InscripcionConfirmacionTest {
	
	private static final LocalDate HOY = LocalDate.of(2026, 11, 11);
	private static final LocalDate INICIO = LocalDate.of(2026, 11, 21);
	private static final LocalDate LIMITE = INICIO.minusDays(3);

	private Club club;
	private Socio ana;
	private Socio beto;
	private Socio caro;
	private Socio dani;
	
	@BeforeEach
	void setUp() throws ReglaNegocioException {
		club = new Club();
		ana = socio("ana");
		beto = socio("beto");
		caro = socio("caro");
		dani = socio("dani");
		Academia tenis = new Academia("Academia de tenis", Disciplina.TENIS, 4);
		club.registrarAcademia(tenis);
		for (Socio s : List.of(ana, beto, caro, dani)) {
			tenis.inscribirSocio(s, Nivel.INTERMEDIO, HOY);
		}
	}

	private Socio socio(String login) throws ReglaNegocioException {
		Socio s = new Socio(login, "1", login, "CC-" + login, HOY.minusYears(25));
		club.registrarUsuario(s);
		return s;
	}

	private Torneo torneoDobles() throws ReglaNegocioException {
		Torneo t = new TorneoRecreativo("Dobles de tenis", new EspecialidadIndividual(Disciplina.TENIS, Nivel.INTERMEDIO, true),
				8, INICIO, LIMITE, 15);
		club.registrarTorneo(t);
		return t;
	}

	@Test
	@DisplayName("en dobles el companero queda pendiente hasta que confirma")
	void companeroPendiente() throws ReglaNegocioException {
		Torneo t = torneoDobles();
		InscripcionTorneo i = club.inscribirEnTorneo(t, new ParejaTorneo(ana, beto), HOY, ana);

		assertFalse(i.isConfirmada());
		assertTrue(i.estaPendiente(beto));
		assertFalse(i.estaPendiente(ana));
		assertEquals(List.of(t), club.torneosPorConfirmar(beto));

		club.confirmarInscripcion(t, beto, HOY);

		assertTrue(i.isConfirmada());
		assertTrue(club.torneosPorConfirmar(beto).isEmpty());
	}

	@Test
	@DisplayName("quien inscribio no tiene nada que confirmar")
	void quienInscribeNoConfirma() throws ReglaNegocioException {
		Torneo t = torneoDobles();
		club.inscribirEnTorneo(t, new ParejaTorneo(ana, beto), HOY, ana);

		assertThrows(ReglaNegocioException.class, () -> club.confirmarInscripcion(t, ana, HOY));
	}

	@Test
	@DisplayName("al iniciar se retiran las inscripciones sin confirmar")
	void iniciarRetiraPendientes() throws ReglaNegocioException {
		Torneo t = torneoDobles();
		InscripcionTorneo confirmada1 = club.inscribirEnTorneo(t, new ParejaTorneo(ana, beto), HOY, ana);
		club.confirmarInscripcion(t, beto, HOY);
		InscripcionTorneo sinConfirmar = club.inscribirEnTorneo(t, new ParejaTorneo(caro, dani), HOY, caro);

		assertThrows(ReglaNegocioException.class, () -> t.iniciar(INICIO));
		assertFalse(t.getInscripciones().contains(sinConfirmar));
		assertTrue(t.getInscripciones().contains(confirmada1));
	}

	@Test
	@DisplayName("el companero que no quiere jugar puede salirse y libera el cupo")
	void companeroRechaza() throws ReglaNegocioException {
		Torneo t = torneoDobles();
		club.inscribirEnTorneo(t, new ParejaTorneo(ana, beto), HOY, ana);

		club.desinscribirDeTorneo(t, beto, HOY);

		assertNull(t.buscarInscripcion(ana));
	}

	@Test
	@DisplayName("solo el capitan inscribe o retira al equipo")
	void soloCapitan() throws ReglaNegocioException {
		Equipo equipo = new Equipo("Seneca Basket", DeporteConjunto.BALONCESTO, CategoriaEdad.MAYORES, 12);
		club.registrarEquipo(equipo);
		Socio[] jugadores = { ana, beto, caro, dani, socio("eli") };
		for (int k = 0; k < jugadores.length; k++) {
			equipo.agregarJugador(jugadores[k], "Base", k + 1, HOY);
		}
		Torneo t = new TorneoRecreativo("Copa de baloncesto",
				new EspecialidadConjunto(DeporteConjunto.BALONCESTO, CategoriaEdad.MAYORES), 4, INICIO, LIMITE, 15);
		club.registrarTorneo(t);
		EquipoTorneo participante = new EquipoTorneo(equipo);
		assertEquals(ana, participante.getCapitan());

		assertThrows(ReglaNegocioException.class, () -> club.inscribirEnTorneo(t, new EquipoTorneo(equipo), HOY, beto));

		InscripcionTorneo i = club.inscribirEnTorneo(t, participante, HOY, ana);
		assertTrue(i.isConfirmada());
		assertThrows(ReglaNegocioException.class, () -> club.desinscribirDeTorneo(t, beto, HOY));
		club.desinscribirDeTorneo(t, ana, HOY);
		assertTrue(t.getInscripciones().isEmpty());
	}

	@Test
	@DisplayName("los pendientes se guardan y se cargan del archivo")
	void persistencia() throws Exception {
		Torneo t = torneoDobles();
		club.inscribirEnTorneo(t, new ParejaTorneo(ana, beto), HOY, ana);
		File carpeta = Files.createTempDirectory("cds-confirmacion").toFile();

		ArchivoClub.guardar(club, carpeta.getPath());
		Club cargado = ArchivoClub.cargar(carpeta.getPath());

		InscripcionTorneo i = cargado.buscarTorneo("Dobles de tenis").getInscripciones().get(0);
		assertFalse(i.isConfirmada());
		assertEquals("beto", i.getPendientes().get(0).getLogin());
	}

}
