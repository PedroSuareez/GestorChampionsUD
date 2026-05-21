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
    public String crear(String nombre, int anio, int cantidadEquiposPorGrupo, int numeroGrupos, String formato) {
        if (nombre == null || nombre.trim().isEmpty())
            return "El nombre del torneo es obligatorio.";
        if (anio < 2025 || anio > 2099)
            return "El año del torneo no es válido.";
        if (cantidadEquiposPorGrupo < 2 || cantidadEquiposPorGrupo > 4)
            return "Los equipos por grupo deben ser entre 2 y 4.";
        if (numeroGrupos < 2 || numeroGrupos > 8)
            return "El número de grupos debe ser entre 2 y 8.";
        if (formato == null || formato.trim().isEmpty())
            return "Debe seleccionar un formato de eliminatoria.";

        Torneo t = new Torneo(0, nombre.trim(), anio, "Activo");
        t.setCantidadEquiposPorGrupo(cantidadEquiposPorGrupo);
        t.setNumeroGrupos(numeroGrupos);
        t.setFormatoEliminatoria(formato);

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
    public String actualizarFormato(int idTorneo, String formato) {
        if (formato == null || formato.trim().isEmpty())
            return "El formato es obligatorio.";
        List<String> validos = List.of("CLASICO", "DIRECTO", "ALEATORIO", "RANKING");
        if (!validos.contains(formato))
            return "Formato no válido.";
        boolean ok = repo.actualizarFormato(idTorneo, formato);
        return ok ? null : "Error al actualizar el formato.";
    }
    
    List<String> validos = List.of("CLASICO", "DIRECTO", "ALEATORIO", "RANKING");
    
}