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

    // Campos del formulario
    private String nombre;
    private int    anio;
    private String mensaje;

    // Torneo seleccionado en sesión (usado por otros beans)
    private Torneo torneoActivo;

    // ── Listar ────────────────────────────────────────────────
    public List<Torneo> getTorneos() {
        return service.listarTodos();
    }

    // ── Crear ─────────────────────────────────────────────────
    public void crear() {
        mensaje = service.crear(nombre, anio);
        if (mensaje == null) {
            mensaje = "Torneo creado exitosamente.";
            nombre  = null;
            anio    = 0;
        }
    }

    // ── Seleccionar torneo activo ─────────────────────────────
    public void seleccionar(Torneo t) {
        this.torneoActivo = t;
    }

    // ── Finalizar ─────────────────────────────────────────────
    public void finalizar(int id) {
        mensaje = service.finalizar(id);
        if (mensaje == null) mensaje = "Torneo finalizado.";
        if (torneoActivo != null && torneoActivo.getId() == id)
            torneoActivo = service.buscarPorId(id);
    }

    // ── Getters y Setters ─────────────────────────────────────
    public String  getNombre()       { return nombre; }
    public int     getAnio()         { return anio; }
    public String  getMensaje()      { return mensaje; }
    public Torneo  getTorneoActivo() { return torneoActivo; }

    public void setNombre(String n)      { this.nombre = n; }
    public void setAnio(int a)           { this.anio   = a; }
    public void setTorneoActivo(Torneo t){ this.torneoActivo = t; }
}