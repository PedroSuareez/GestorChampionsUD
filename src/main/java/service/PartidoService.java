package service;

import model.Equipo;
import model.Partido;
import model.TablaPosiciones;
import repository.ClasificadoRepository;
import repository.GolRepository;
import repository.JugadorRepository;
import repository.PartidoRepository;
import repository.TarjetaRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PartidoService {

    private final PartidoRepository partidoRepo = new PartidoRepository();
    private final EquipoService     equipoService = new EquipoService();
    private final ClasificadoRepository clasificadoRepo = new ClasificadoRepository();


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

        // Validar empate en fases eliminatorias
        if (golesLocal == golesVisitante) {
            Partido p = partidoRepo.buscarPorId(idPartido);
            if (p != null && !p.getFase().equals("GRUPOS"))
                return "No se permiten empates en fase eliminatoria ("
                       + p.getFase() + "). Debe haber un ganador.";
        }

        boolean ok = partidoRepo.registrarResultado(idPartido, golesLocal, golesVisitante);
        return ok ? null : "Error al registrar el resultado. El torneo puede estar Finalizado.";
    }

    // ── Verificar si todos los partidos de grupos tienen resultado
    // Regla 10 ────────────────────────────────────────────────
    public boolean todosLosPartidosTienenResultado(int idTorneo) {
        return partidoRepo.todosConResultado(idTorneo);
    }
 // ── Autoprogramar todos los partidos de un grupo (round-robin) ──
    public String autoprogramarGrupo(int idGrupo, LocalDate fechaInicio, int idTorneo) {
        List<Equipo> equipos = equipoService.listarPorGrupo(idGrupo);
        if (equipos == null || equipos.size() < 2)
            return "El grupo debe tener al menos 2 equipos activos.";

        int creados = 0;
        int existentes = 0;
        LocalDate fecha = fechaInicio;

        for (int i = 0; i < equipos.size(); i++) {
            for (int j = i + 1; j < equipos.size(); j++) {
                int idLocal = equipos.get(i).getId();
                int idVisitante = equipos.get(j).getId();

                // Regla 4 — no duplicar
                if (partidoRepo.existePartido(idLocal, idVisitante, idTorneo, "GRUPOS")) {
                    existentes++;
                    continue;
                }

                Partido p = new Partido();
                p.setIdEquipoLocal    (idLocal);
                p.setIdEquipoVisitante(idVisitante);
                p.setFecha            (fecha);
                p.setFase             ("GRUPOS");
                p.setIdTorneo         (idTorneo);

                if (partidoRepo.insertar(p)) {
                    creados++;
                    fecha = fecha.plusDays(3); // siguiente partido 3 días después
                }
            }
        }

        if (creados == 0 && existentes > 0)
            return "Todos los partidos de este grupo ya estaban programados.";
        return "Autoprogramación completada: " + creados + " partidos creados."
             + (existentes > 0 ? " (" + existentes + " ya existían)" : "");
    }
    

    public String generarEliminatoria(int idTorneo, String formato, LocalDate fecha) {
    	// Validar que la fecha sea posterior al último partido de grupos
    	LocalDate ultimoGrupo = partidoRepo.fechaUltimoPartidoGrupos(idTorneo);
    	if (ultimoGrupo != null && !fecha.isAfter(ultimoGrupo))
    	    return "La fecha debe ser posterior al último partido de grupos (" 
    	           + ultimoGrupo + ").";
        // 1. Verificar que todos los partidos de grupos tengan resultado
        if (!partidoRepo.todosConResultado(idTorneo))
            return "Aún hay partidos de grupos sin resultado registrado.";

        // 2. Obtener clasificados (los 2 primeros de cada grupo)
        List<TablaPosiciones> clasificados = clasificadoRepo.clasificadosPorTorneo(idTorneo, 2);
        if (clasificados.isEmpty())
            return "No se encontraron clasificados para este torneo.";

        // Separar primeros y segundos
        List<TablaPosiciones> primeros = clasificados.stream()
            .filter(c -> c.getPosicionEnGrupo() == 1)
            .collect(java.util.stream.Collectors.toList());
        List<TablaPosiciones> segundos = clasificados.stream()
            .filter(c -> c.getPosicionEnGrupo() == 2)
            .collect(java.util.stream.Collectors.toList());

        if (primeros.size() != segundos.size())
            return "Error: el número de primeros y segundos no coincide.";

        // 3. Armar cruces según formato
        List<int[]> cruces = new ArrayList<>(); // cada int[] = {idLocal, idVisitante}

        switch (formato) {

            case "DIRECTO":
                // 1°A vs 2°B, 1°B vs 2°A, 1°C vs 2°D, 1°D vs 2°C ...
                for (int i = 0; i < primeros.size(); i++) {
                    int j = (i % 2 == 0) ? i + 1 : i - 1;
                    if (j < segundos.size())
                        cruces.add(new int[]{primeros.get(i).getIdEquipo(),
                                            segundos.get(j).getIdEquipo()});
                }
                break;

            case "ALEATORIO":
                // Mezcla aleatoria de segundos y cruza con primeros en orden
                List<TablaPosiciones> segundosMezclados = new ArrayList<>(segundos);
                java.util.Collections.shuffle(segundosMezclados);
                for (int i = 0; i < primeros.size(); i++)
                    cruces.add(new int[]{primeros.get(i).getIdEquipo(),
                                         segundosMezclados.get(i).getIdEquipo()});
                break;

            case "RANKING":
                // Mejor 1° vs peor 2°, segundo mejor 1° vs segundo peor 2°...
                List<TablaPosiciones> primerosPorPts = new ArrayList<>(primeros);
                List<TablaPosiciones> segundosPorPts = new ArrayList<>(segundos);
                primerosPorPts.sort((a, b) -> b.getPts() != a.getPts()
                    ? b.getPts() - a.getPts() : b.getDg() - a.getDg());
                segundosPorPts.sort((a, b) -> a.getPts() != b.getPts()
                    ? a.getPts() - b.getPts() : a.getDg() - b.getDg());
                for (int i = 0; i < primerosPorPts.size(); i++)
                    cruces.add(new int[]{primerosPorPts.get(i).getIdEquipo(),
                                         segundosPorPts.get(i).getIdEquipo()});
                break;

            case "CLASICO":
            default:
                // 1°A vs 2°B, 1°B vs 2°A cruzado entre grupos pares
                // Con 8 grupos: 1A-2E, 1B-2F, 1C-2G, 1D-2H y viceversa
                int mitad = primeros.size() / 2;
                for (int i = 0; i < mitad; i++) {
                    cruces.add(new int[]{primeros.get(i).getIdEquipo(),
                                         segundos.get(i + mitad).getIdEquipo()});
                    cruces.add(new int[]{primeros.get(i + mitad).getIdEquipo(),
                                         segundos.get(i).getIdEquipo()});
                }
                break;
        }

        // 4. Insertar los cruces como partidos de CUARTOS
        int creados = 0;
        for (int[] cruce : cruces) {
            if (partidoRepo.existePartido(cruce[0], cruce[1], idTorneo, "CUARTOS"))
                continue;
            Partido p = new Partido();
            p.setIdEquipoLocal(cruce[0]);
            p.setIdEquipoVisitante(cruce[1]);
            p.setFecha(fecha);
            p.setFase("CUARTOS");
            p.setIdTorneo(idTorneo);
            if (partidoRepo.insertar(p)) creados++;
        }

        if (creados == 0)
            return "Todos los cruces de cuartos ya estaban generados.";
        return "Eliminatoria generada: " + creados + " partidos creados.";
    }
    
 // PartidoService
    public String actualizarFecha(int idPartido, LocalDate fecha) {
        if (fecha == null) return "La fecha es obligatoria.";
        boolean ok = partidoRepo.actualizarFecha(idPartido, fecha);
        return ok ? null : "Error al actualizar la fecha.";
    }
    
    
    public String generarSemifinal(int idTorneo, LocalDate fecha) {

        // Validar fecha posterior al último partido de cuartos
        LocalDate ultimoCuarto = partidoRepo.fechaUltimoPartidoPorFase(idTorneo, "CUARTOS");
        if (ultimoCuarto != null && !fecha.isAfter(ultimoCuarto))
            return "La fecha debe ser posterior al último partido de cuartos ("
                   + ultimoCuarto + ").";

        // Verificar que todos los cuartos tienen resultado
        List<Partido> cuartosConResultado = partidoRepo
            .listarConResultadoPorFase(idTorneo, "CUARTOS");
        int totalCuartos = partidoRepo.contarPartidosPorFase(idTorneo, "CUARTOS");

        if (totalCuartos == 0)
            return "No hay partidos de cuartos registrados.";
        if (cuartosConResultado.size() < totalCuartos)
            return "Aún hay partidos de cuartos sin resultado registrado.";

        // Obtener ganadores en orden
        List<Integer> ganadores = cuartosConResultado.stream()
            .map(p -> p.getGolesLocal() >= p.getGolesVisitante()
                ? p.getIdEquipoLocal() : p.getIdEquipoVisitante())
            .collect(java.util.stream.Collectors.toList());

        if (ganadores.size() < 4)
            return "Se necesitan al menos 4 ganadores de cuartos para generar semifinales.";

        // Armar cruces: ganador1 vs ganador2, ganador3 vs ganador4
        int creados = 0;
        for (int i = 0; i < ganadores.size() - 1; i += 2) {
            int idLocal = ganadores.get(i);
            int idVisitante = ganadores.get(i + 1);
            if (partidoRepo.existePartido(idLocal, idVisitante, idTorneo, "SEMIFINAL"))
                continue;
            Partido p = new Partido();
            p.setIdEquipoLocal(idLocal);
            p.setIdEquipoVisitante(idVisitante);
            p.setFecha(fecha);
            p.setFase("SEMIFINAL");
            p.setIdTorneo(idTorneo);
            if (partidoRepo.insertar(p)) creados++;
        }

        if (creados == 0) return "Las semifinales ya estaban generadas.";
        return "Semifinales generadas: " + creados + " partidos creados.";
    }

    public String generarFinal(int idTorneo, LocalDate fecha) {

        // Validar fecha posterior al último partido de semifinal
        LocalDate ultimoSemi = partidoRepo.fechaUltimoPartidoPorFase(idTorneo, "SEMIFINAL");
        if (ultimoSemi != null && !fecha.isAfter(ultimoSemi))
            return "La fecha debe ser posterior al último partido de semifinal ("
                   + ultimoSemi + ").";

        // Verificar que todas las semifinales tienen resultado
        List<Partido> semisConResultado = partidoRepo
            .listarConResultadoPorFase(idTorneo, "SEMIFINAL");
        int totalSemis = partidoRepo.contarPartidosPorFase(idTorneo, "SEMIFINAL");

        if (totalSemis == 0)
            return "No hay partidos de semifinal registrados.";
        if (semisConResultado.size() < totalSemis)
            return "Aún hay partidos de semifinal sin resultado registrado.";

        // Obtener los 2 ganadores
        List<Integer> ganadores = semisConResultado.stream()
            .map(p -> p.getGolesLocal() >= p.getGolesVisitante()
                ? p.getIdEquipoLocal() : p.getIdEquipoVisitante())
            .collect(java.util.stream.Collectors.toList());

        if (ganadores.size() < 2)
            return "Se necesitan 2 ganadores de semifinal para generar la final.";

        if (partidoRepo.existePartido(ganadores.get(0), ganadores.get(1), idTorneo, "FINAL"))
            return "La final ya está generada.";

        Partido p = new Partido();
        p.setIdEquipoLocal(ganadores.get(0));
        p.setIdEquipoVisitante(ganadores.get(1));
        p.setFecha(fecha);
        p.setFase("FINAL");
        p.setIdTorneo(idTorneo);

        boolean ok = partidoRepo.insertar(p);
        return ok ? "¡Final generada exitosamente!" : "Error al generar la final.";
    }
    
    private final JugadorRepository jugadorRepo = new JugadorRepository();
    private final GolRepository golRepo = new GolRepository();
    private final TarjetaRepository tarjetaRepo = new TarjetaRepository();
    
    public String simularGrupo(int idGrupo, int idTorneo) {
        // Obtener partidos sin resultado del grupo
        List<Partido> partidos = partidoRepo.listarPorTorneoYFase(idTorneo, "GRUPOS")
            .stream()
            .filter(p -> !p.tieneResultado())
            .filter(p -> {
                // Solo partidos del grupo seleccionado
                Equipo local = equipoService.buscarPorId(p.getIdEquipoLocal());
                return local != null && local.getIdGrupo() == idGrupo;
            })
            .collect(java.util.stream.Collectors.toList());

        if (partidos.isEmpty())
            return "No hay partidos pendientes en este grupo.";

        java.util.Random rnd = new java.util.Random();
        int simulados = 0;

        for (Partido partido : partidos) {
            // 1. Generar marcador aleatorio
            int gl = rnd.nextInt(5); // 0-4
            int gv = rnd.nextInt(5);
            partidoRepo.registrarResultado(partido.getId(), gl, gv);

            // 2. Obtener jugadores de cada equipo
            List<model.Jugador> jugadoresLocal = jugadorRepo
                .listarPorEquipo(partido.getIdEquipoLocal())
                .stream().filter(model.Jugador::isActivo)
                .collect(java.util.stream.Collectors.toList());
            List<model.Jugador> jugadoresVisitante = jugadorRepo
                .listarPorEquipo(partido.getIdEquipoVisitante())
                .stream().filter(model.Jugador::isActivo)
                .collect(java.util.stream.Collectors.toList());

            if (jugadoresLocal.isEmpty() || jugadoresVisitante.isEmpty())
                continue;

            // 3. Generar minutos usados para evitar repeticiones
            java.util.Set<Integer> minutosUsados = new java.util.HashSet<>();

            // 4. Registrar goles locales
            for (int i = 0; i < gl; i++) {
                model.Jugador anotador = jugadoresLocal
                    .get(rnd.nextInt(jugadoresLocal.size()));
                int minuto = generarMinutoUnico(rnd, minutosUsados);
                model.Gol g = new model.Gol();
                g.setIdPartido(partido.getId());
                g.setIdJugador(anotador.getId());
                g.setMinuto(minuto);
                golRepo.insertar(g);
            }

            // 5. Registrar goles visitantes
            for (int i = 0; i < gv; i++) {
                model.Jugador anotador = jugadoresVisitante
                    .get(rnd.nextInt(jugadoresVisitante.size()));
                int minuto = generarMinutoUnico(rnd, minutosUsados);
                model.Gol g = new model.Gol();
                g.setIdPartido(partido.getId());
                g.setIdJugador(anotador.getId());
                g.setMinuto(minuto);
                golRepo.insertar(g);
            }

            // 6. Generar tarjetas (0-3 por partido)
            int numTarjetas = rnd.nextInt(4);
            for (int i = 0; i < numTarjetas; i++) {
                // Elegir equipo y jugador aleatorio
                List<model.Jugador> equipo = rnd.nextBoolean()
                    ? jugadoresLocal : jugadoresVisitante;
                model.Jugador amonestado = equipo.get(rnd.nextInt(equipo.size()));
                String tipo = rnd.nextInt(5) == 0 ? "Roja" : "Amarilla"; // 20% roja
                int minuto = generarMinutoUnico(rnd, minutosUsados);
                model.Tarjeta t = new model.Tarjeta();
                t.setIdPartido(partido.getId());
                t.setIdJugador(amonestado.getId());
                t.setTipo(tipo);
                t.setMinuto(minuto);
                tarjetaRepo.insertar(t);
            }

            simulados++;
        }

        return "Simulación completada: " + simulados + " partidos simulados.";
    }

    private int generarMinutoUnico(java.util.Random rnd,
                                    java.util.Set<Integer> usados) {
        int minuto;
        do {
            minuto = 1 + rnd.nextInt(90);
        } while (usados.contains(minuto));
        usados.add(minuto);
        return minuto;
    }
    
    public List<Object[]> partidosConMasGoles(int idTorneo) {
        return partidoRepo.partidosConMasGoles(idTorneo);
    }
    
}