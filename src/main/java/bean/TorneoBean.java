package bean;

import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Named;
import jakarta.enterprise.inject.spi.CDI;
import model.Torneo;
import service.TorneoService;
import java.io.Serializable;
import java.util.List;

@Named
@SessionScoped
public class TorneoBean implements Serializable {

	private final TorneoService service = new TorneoService();

	private String nombre;
	private Integer anio;
	private Integer cantidadEquiposPorGrupo;
	private Integer numeroGrupos;
	private String mensaje;
	private Torneo torneoActivo;

	private String passwordBorrar;
	private Integer idTorneoAEliminar;

	// ── Listar ────────────────────────────────────────────────
	public List<Torneo> getTorneos() {
		return service.listarTodos();
	}

	// ── Crear ─────────────────────────────────────────────────
	public void crear() {
		if (nombre == null || nombre.trim().isEmpty()) {
			mensaje = "El nombre es obligatorio.";
			return;
		}
		if (anio == null || anio < 2025 || anio > 2099) {
			mensaje = "El año no es válido.";
			return;
		}
		if (cantidadEquiposPorGrupo == null || cantidadEquiposPorGrupo < 2) {
			mensaje = "Los equipos por grupo deben ser al menos 2.";
			return;
		}
		if (numeroGrupos == null || (numeroGrupos != 2 && numeroGrupos != 4 && numeroGrupos != 8)) {
			mensaje = "El número de grupos debe ser 2, 4 u 8.";
			return;
		}
		String error = service.crear(nombre, anio, cantidadEquiposPorGrupo, numeroGrupos);
		if (error != null) {
			mensaje = error;
			return;
		}
		mensaje = "Torneo creado correctamente.";
		nombre = null;
		anio = null;
		cantidadEquiposPorGrupo = null;
		numeroGrupos = null;
	}

	// ── Seleccionar ───────────────────────────────────────────
	public void seleccionar(Torneo t) {
		this.torneoActivo = t;
	}

	// ── Finalizar ─────────────────────────────────────────────
	public void finalizar(int id) {
		mensaje = service.finalizar(id);
		if (mensaje == null)
			mensaje = "Torneo finalizado.";
		if (torneoActivo != null && torneoActivo.getId() == id)
			torneoActivo = service.buscarPorId(id);
	}

	// ── Reactivar ─────────────────────────────────────────────
	public void reactivar(int id) {
		mensaje = service.reactivar(id);
		if (mensaje == null)
			mensaje = "Torneo reactivado.";
		if (torneoActivo != null && torneoActivo.getId() == id)
			torneoActivo = service.buscarPorId(id);
	}

	// ── Preparar eliminar ─────────────────────────────────────
	public void prepararEliminar(int id) {
		this.idTorneoAEliminar = id;
		this.passwordBorrar = null;
		this.mensaje = null;
	}

	// ── Eliminar ──────────────────────────────────────────────
	public void eliminar() {
	    if (idTorneoAEliminar == null) {
	        mensaje = "No se seleccionó torneo.";
	        return;
	    }
	    if (passwordBorrar == null || passwordBorrar.trim().isEmpty()) {
	        mensaje = "Ingresa tu contraseña.";
	        return;
	    }
	    UsuarioBean usuarioBean = CDI.current().select(UsuarioBean.class).get();
	    int idUsuarioActivo = usuarioBean.getUsuarioActivo().getId();

	    if (!service.validarPassword(idUsuarioActivo, passwordBorrar)) {
	        mensaje = "Contraseña incorrecta.";
	        return;
	    }
	    mensaje = service.eliminar(idTorneoAEliminar);
	    if (mensaje == null) {
	        mensaje = "Torneo eliminado.";
	        if (torneoActivo != null && torneoActivo.getId() == idTorneoAEliminar)
	            torneoActivo = null;
	        idTorneoAEliminar = null;
	        passwordBorrar = null;
	    }
	}

	// ── Getters y Setters ─────────────────────────────────────
	public String getNombre() {
		return nombre;
	}

	public void setNombre(String n) {
		this.nombre = n;
	}

	public Integer getAnio() {
		return anio;
	}

	public void setAnio(Integer a) {
		this.anio = a;
	}

	public Integer getCantidadEquiposPorGrupo() {
		return cantidadEquiposPorGrupo;
	}

	public void setCantidadEquiposPorGrupo(Integer c) {
		this.cantidadEquiposPorGrupo = c;
	}

	public Integer getNumeroGrupos() {
		return numeroGrupos;
	}

	public void setNumeroGrupos(Integer n) {
		this.numeroGrupos = n;
	}

	public String getMensaje() {
		return mensaje;
	}

	public Torneo getTorneoActivo() {
		return torneoActivo;
	}

	public void setTorneoActivo(Torneo t) {
		this.torneoActivo = t;
	}

	public String getPasswordBorrar() {
		return passwordBorrar;
	}

	public void setPasswordBorrar(String p) {
		this.passwordBorrar = p;
	}

	public Integer getIdTorneoAEliminar() {
		return idTorneoAEliminar;
	}

	public void setIdTorneoAEliminar(Integer i) {
		this.idTorneoAEliminar = i;
	}
}