package cds.interfaz;

import java.awt.BorderLayout;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JFrame;

import cds.Club;
import cds.ReglaNegocioException;
import cds.consola.ConsolaAdministrador;
import cds.consola.ConsolaBase;
import cds.consola.ConsolaEmpleado;
import cds.consola.ConsolaSocio;
import cds.consola.Menu;
import cds.persistencia.ArchivoClub;
import cds.usuarios.Usuario;

@SuppressWarnings("serial")
public class VentanaPrincipal extends JFrame {
	private Club mundo;
	private PanelUsuario pUsuario;
	private PanelMenu pMenu;
	private PanelSalida pSalida;

	private List<Menu> menusAbiertos;

	public VentanaPrincipal(Club club, Usuario usuario) throws ReglaNegocioException {
		this.mundo = club;
		menusAbiertos = new ArrayList<Menu>();


		EntradaSwing entrada = new EntradaSwing(this);
		ConsolaBase[] roles = { new ConsolaAdministrador(), new ConsolaEmpleado(), new ConsolaSocio() };
		Menu menuPrincipal = null;
		String rol = null;
		for (ConsolaBase consola : roles) {
			if (menuPrincipal == null) {
				try {
					menuPrincipal = consola.iniciarSesion(club, entrada, usuario);
					rol = consola.getNombreRol();
				} catch (ReglaNegocioException e) {
					
				}
			}
		}
		if (menuPrincipal == null) {
			throw new ReglaNegocioException("El usuario no tiene un rol con acceso al sistema");
		}

		setLayout(new BorderLayout());
		pUsuario = new PanelUsuario(this, usuario.getNombre(), rol);
		add(pUsuario, BorderLayout.NORTH);
		pMenu = new PanelMenu(this);
		add(pMenu, BorderLayout.WEST);
		pSalida = new PanelSalida();
		add(pSalida, BorderLayout.CENTER);

		pSalida.mostrar("Bienvenido(a), " + usuario.getNombre());
		abrirMenu(menuPrincipal);

		setTitle("Club Deportivo Seneca - " + rol);
		setDefaultCloseOperation(EXIT_ON_CLOSE);
		setSize(1000, 650);
		setLocationRelativeTo(null);
		setVisible(true);
	}

	private void abrirMenu(Menu menu) {
		menusAbiertos.add(menu);
		pMenu.mostrar(menu, menusAbiertos.size() > 1);
	}

	public void volver() {
		if (menusAbiertos.size() > 1) {
			menusAbiertos.remove(menusAbiertos.size() - 1);
			Menu anterior = menusAbiertos.get(menusAbiertos.size() - 1);
			pMenu.mostrar(anterior, menusAbiertos.size() > 1);
		}
	}


	public void ejecutarOpcion(int indice) {
		Menu actual = menusAbiertos.get(menusAbiertos.size() - 1);
		Menu submenu = actual.getSubmenu(indice);
		if (submenu != null) {
			abrirMenu(submenu);
			return;
		}
		PrintStream consola = System.out;
		ByteArrayOutputStream buffer = new ByteArrayOutputStream();
		System.setOut(new PrintStream(buffer));
		try {
			System.out.println("===== " + actual.getTexto(indice) + " =====");
			actual.getAccion(indice).ejecutar();
			ArchivoClub.guardar(mundo, ConsolaBase.CARPETA_DATOS);
		} catch (ReglaNegocioException e) {
			System.out.println("No se pudo completar: " + e.getMessage());
		} catch (IOException e) {
			System.out.println("ERROR: no se pudieron guardar los cambios: " + e.getMessage());
		} catch (RuntimeException e) {
			System.out.println("Error inesperado: " + e.getMessage());
		} finally {
			System.setOut(consola); 
		}
		pSalida.mostrar(buffer.toString());
	}


	public void salir() {
		dispose();
		System.exit(0);
	}
}

