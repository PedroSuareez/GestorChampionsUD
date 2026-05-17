package bean;

import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import model.Equipo;
import model.Grupo;
import service.EquipoService;
import service.GrupoService;

import java.io.Serializable;
import java.util.List;

@Named
@SessionScoped  // ← el cambio más importante
public class EquipoBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private final EquipoService equipoService = new EquipoService();
    private final GrupoService  grupoService  = new GrupoService();

    @Inject
    private TorneoBean torneoBean;

    private String nombre;
    private String ciudad;
    private int    idGrupo;
    private String mensaje;

    public List<Equipo> getEquipos() {
        if (torneoBean.getTorneoActivo() == null) return List.of();
        return equipoService.listarPorTorneo(torneoBean.getTorneoActivo().getId());
    }

    public List<Grupo> getGrupos() {
        if (torneoBean.getTorneoActivo() == null) return List.of();
        return grupoService.listarPorTorneo(torneoBean.getTorneoActivo().getId());
    }

    public void crear() {
        if (torneoBean.getTorneoActivo() == null) {
            mensaje = "Error: no hay torneo activo seleccionado.";
            return;
        }

        // ← Pasa el id del torneo activo
        String error = equipoService.crear(
            nombre, ciudad, idGrupo,
            torneoBean.getTorneoActivo().getId()  // ← nuevo parámetro
        );

        if (error == null) {
            mensaje = "✅ Equipo registrado exitosamente.";
            nombre  = null;
            ciudad  = null;
            idGrupo = 0;
        } else {
            mensaje = "Error: " + error;
        }
    }
    public void desactivar(int id) {
        String error = equipoService.desactivar(id);
        mensaje = (error == null) ? "Equipo desactivado correctamente." : "Error: " + error;
    }

    // ── Getters ───────────────────────────────────────────────
    public String getNombre()  { return nombre; }
    public String getCiudad()  { return ciudad; }
    public int    getIdGrupo() { return idGrupo; }
    public String getMensaje() { return mensaje; }

    // ── Setters ───────────────────────────────────────────────
    public void setNombre(String n)  { this.nombre  = n; }
    public void setCiudad(String c)  { this.ciudad  = c; }
    public void setIdGrupo(int g)    { this.idGrupo = g; }
    public void setMensaje(String m) { this.mensaje  = m; }
}