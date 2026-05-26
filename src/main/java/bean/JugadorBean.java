package bean;

import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import model.Equipo;
import model.Jugador;
import service.EquipoService;
import service.JugadorService;

import java.io.Serializable;
import java.util.List;

@Named
//✅ Después
@SessionScoped
public class JugadorBean implements Serializable {

	private final JugadorService jugadorService = new JugadorService();
	private final EquipoService equipoService = new EquipoService();

	@Inject
	private TorneoBean torneoBean;

	private String nombre;
	private String apellido;
	private int numeroCamiseta;
	private String posicion;
	private int idEquipo;
	private String mensaje;

	// ── Listar jugadores del equipo seleccionado ──────────────
	public List<Jugador> getJugadoresPorEquipo() {
	    int id = idEquipoFiltro > 0 ? idEquipoFiltro : idEquipo;
	    if (id <= 0) return List.of();
	    return jugadorService.listarPorEquipo(id);
	}

	// ── Equipos disponibles para el formulario ────────────────
	public List<Equipo> getEquipos() {
		if (torneoBean.getTorneoActivo() == null)
			return List.of();
		return equipoService.listarPorTorneo(torneoBean.getTorneoActivo().getId());
	}

	// ── Crear jugador (Reglas 6, 15) ──────────────────────────
	public void crear() {
		mensaje = jugadorService.crear(nombre, apellido, numeroCamiseta, posicion, idEquipo);
		if (mensaje == null) {
			mensaje = "Jugador registrado exitosamente.";
			nombre = null;
			apellido = null;
			numeroCamiseta = 0;
			posicion = null;
		}
	}

	// ── Desactivar (Regla 13) ─────────────────────────────────
	public void desactivar(int id) {
		mensaje = jugadorService.desactivar(id);
		if (mensaje == null)
			mensaje = "Jugador desactivado.";
	}
	
	public void reactivar(int id) {
	    String error = jugadorService.reactivar(id);
	    mensaje = (error == null) ? "Jugador reactivado correctamente." : "Error: " + error;
	}
	
	private int idEquipoFiltro;

	public int getIdEquipoFiltro() { return idEquipoFiltro; }
	public void setIdEquipoFiltro(int v) { this.idEquipoFiltro = v; }



	// ── Getters y Setters ─────────────────────────────────────
	public String getNombre() {
		return nombre;
	}

	public String getApellido() {
		return apellido;
	}

	public int getNumeroCamiseta() {
		return numeroCamiseta;
	}

	public String getPosicion() {
		return posicion;
	}

	public int getIdEquipo() {
		return idEquipo;
	}

	public String getMensaje() {
		return mensaje;
	}

	public void setNombre(String n) {
		this.nombre = n;
	}

	public void setApellido(String a) {
		this.apellido = a;
	}

	public void setNumeroCamiseta(int nc) {
		this.numeroCamiseta = nc;
	}

	public void setPosicion(String p) {
		this.posicion = p;
	}

	public void setIdEquipo(int e) {
		this.idEquipo = e;
	}
}