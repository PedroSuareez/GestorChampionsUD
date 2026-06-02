package service;

import model.Torneo;
import repository.TorneoRepository;
import java.util.List;

public class TorneoService {

    private final TorneoRepository repo = new TorneoRepository();

    // ── Listar todos ──────────────────────────────────────────
    public List<Torneo> listarTodos() {
        return repo.listarTodos();
    }

    // ── Buscar por ID ─────────────────────────────────────────
    public Torneo buscarPorId(int id) {
        return repo.buscarPorId(id);
    }

    // ── Crear torneo (Regla 15 — campos obligatorios) ─────────
    public String crear(String nombre, int anio, int cantidadEquiposPorGrupo, Integer numeroGrupos) {
        if (nombre == null || nombre.trim().isEmpty())
            return "El nombre del torneo es obligatorio.";
        if (anio < 2025 || anio > 2099)
            return "El año del torneo no es válido.";
        if (cantidadEquiposPorGrupo < 2 || cantidadEquiposPorGrupo > 4)
            return "Los equipos por grupo deben ser entre 2 y 4.";
        if (numeroGrupos == null || (numeroGrupos != 2 && numeroGrupos != 4 && numeroGrupos != 8))
            return "El número de grupos debe ser 2, 4 u 8.";
        Torneo t = new Torneo(0, nombre.trim(), anio, "Activo");
        t.setCantidadEquiposPorGrupo(cantidadEquiposPorGrupo);
        t.setNumeroGrupos(numeroGrupos);
        boolean ok = repo.insertar(t);
        return ok ? null : "Error al guardar el torneo.";
    }

    // ── Finalizar torneo ──────────────────────────────────────
    public String finalizar(int idTorneo) {
        Torneo t = repo.buscarPorId(idTorneo);
        if (t == null)
            return "Torneo no encontrado.";
        if ("Finalizado".equals(t.getEstado()))
            return "El torneo ya está finalizado.";

        boolean ok = repo.cambiarEstado(idTorneo, "Finalizado");
        return ok ? null : "Error al finalizar el torneo.";
    }
    
    public String reactivar(int idTorneo) {
        Torneo t = repo.buscarPorId(idTorneo);
        if (t == null)
            return "Torneo no encontrado.";
        if ("Activo".equals(t.getEstado()))
            return "El torneo ya está activo.";
        boolean ok = repo.cambiarEstado(idTorneo, "Activo");
        return ok ? null : "Error al reactivar el torneo.";
    }

    public String eliminar(int idTorneo) {
        Torneo t = repo.buscarPorId(idTorneo);
        if (t == null)
            return "Torneo no encontrado.";
        boolean ok = repo.eliminar(idTorneo);
        return ok ? null : "Error al eliminar el torneo.";
    }
    
    public boolean validarPassword(int idUsuario, String password) {
        return repo.validarPassword(idUsuario, password);
    }
  
}