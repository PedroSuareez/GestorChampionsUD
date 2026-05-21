package bean;

import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Named;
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
    private String mensaje;
    private Integer numeroGrupos;

    private Torneo torneoActivo;

    public List<Torneo> getTorneos() {
        return service.listarTodos();
    }

    public void crear() {
        if (nombre == null || nombre.trim().isEmpty()) {
            mensaje = "El nombre es obligatorio.";
            return;
        }
        if (anio == null || anio < 2025 || anio > 2099) {
            mensaje = "El año no es válido.";
            return;
        }
        if (cantidadEquiposPorGrupo == null || cantidadEquiposPorGrupo < 2 || cantidadEquiposPorGrupo > 4) {
            mensaje = "Los equipos por grupo deben ser entre 2 y 4.";
            return;
        }
        if (numeroGrupos == null || numeroGrupos < 2 || numeroGrupos > 8) {
            mensaje = "El número de grupos debe ser entre 2 y 8.";
            return;
        }
        if (formatoEliminatoria == null || formatoEliminatoria.trim().isEmpty()) {
            mensaje = "Seleccione un formato de eliminatoria.";
            return;
        }
        String error = service.crear(nombre, anio, cantidadEquiposPorGrupo, numeroGrupos, formatoEliminatoria);
        if (error != null) {
            mensaje = error;
            return;
        }
        mensaje = "Torneo creado correctamente.";
        formatoEliminatoria = null;
        numeroGrupos = null;
    }

    public void seleccionar(Torneo t) {
        this.torneoActivo = t;
    }

    public void finalizar(int id) {
        mensaje = service.finalizar(id);
        if (mensaje == null) mensaje = "Torneo finalizado.";
        if (torneoActivo != null && torneoActivo.getId() == id) {
            torneoActivo = service.buscarPorId(id);
        }
    }
    
    private String formatoEliminatoria;

    public void actualizarFormato() {
        if (torneoActivo == null) {
            mensaje = "Seleccione un torneo primero.";
            return;
        }
        mensaje = service.actualizarFormato(torneoActivo.getId(), formatoEliminatoria);
        if (mensaje == null) {
            mensaje = "Formato actualizado correctamente.";
            torneoActivo = service.buscarPorId(torneoActivo.getId());
        }
    }

    public String getFormatoEliminatoria() { return formatoEliminatoria; }
    public void setFormatoEliminatoria(String f) { this.formatoEliminatoria = f; }

    public String getNombre() {
        return nombre;
    }

    public Integer getAnio() {
        return anio;
    }

    public Integer getCantidadEquiposPorGrupo() {
        return cantidadEquiposPorGrupo;
    }

    public String getMensaje() {
        return mensaje;
    }

    public Torneo getTorneoActivo() {
        return torneoActivo;
    }

    public void setNombre(String n) {
        this.nombre = n;
    }

    public void setAnio(Integer a) {
        this.anio = a;
    }

    public void setCantidadEquiposPorGrupo(Integer cantidadEquiposPorGrupo) {
        this.cantidadEquiposPorGrupo = cantidadEquiposPorGrupo;
    }

    public void setTorneoActivo(Torneo t) {
        this.torneoActivo = t;
    }
    public Integer getNumeroGrupos() { return numeroGrupos; }
    public void setNumeroGrupos(Integer n) { this.numeroGrupos = n; }
}