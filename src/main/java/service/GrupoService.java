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
    public String crear(String nombre, int idTorneo, int maxGrupos) {
        if (nombre == null || nombre.trim().isEmpty())
            return "El nombre del grupo es obligatorio.";
        if (idTorneo <= 0)
            return "Debe seleccionar un torneo válido.";

        int totalGrupos = repo.contarPorTorneo(idTorneo);
        if (totalGrupos >= maxGrupos)
            return "Este torneo ya tiene el máximo de " + maxGrupos + " grupos permitidos.";

        Grupo g = new Grupo(0, nombre.trim().toUpperCase(), idTorneo);
        boolean ok = repo.insertar(g);
        return ok ? null : "Ya existe un grupo con ese nombre en este torneo.";
    }
    public String agregarEquipoAGrupo(int idGrupo, int idEquipo, int maxPorGrupo) {
        if (idGrupo <= 0) return "Seleccione un grupo válido.";
        if (idEquipo <= 0) return "Seleccione un equipo válido.";
        if (maxPorGrupo <= 0) return "La cantidad máxima por grupo no es válida.";

        int total = repo.contarEquiposPorGrupo(idGrupo);
        if (total >= maxPorGrupo) {
            return "Ese grupo ya está lleno.";
        }

        if (repo.equipoYaEstaEnGrupo(idGrupo, idEquipo)) {
            return "Ese equipo ya está en el grupo.";
        }

        boolean ok = repo.agregarEquipoAGrupo(idGrupo, idEquipo);
        return ok ? null : "No se pudo agregar el equipo al grupo.";
    }
}