package service;

import model.Tarjeta;
import repository.TarjetaRepository;

import java.util.List;
import java.util.Map;

public class TarjetaService {
    private final TarjetaRepository tarjetaRepo    = new TarjetaRepository();
    private final JugadorService    jugadorService = new JugadorService();
    private final PartidoService    partidoService = new PartidoService();

    // Mapa de tipo String → id en tabla TipoTarjeta
    // MIGRADO: la BD v2 tiene tabla TipoTarjeta con ids fijos
    private static final Map<String, Integer> TIPOS = Map.of(
        "Amarilla", 1,
        "Roja",     2
    );

    // ── Listar tarjetas de un partido ─────────────────────────
    public List<Tarjeta> listarPorPartido(int idPartido) {
        return tarjetaRepo.listarPorPartido(idPartido);
    }

    // ── Disciplina por torneo ─────────────────────────────────
    public List<Tarjeta> disciplinaPorTorneo(int idTorneo) {
        return tarjetaRepo.disciplinaPorTorneo(idTorneo);
    }

    // ── Registrar tarjeta (Reglas 5, 15) ──────────────────────
    // MIGRADO: tipo String → idTipo INT via mapa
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

        Integer idTipo = TIPOS.get(tipo);
        if (idTipo == null) return "Tipo de tarjeta no válido.";

        Tarjeta t = new Tarjeta();
        t.setIdPartido(idPartido);
        t.setIdJugador(idJugador);
        t.setIdTipo   (idTipo);
        t.setTipoTarjeta(tipo);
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