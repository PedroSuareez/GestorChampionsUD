package service;

import model.Equipo;
import model.Partido;
import repository.PartidoRepository;
import java.time.LocalDate;
import java.util.List;

public class PartidoService {

    private final PartidoRepository partidoRepo = new PartidoRepository();
    private final EquipoService     equipoService = new EquipoService();

    // ── Listar por torneo y fase ──────────────────────────────
    public List<Partido> listarPorTorneoYFase(int idTorneo, String fase) {
        return partidoRepo.listarPorTorneoYFase(idTorneo, fase);
    }

    // ── Buscar por ID ─────────────────────────────────────────
    public Partido buscarPorId(int id) {
        return partidoRepo.buscarPorId(id);
    }

    // ── Programar partido de grupos (Reglas 3, 4, 15) ─────────
    public String programarGrupos(int idEquipoLocal, int idEquipoVisitante,
                                   LocalDate fecha, int idTorneo) {

        // Regla 15 — campos obligatorios
        if (idEquipoLocal <= 0 || idEquipoVisitante <= 0)
            return "Debe seleccionar ambos equipos.";
        if (idEquipoLocal == idEquipoVisitante)
            return "Un equipo no puede jugar contra sí mismo.";
        if (fecha == null)
            return "La fecha es obligatoria.";

        // Regla 3 — ambos equipos deben ser del mismo grupo
        if (!equipoService.sonDelMismoGrupo(idEquipoLocal, idEquipoVisitante))
            return "Los equipos deben pertenecer al mismo grupo.";

        // Regla 4 — no puede existir ya ese partido
        if (partidoRepo.existePartido(idEquipoLocal, idEquipoVisitante, idTorneo, "GRUPOS"))
            return "Ya existe un partido entre estos dos equipos en este torneo.";

        Partido p = new Partido();
        p.setIdEquipoLocal    (idEquipoLocal);
        p.setIdEquipoVisitante(idEquipoVisitante);
        p.setFecha            (fecha);
        p.setFase             ("GRUPOS");
        p.setIdTorneo         (idTorneo);

        boolean ok = partidoRepo.insertar(p);
        return ok ? null : "Error al programar el partido. Verifique que el torneo esté Activo.";
    }

    // ── Programar partido eliminatorio (Regla 14) ─────────────
 // ── Programar partido eliminatorio (Regla 14) ─────────────
    public String programarEliminatoria(int idEquipoLocal, int idEquipoVisitante,
                                         LocalDate fecha, String fase, int idTorneo) {

        if (idEquipoLocal <= 0 || idEquipoVisitante <= 0)
            return "Debe seleccionar ambos equipos.";
        if (idEquipoLocal == idEquipoVisitante)
            return "Un equipo no puede jugar contra sí mismo.";
        if (fecha == null)
            return "La fecha es obligatoria.";
        if (fase == null || fase.trim().isEmpty())
            return "La fase es obligatoria.";
        if (fase.equals("GRUPOS"))
            return "Use la opción de fase de grupos para ese tipo de partido.";

        // ← PASO 1: validar que ambos equipos existan y estén activos
        Equipo local     = equipoService.buscarPorId(idEquipoLocal);
        Equipo visitante = equipoService.buscarPorId(idEquipoVisitante);

        if (local == null || visitante == null)
            return "Uno de los equipos seleccionados no existe.";
        if (!local.isActivo() || !visitante.isActivo())
            return "Ambos equipos deben estar activos para programar un partido.";

        // ← PASO 2: validar que NO sean del mismo grupo
        if (local.getIdGrupo() == visitante.getIdGrupo())
            return "En fase eliminatoria los equipos deben ser de grupos diferentes.";

        // ← PASO 3 (bonus): evitar duplicar un partido eliminatorio ya existente
        if (partidoRepo.existePartido(idEquipoLocal, idEquipoVisitante, idTorneo, fase))
            return "Ya existe un partido entre estos equipos en esta fase.";

        Partido p = new Partido();
        p.setIdEquipoLocal    (idEquipoLocal);
        p.setIdEquipoVisitante(idEquipoVisitante);
        p.setFecha            (fecha);
        p.setFase             (fase);
        p.setIdTorneo         (idTorneo);

        boolean ok = partidoRepo.insertar(p);
        return ok ? null : "Error al programar el partido eliminatorio.";
    }

    // ── Registrar resultado (Regla 7) ─────────────────────────
    public String registrarResultado(int idPartido, int golesLocal, int golesVisitante) {
        if (golesLocal < 0 || golesVisitante < 0)
            return "Los goles no pueden ser negativos.";

        boolean ok = partidoRepo.registrarResultado(idPartido, golesLocal, golesVisitante);
        return ok ? null : "Error al registrar el resultado. El torneo puede estar Finalizado.";
    }

    // ── Verificar si todos los partidos de grupos tienen resultado
    // Regla 10 ────────────────────────────────────────────────
    public boolean todosLosPartidosTienenResultado(int idTorneo) {
        return partidoRepo.todosConResultado(idTorneo);
    }
}