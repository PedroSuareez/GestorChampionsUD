package service;

import model.Gol;
import repository.GolRepository;
import java.util.List;

public class GolService {

    private final GolRepository    golRepo     = new GolRepository();
    private final JugadorService   jugadorService = new JugadorService();
    private final PartidoService   partidoService = new PartidoService();

    // ── Listar goles de un partido ────────────────────────────
    public List<Gol> listarPorPartido(int idPartido) {
        return golRepo.listarPorPartido(idPartido);
    }
    
    public List<model.Goleador> rankingGoleadoresPorTorneo(int idTorneo) {
        return golRepo.rankingGoleadoresPorTorneo(idTorneo);
    }
    

    // ── Registrar gol (Reglas 5, 15) ──────────────────────────
    public String registrar(int idPartido, int idJugador, int minuto) {

        // Regla 15 — campos obligatorios
        if (idPartido <= 0) return "Partido no válido.";
        if (idJugador <= 0) return "Jugador no válido.";
        if (minuto < 1 || minuto > 120)
            return "El minuto debe estar entre 1 y 120.";

        // Regla 5 — jugador debe pertenecer a uno de los equipos
        var partido = partidoService.buscarPorId(idPartido);
        if (partido == null) return "Partido no encontrado.";

        if (!jugadorService.perteneceAlPartido(idJugador,
                partido.getIdEquipoLocal(),
                partido.getIdEquipoVisitante()))
            return "El jugador no pertenece a ninguno de los equipos del partido.";

        Gol g = new Gol();
        g.setIdPartido(idPartido);
        g.setIdJugador(idJugador);
        g.setMinuto   (minuto);

        boolean ok = golRepo.insertar(g);
        return ok ? null : "Error al registrar el gol.";
    }
    public List<Object[]> equiposMasGoleadores(int idTorneo) {
        return golRepo.equiposMasGoleadores(idTorneo);
    }
    
    public List<Object[]> equiposMenosGoleados(int idTorneo) {
        return golRepo.equiposMenosGoleados(idTorneo);
    }
    
    
}