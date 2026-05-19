package service;

import model.Tarjeta;
import repository.TarjetaRepository;
import java.util.List;

public class TarjetaService {

    private final TarjetaRepository tarjetaRepo    = new TarjetaRepository();
    private final JugadorService    jugadorService = new JugadorService();
    private final PartidoService    partidoService = new PartidoService();

    // ── Listar tarjetas de un partido ─────────────────────────
    public List<Tarjeta> listarPorPartido(int idPartido) {
        return tarjetaRepo.listarPorPartido(idPartido);
    }

    // ── Disciplina por torneo ─────────────────────────────────
    public List<Tarjeta> disciplinaPorTorneo(int idTorneo) {
        return tarjetaRepo.disciplinaPorTorneo(idTorneo);
    }

    // ── Registrar tarjeta (Reglas 5, 15) ──────────────────────
    public String registrar(int idPartido, int idJugador, String tipo, int minuto) {

        // Regla 15 — campos obligatorios
        if (idPartido <= 0) return "Partido no válido.";
        if (idJugador <= 0) return "Jugador no válido.";
        if (tipo == null || (!tipo.equals("Amarilla") && !tipo.equals("Roja")))
            return "El tipo de tarjeta debe ser Amarilla o Roja.";
        if (minuto < 1 || minuto > 120)
            return "El minuto debe estar entre 1 y 120.";

        // Regla 5 — jugador debe pertenecer a uno de los equipos
        var partido = partidoService.buscarPorId(idPartido);
        if (partido == null) return "Partido no encontrado.";

        if (!jugadorService.perteneceAlPartido(idJugador,
                partido.getIdEquipoLocal(),
                partido.getIdEquipoVisitante()))
            return "El jugador no pertenece a ninguno de los equipos del partido.";

        Tarjeta t = new Tarjeta();
        t.setIdPartido(idPartido);
        t.setIdJugador(idJugador);
        t.setTipo     (tipo);
        t.setMinuto   (minuto);

        boolean ok = tarjetaRepo.insertar(t);
        return ok ? null : "Error al registrar la tarjeta.";
    }
    
    public List<Tarjeta> disciplinaPorTorneoFiltrada(int idTorneo) {
        return tarjetaRepo.disciplinaPorTorneoFiltrada(idTorneo);
    }
    
    public List<Object[]> masAmarillas(int idTorneo) {
        return tarjetaRepo.masAmarillas(idTorneo);
    }
    
    public List<Object[]> masRojas(int idTorneo) {
        return tarjetaRepo.masRojas(idTorneo);
    }
}