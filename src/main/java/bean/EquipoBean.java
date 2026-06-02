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
    private Integer idGrupo;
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

        Integer maxPorGrupo = torneoBean.getTorneoActivo().getCantidadEquiposPorGrupo();
        if (maxPorGrupo == null || maxPorGrupo <= 0) {
            mensaje = "Error: el torneo no tiene configurada la cantidad de equipos por grupo.";
            return;
        }

        String error = equipoService.crear(
            nombre, ciudad, idGrupo,
            torneoBean.getTorneoActivo().getId(),
            maxPorGrupo
        );

        if (error == null) {
            mensaje = "✅ Equipo registrado exitosamente.";
            nombre = null;
            ciudad = null;
            idGrupo = 0;
        } else {
            mensaje = "Error: " + error;
        }
    }
    public void desactivar(int id) {
        String error = equipoService.desactivar(id);
        mensaje = (error == null) ? "Equipo desactivado correctamente." : "Error: " + error;
    }
    
    public static class GrupoEquipos {
        private final String nombreGrupo;
        private final List<Equipo> equipos;
        public GrupoEquipos(String nombreGrupo, List<Equipo> equipos) {
            this.nombreGrupo = nombreGrupo;
            this.equipos = equipos;
        }
        public String getNombreGrupo() { return nombreGrupo; }
        public List<Equipo> getEquipos() { return equipos; }
    }

    public List<GrupoEquipos> getEquiposAgrupados() {
        java.util.Map<String, List<Equipo>> mapa = new java.util.LinkedHashMap<>();
        for (Equipo e : getEquipos()) {
            mapa.computeIfAbsent(e.getNombreGrupo(), k -> new java.util.ArrayList<>()).add(e);
        }
        List<GrupoEquipos> resultado = new java.util.ArrayList<>();
        for (java.util.Map.Entry<String, List<Equipo>> entry : mapa.entrySet()) {
            resultado.add(new GrupoEquipos(entry.getKey(), entry.getValue()));
        }
        return resultado;
    }
    
    public void reactivar(int id) {
        String error = equipoService.reactivar(id);
        mensaje = (error == null) ? "Equipo reactivado correctamente." : "Error: " + error;
    }

    // ── Getters ───────────────────────────────────────────────
    public String getNombre()  { return nombre; }
    public String getCiudad()  { return ciudad; }
    public String getMensaje() { return mensaje; }

    // ── Setters ───────────────────────────────────────────────
    public void setNombre(String n)  { this.nombre  = n; }
    public void setCiudad(String c)  { this.ciudad  = c; }
    public void setMensaje(String m) { this.mensaje  = m; }
    public Integer getIdGrupo() { return idGrupo; }
    public void setIdGrupo(Integer g) { this.idGrupo = g; }
}