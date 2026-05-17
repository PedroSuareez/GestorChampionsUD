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
    public String crear(String nombre, int anio) {
        if (nombre == null || nombre.trim().isEmpty())
            return "El nombre del torneo es obligatorio.";
        if (anio < 2000 || anio > 2100)
            return "El año del torneo no es válido.";

        Torneo t = new Torneo(0, nombre.trim(), anio, "Activo");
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
}