package bean;

import jakarta.enterprise.context.SessionScoped;

import jakarta.inject.Inject;
import jakarta.inject.Named;
import model.Equipo;
import model.Partido;
import service.EquipoService;
import service.PartidoService;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

@Named
@SessionScoped
public class PartidoBean implements Serializable {

	private final PartidoService partidoService = new PartidoService();
	private final EquipoService equipoService = new EquipoService();

	@Inject
	private TorneoBean torneoBean;

	// Campos formulario grupos
	private int idEquipoLocal;
	private int idEquipoVisitante;
	private LocalDate fecha;
	private String fase = "GRUPOS";

	// Campos resultado
	private int idPartido;
	private int golesLocal;
	private int golesVisitante;

	private String mensaje;

	// ── Listar partidos de grupos ─────────────────────────────
	public List<Partido> getPartidosGrupos() {
		if (torneoBean.getTorneoActivo() == null)
			return List.of();
		return partidoService.listarPorTorneoYFase(torneoBean.getTorneoActivo().getId(), "GRUPOS");
	}

	// ── Listar partidos eliminatorios ─────────────────────────
	public List<Partido> getPartidosEliminatorios() {
		if (torneoBean.getTorneoActivo() == null)
			return List.of();
		int id = torneoBean.getTorneoActivo().getId();
		List<Partido> lista = new java.util.ArrayList<>();
		lista.addAll(partidoService.listarPorTorneoYFase(id, "CUARTOS"));
		lista.addAll(partidoService.listarPorTorneoYFase(id, "SEMIFINAL"));
		lista.addAll(partidoService.listarPorTorneoYFase(id, "FINAL"));
		return lista;
	}

	// ── Equipos disponibles ───────────────────────────────────
	public List<Equipo> getEquipos() {
		if (torneoBean.getTorneoActivo() == null)
			return List.of();
		return equipoService.listarPorTorneo(torneoBean.getTorneoActivo().getId());
	}

	// ── Programar partido de grupos (Reglas 3, 4) ─────────────
	public void programarGrupos() {
		if (torneoBean.getTorneoActivo() == null) {
			mensaje = "Seleccione un torneo primero.";
			return;
		}
		mensaje = partidoService.programarGrupos(idEquipoLocal, idEquipoVisitante, fecha,
				torneoBean.getTorneoActivo().getId());
		if (mensaje == null) {
			mensaje = "Partido programado exitosamente.";
			idEquipoLocal = 0;
			idEquipoVisitante = 0;
			fecha = null;
		}
	}

	// ── Programar partido eliminatorio (Regla 14) ─────────────
	public void programarEliminatoria() {
		if (torneoBean.getTorneoActivo() == null) {
			mensaje = "Seleccione un torneo primero.";
			return;
		}
		mensaje = partidoService.programarEliminatoria(idEquipoLocal, idEquipoVisitante, fecha, fase,
				torneoBean.getTorneoActivo().getId());
		if (mensaje == null) {
			mensaje = "Partido eliminatorio programado.";
			idEquipoLocal = 0;
			idEquipoVisitante = 0;
			fecha = null;
		}
	}

	// ── Registrar resultado (Regla 7) ─────────────────────────
	public void registrarResultado() {
		mensaje = partidoService.registrarResultado(idPartido, golesLocal, golesVisitante);
		if (mensaje == null)
			mensaje = "Resultado registrado exitosamente.";
	}

	// ── Getters y Setters ─────────────────────────────────────
	public int getIdEquipoLocal() {
		return idEquipoLocal;
	}

	public int getIdEquipoVisitante() {
		return idEquipoVisitante;
	}

	public LocalDate getFecha() {
		return fecha;
	}

	public String getFase() {
		return fase;
	}

	public int getIdPartido() {
		return idPartido;
	}

	public int getGolesLocal() {
		return golesLocal;
	}

	public int getGolesVisitante() {
		return golesVisitante;
	}

	public String getMensaje() {
		return mensaje;
	}

	public void setIdEquipoLocal(int v) {
		this.idEquipoLocal = v;
	}

	public void setIdEquipoVisitante(int v) {
		this.idEquipoVisitante = v;
	}

	public void setFecha(LocalDate f) {
		this.fecha = f;
	}

	public void setFase(String f) {
		this.fase = f;
	}

	public void setIdPartido(int p) {
		this.idPartido = p;
	}

	public void setGolesLocal(int g) {
		this.golesLocal = g;
	}

	public void setGolesVisitante(int g) {
		this.golesVisitante = g;
	}
}