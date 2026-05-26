package bean;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import model.Grupo;
import service.GrupoService;

import java.io.Serializable;
import java.util.List;

@Named
@RequestScoped
public class GrupoBean implements Serializable {

	private final GrupoService service = new GrupoService();
	private Integer idGrupoSeleccionado;
	private Integer idEquipoSeleccionado;
	private String mensajeAsignacion;

	@Inject
	private TorneoBean torneoBean;

	private String nombre;
	private String mensaje;

	// ── Listar grupos del torneo activo ───────────────────────
	public List<Grupo> getGrupos() {
		if (torneoBean.getTorneoActivo() == null)
			return List.of();
		return service.listarPorTorneo(torneoBean.getTorneoActivo().getId());
	}

	// ── Crear ─────────────────────────────────────────────────
	public void crear() {
	    if (torneoBean.getTorneoActivo() == null) {
	        mensaje = "Seleccione un torneo primero.";
	        return;
	    }
	    int maxGrupos = torneoBean.getTorneoActivo().getNumeroGrupos() != null 
	                    ? torneoBean.getTorneoActivo().getNumeroGrupos() 
	                    : 8;
	    mensaje = service.crear(nombre, torneoBean.getTorneoActivo().getId(), maxGrupos);
	    if (mensaje == null) {
	        mensaje = "Grupo creado exitosamente.";
	        nombre = null;
	    }
	}
	public void agregarEquipoAGrupo() {
	    if (torneoBean.getTorneoActivo() == null) {
	        mensajeAsignacion = "Seleccione un torneo primero.";
	        return;
	    }

	    String error = service.agregarEquipoAGrupo(
	        idGrupoSeleccionado,
	        idEquipoSeleccionado,
	        torneoBean.getTorneoActivo().getCantidadEquiposPorGrupo()
	    );

	    if (error != null) {
	        mensajeAsignacion = error;
	        return;
	    }

	    mensajeAsignacion = "Equipo agregado al grupo correctamente.";
	    idEquipoSeleccionado = null;
	}

	// ── Getters y Setters ─────────────────────────────────────
	public String getNombre() {
		return nombre;
	}

	public String getMensaje() {
		return mensaje;
	}

	public void setNombre(String n) {
		this.nombre = n;
	}
	
}