package cds.torneos;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import cds.ReglaNegocioException;
import cds.usuarios.Usuario;

public class InscripcionTorneo {
	private final Participante participante;
	private final LocalDate fecha;
	private final boolean preferencial;
	private final double montoPagado;
	private final List <Usuario> pendientes;

	public InscripcionTorneo(Participante participante, LocalDate fecha, boolean preferencial, double montoPagado) {
		this.participante = participante;
		this.fecha = fecha;
		this.preferencial = preferencial;
		this.montoPagado = montoPagado;
		this.pendientes = new ArrayList<Usuario>();
	}

	public Participante getParticipante() {
		return participante;
	}

	public LocalDate getFecha() {
		return fecha;
	}

	public boolean isPreferencial() {
		return preferencial;
	}

	public double getMontoPagado() {
		return montoPagado;
	}
	
	public void agregarPendiente(Usuario u) {
		if(!pendientes.contains(u)) {
			pendientes.add(u);
		}
	}
	
	public void confirmar(Usuario u) throws ReglaNegocioException{
		if(!pendientes.remove(u)) {
			throw new ReglaNegocioException(u.getNombre() + " no tiene esta inscripcion pendiente por confirmar");
		}
	}
	
	public boolean isConfirmada() {
		return pendientes.isEmpty();
	}
	
	public boolean estaPendiente(Usuario u) {
		return pendientes.contains(u);
	}
	
	public List<Usuario> getPendientes(){
		return new ArrayList<Usuario>(pendientes);
	}
}
