package service;

import model.Grupo;
import repository.GrupoRepository;
import java.util.List;

public class GrupoService {

    private final GrupoRepository repo = new GrupoRepository();

    // ── Listar grupos de un torneo ────────────────────────────
    public List<Grupo> listarPorTorneo(int idTorneo) {
        return repo.listarPorTorneo(idTorneo);
    }

    // ── Crear grupo (Regla 1, Regla 15) ──────────────────────
    public String crear(String nombre, int idTorneo) {
        if (nombre == null || nombre.trim().isEmpty())
            return "El nombre del grupo es obligatorio.";
        if (idTorneo <= 0)
            return "Debe seleccionar un torneo válido.";

        Grupo g = new Grupo(0, nombre.trim().toUpperCase(), idTorneo);
        boolean ok = repo.insertar(g);
        // Si falla por UNIQUE, el grupo ya existe en ese torneo
        return ok ? null : "Ya existe un grupo con ese nombre en este torneo.";
    }
}