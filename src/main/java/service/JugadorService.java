package service;

import model.Jugador;
import repository.GolRepository;
import repository.JugadorRepository;

import java.util.List;
import java.util.Map;

public class JugadorService {
    private final JugadorRepository repo = new JugadorRepository();

    // Mapa de posición String → id en tabla Posicion
    // MIGRADO: la BD v2 tiene tabla Posicion con ids fijos
    private static final Map<String, Integer> POSICIONES = Map.of(
        "Portero",   1,
        "Defensa",   2,
        "Mediocampista", 3,
        "Delantero", 4
    );

    // ── Listar por equipo ─────────────────────────────────────
    public List<Jugador> listarPorEquipo(int idEquipo) {
        return repo.listarPorEquipo(idEquipo);
    }

    // ── Listar jugadores de los dos equipos de un partido ─────
    // Regla 5
    public List<Jugador> listarPorPartido(int idEquipoLocal, int idEquipoVisitante) {
        return repo.listarPorPartido(idEquipoLocal, idEquipoVisitante);
    }

    // ── Crear jugador (Reglas 6, 15) ──────────────────────────
    // MIGRADO: posicion String → idPosicion INT via mapa
    public String crear(String nombre, String apellido,
                        int numeroCamiseta, String posicion, int idEquipo) {
        if (nombre == null || nombre.trim().isEmpty())
            return "El nombre es obligatorio.";
        if (apellido == null || apellido.trim().isEmpty())
            return "El apellido es obligatorio.";
        if (numeroCamiseta < 1 || numeroCamiseta > 99)
            return "El número de camiseta debe estar entre 1 y 99.";
        if (posicion == null || posicion.trim().isEmpty())
            return "La posición es obligatoria.";
        if (idEquipo <= 0)
            return "Debe seleccionar un equipo válido.";

        Integer idPosicion = POSICIONES.get(posicion.trim());
        if (idPosicion == null)
            return "Posición no válida. Use: Portero, Defensa, Mediocampista o Delantero.";

        Jugador j = new Jugador(0, nombre.trim(), apellido.trim(),
                                numeroCamiseta, idPosicion, posicion.trim(), idEquipo, 1);
        boolean ok = repo.insertar(j);
        // Si falla por UNIQUE es porque ya existe ese número en el equipo
        return ok ? null : "Ya existe un jugador con ese número de camiseta en el equipo.";
    }

    // ── Desactivar jugador (Regla 13) ─────────────────────────
    public String desactivar(int id) {
        Jugador j = repo.buscarPorId(id);
        if (j == null)
            return "Jugador no encontrado.";
        if (!j.isActivo())
            return "El jugador ya está inactivo.";
        boolean ok = repo.desactivar(id);
        return ok ? null : "Error al desactivar el jugador.";
    }

    // ── Verificar que un jugador pertenece a uno de los equipos
    // del partido (Regla 5) ────────────────────────────────────
    public boolean perteneceAlPartido(int idJugador,
                                       int idEquipoLocal,
                                       int idEquipoVisitante) {
        List<Jugador> jugadores = repo.listarPorPartido(idEquipoLocal, idEquipoVisitante);
        return jugadores.stream().anyMatch(j -> j.getId() == idJugador);
    }

    public String reactivar(int id) {
        Jugador j = repo.buscarPorId(id);
        if (j == null) return "Jugador no encontrado.";
        if (j.isActivo()) return "El jugador ya está activo.";
        boolean ok = repo.reactivar(id);
        return ok ? null : "Error al reactivar el jugador.";
    }
    private final GolRepository golRepo = new GolRepository();

    public String avisoDesactivar(int idJugador) {
        int goles = golRepo.contarPorJugador(idJugador);
        if (goles > 0)
            return "⚠️ Este jugador tiene " + goles + " gol(es) registrado(s). "
                 + "Desactivarlo no borrará sus goles, pero puede generar "
                 + "inconsistencias en estadísticas si se reactiva en otro equipo.";
        return null;
    }
}
