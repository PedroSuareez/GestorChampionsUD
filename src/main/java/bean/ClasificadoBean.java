package bean;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import model.TablaPosiciones;
import service.ClasificadoService;
import service.PartidoService;
import java.io.Serializable;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;

@Named
@RequestScoped
public class ClasificadoBean implements Serializable {

    private final ClasificadoService clasificadoService = new ClasificadoService();
    private final PartidoService     partidoService     = new PartidoService();

    @Inject
    private TorneoBean torneoBean;

    public List<TablaPosiciones> getTabla() {
        if (torneoBean.getTorneoActivo() == null) return List.of();
        return clasificadoService.tablaPorTorneo(torneoBean.getTorneoActivo().getId());
    }

    // Agrupa la tabla por nombre de grupo para mostrar secciones
    public Map<String, List<TablaPosiciones>> getTablaAgrupada() {
        Map<String, List<TablaPosiciones>> mapa = new LinkedHashMap<>();
        for (TablaPosiciones t : getTabla()) {
            mapa.computeIfAbsent(t.getGrupo(), k -> new java.util.ArrayList<>()).add(t);
        }
        return mapa;
    }

    public boolean isPosicionesDisponibles() {
        if (torneoBean.getTorneoActivo() == null) return false;
        return partidoService.todosLosPartidosTienenResultado(
            torneoBean.getTorneoActivo().getId());
    }
}