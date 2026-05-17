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
		mensaje = service.crear(nombre, torneoBean.getTorneoActivo().getId());
		if (mensaje == null) {
			mensaje = "Grupo creado exitosamente.";
			nombre = null;
		}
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