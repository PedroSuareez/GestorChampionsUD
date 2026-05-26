package service;

import model.Equipo;
import model.Grupo;
import repository.EquipoRepository;
import repository.GrupoRepository;
import java.util.List;

public class EquipoService {

    private final EquipoRepository equipoRepo = new EquipoRepository();
    private final GrupoRepository  grupoRepo  = new GrupoRepository();

    // ── Listar por grupo ──────────────────────────────────────
    public List<Equipo> listarPorGrupo(int idGrupo) {
        return equipoRepo.listarPorGrupo(idGrupo);
    }

    // ── Listar por torneo ─────────────────────────────────────
    public List<Equipo> listarPorTorneo(int idTorneo) {
        return equipoRepo.listarPorTorneo(idTorneo);
    }

    // ── Buscar por ID ─────────────────────────────────────────
    public Equipo buscarPorId(int id) {
        return equipoRepo.buscarPorId(id);
    }

    // ── Crear equipo (Regla 2, Regla 15) ─────────────────────
 // EquipoService.java → método crear()
    public String crear(String nombre, String ciudad, int idGrupo, int idTorneo, int maxPorGrupo) {
        if (nombre == null || nombre.trim().isEmpty())
            return "El nombre del equipo es obligatorio.";
        if (ciudad == null || ciudad.trim().isEmpty())
            return "La ciudad es obligatoria.";
        if (idGrupo <= 0)
            return "Debe seleccionar un grupo válido.";
        if (maxPorGrupo <= 0)
            return "La cantidad máxima por grupo no es válida.";

        if (equipoRepo.existeEnTorneo(nombre.trim(), idTorneo))
            return "Ya existe un equipo con ese nombre en este torneo.";

        int total = grupoRepo.contarEquiposPorGrupo(idGrupo);
        if (total >= maxPorGrupo)
            return "Ese grupo ya está lleno.";

        Equipo e = new Equipo(0, nombre.trim(), ciudad.trim(), idGrupo, true);
        boolean ok = equipoRepo.insertar(e);
        return ok ? null : "Error al guardar el equipo.";
    }

    // ── Desactivar equipo (Regla 12) ──────────────────────────
    public String desactivar(int id) {
        Equipo e = equipoRepo.buscarPorId(id);
        if (e == null)
            return "Equipo no encontrado.";
        if (!e.isActivo())
            return "El equipo ya está inactivo.";

        boolean ok = equipoRepo.desactivar(id);
        return ok ? null : "Error al desactivar el equipo.";
    }

    // ── Verificar que dos equipos son del mismo grupo (Regla 3)
    public boolean sonDelMismoGrupo(int idEquipo1, int idEquipo2) {
        Equipo e1 = equipoRepo.buscarPorId(idEquipo1);
        Equipo e2 = equipoRepo.buscarPorId(idEquipo2);
        if (e1 == null || e2 == null) return false;
        return e1.getIdGrupo() == e2.getIdGrupo();
    }
    public String reactivar(int id) {
        Equipo e = equipoRepo.buscarPorId(id);
        if (e == null) return "Equipo no encontrado.";
        if (e.isActivo()) return "El equipo ya está activo.";
        boolean ok = equipoRepo.reactivar(id);
        return ok ? null : "Error al reactivar el equipo.";
    }
}