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
import java.util.Map;

public class PartidoService {

	private final PartidoRepository      partidoRepo    = new PartidoRepository();
	private final EquipoService          equipoService  = new EquipoService();
	private final ClasificadoRepository  clasificadoRepo = new ClasificadoRepository();
	private final JugadorRepository      jugadorRepo    = new JugadorRepository();
	private final GolRepository          golRepo        = new GolRepository();
	private final TarjetaRepository      tarjetaRepo    = new TarjetaRepository();

	// Mapa fase String → id en tabla FasePartido
	// MIGRADO: la BD v2 tiene tabla FasePartido con ids fijos
	private static final Map<String, Integer> FASES = Map.of(
		"GRUPOS",    1,
		"OCTAVOS",   2,
		"CUARTOS",   3,
		"SEMIFINAL", 4,
		"FINAL",     5
	);

	// ── Listar por torneo y fase ──────────────────────────────
	public List<Partido> listarPorTorneoYFase(int idTorneo, String fase) {
		return partidoRepo.listarPorTorneoYFase(idTorneo, fase);
	}

	// ── Buscar por ID ─────────────────────────────────────────
	public Partido buscarPorId(int id) {
		return partidoRepo.buscarPorId(id);
	}

	// ── Programar partido de grupos (Reglas 3, 4, 15) ─────────
	public String programarGrupos(int idEquipoLocal, int idEquipoVisitante, LocalDate fecha, int idTorneo) {

		// Regla 15 — campos obligatorios
		if (idEquipoLocal <= 0 || idEquipoVisitante <= 0)
			return "Debe seleccionar ambos equipos.";
		if (idEquipoLocal == idEquipoVisitante)
			return "Un equipo no puede jugar contra sí mismo.";
		if (fecha == null)
			return "La fecha es obligatoria.";
		// ← AGREGAR ESTO:
		if (fecha.isBefore(LocalDate.now()))
		    return "La fecha no puede ser anterior a hoy.";
		// Regla 3 — ambos equipos deben ser del mismo grupo
		if (!equipoService.sonDelMismoGrupo(idEquipoLocal, idEquipoVisitante))
			return "Los equipos deben pertenecer al mismo grupo.";

		// Regla 4 — no puede existir ya ese partido
		if (partidoRepo.existePartido(idEquipoLocal, idEquipoVisitante, idTorneo, "GRUPOS"))
			return "Ya existe un partido entre estos dos equipos en este torneo.";

		// MIGRADO: setFase → setIdFase usando mapa
		Partido p = new Partido();
		p.setIdEquipoLocal(idEquipoLocal);
		p.setIdEquipoVisitante(idEquipoVisitante);
		p.setFecha(fecha);
		p.setIdFase(FASES.get("GRUPOS"));
		p.setFase("GRUPOS");
		p.setIdTorneo(idTorneo);

		boolean ok = partidoRepo.insertar(p);
		return ok ? null : "Error al programar el partido. Verifique que el torneo esté Activo.";
	}

	// ── Programar partido eliminatorio (Regla 14) ─────────────
	public String programarEliminatoria(int idEquipoLocal, int idEquipoVisitante, LocalDate fecha, String fase,
			int idTorneo) {

		if (idEquipoLocal <= 0 || idEquipoVisitante <= 0)
			return "Debe seleccionar ambos equipos.";
		if (idEquipoLocal == idEquipoVisitante)
			return "Un equipo no puede jugar contra sí mismo.";
		if (fecha == null)
			return "La fecha es obligatoria.";
		if (fase == null || fase.trim().isEmpty())
			return "La fase es obligatoria.";
		// ← AGREGAR ESTO:
		if (fecha.isBefore(LocalDate.now()))
		    return "La fecha no puede ser anterior a hoy.";
		if (fase.equals("GRUPOS"))
			return "Use la opción de fase de grupos para ese tipo de partido.";
		if (!FASES.containsKey(fase))
			return "Fase no válida.";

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

		// MIGRADO: setFase → setIdFase usando mapa
		Partido p = new Partido();
		p.setIdEquipoLocal(idEquipoLocal);
		p.setIdEquipoVisitante(idEquipoVisitante);
		p.setFecha(fecha);
		p.setIdFase(FASES.get(fase));
		p.setFase(fase);
		p.setIdTorneo(idTorneo);

		boolean ok = partidoRepo.insertar(p);
		return ok ? null : "Error al programar el partido eliminatorio.";
	}

	// ── Registrar resultado (Regla 7) ─────────────────────────
	// MIGRADO: ya no hace UPDATE en Partido; el marcador viene de tabla Gol.
	// Este método ahora solo valida que los goles registrados coincidan
	// con el marcador que el usuario indica, y que no haya empate en eliminatoria.
	public String registrarResultado(int idPartido, int golesLocal, int golesVisitante) {

		// Paso 3 — límite máximo 8 goles por equipo
		if (golesLocal < 0 || golesVisitante < 0)
			return "Los goles no pueden ser negativos.";
		if (golesLocal > 8 || golesVisitante > 8)
			return "El marcador máximo permitido es 8 goles por equipo.";

		// Paso 4 — validar que los goles registrados coincidan con el marcador
		Partido p = partidoRepo.buscarPorId(idPartido);
		if (p == null)
			return "Partido no encontrado.";

		int golesLocalRegistrados     = golRepo.contarPorEquipoYPartido(idPartido, p.getIdEquipoLocal());
		int golesVisitanteRegistrados = golRepo.contarPorEquipoYPartido(idPartido, p.getIdEquipoVisitante());

		if (golesLocalRegistrados != golesLocal) {
			return "El marcador local (" + golesLocal + ") no coincide "
				 + "con los goles registrados del equipo local ("
				 + golesLocalRegistrados + "). "
				 + "Registre los goles primero.";
		}
		if (golesVisitanteRegistrados != golesVisitante) {
			return "El marcador visitante (" + golesVisitante + ") no coincide "
				 + "con los goles registrados del equipo visitante ("
				 + golesVisitanteRegistrados + "). "
				 + "Registre los goles primero.";
		}

		// Validar empate en fases eliminatorias
		if (golesLocal == golesVisitante && !p.getFase().equals("GRUPOS"))
			return "No se permiten empates en fase eliminatoria ("
				   + p.getFase() + "). Debe haber un ganador.";

		// MIGRADO: ya no se llama partidoRepo.registrarResultado()
		// El marcador queda calculado automáticamente desde Gol
		return null;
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

		int creados    = 0;
		int existentes = 0;
		LocalDate fecha = fechaInicio;
		if (fechaInicio.isBefore(LocalDate.now()))
		    return "La fecha de inicio no puede ser anterior a hoy.";

		for (int i = 0; i < equipos.size(); i++) {
			for (int j = i + 1; j < equipos.size(); j++) {
				int idLocal     = equipos.get(i).getId();
				int idVisitante = equipos.get(j).getId();

				// Regla 4 — no duplicar
				if (partidoRepo.existePartido(idLocal, idVisitante, idTorneo, "GRUPOS")) {
					existentes++;
					continue;
				}

				// MIGRADO: setIdFase usando mapa
				Partido p = new Partido();
				p.setIdEquipoLocal(idLocal);
				p.setIdEquipoVisitante(idVisitante);
				p.setFecha(fecha);
				p.setIdFase(FASES.get("GRUPOS"));
				p.setFase("GRUPOS");
				p.setIdTorneo(idTorneo);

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

	public String generarEliminatoria(int idTorneo, LocalDate fecha) {
		if (fecha.isBefore(LocalDate.now()))
		    return "La fecha no puede ser anterior a hoy.";

		// 1. Verificar que todos los partidos de grupos tengan resultado
		if (!partidoRepo.todosConResultado(idTorneo))
			return "Aún hay partidos de grupos sin resultado registrado.";

		// 2. Obtener el torneo para saber cuántos grupos tiene
		ClasificadoService clasificadoService = new ClasificadoService();
		repository.TorneoRepository torneoRepo = new repository.TorneoRepository();
		model.Torneo torneo = torneoRepo.buscarPorId(idTorneo);
		if (torneo == null)
			return "Torneo no encontrado.";

		int numeroGrupos = torneo.getNumeroGrupos() != null ? torneo.getNumeroGrupos() : 4;

		// 3. Determinar fase destino según número de grupos
		// 2 grupos → 4 clasificados → SEMIFINAL
		// 4 grupos → 8 clasificados → CUARTOS
		// 8 grupos → 16 clasificados → OCTAVOS
		String faseDestino;
		if (numeroGrupos == 2)
			faseDestino = "SEMIFINAL";
		else if (numeroGrupos == 4)
			faseDestino = "CUARTOS";
		else
			faseDestino = "OCTAVOS";

		// 4. Validar fecha posterior al último partido de grupos
		LocalDate ultimoGrupo = partidoRepo.fechaUltimoPartidoGrupos(idTorneo);
		if (ultimoGrupo != null && !fecha.isAfter(ultimoGrupo))
			return "La fecha debe ser posterior al último partido de grupos (" + ultimoGrupo + ").";

		// 5. Obtener clasificados (los 2 primeros de cada grupo)
		List<TablaPosiciones> clasificados = clasificadoRepo.clasificadosPorTorneo(idTorneo, 2);
		if (clasificados.isEmpty())
			return "No se encontraron clasificados para este torneo.";

		List<TablaPosiciones> primeros = clasificados.stream().filter(c -> c.getPosicionEnGrupo() == 1)
				.collect(java.util.stream.Collectors.toList());
		List<TablaPosiciones> segundos = clasificados.stream().filter(c -> c.getPosicionEnGrupo() == 2)
				.collect(java.util.stream.Collectors.toList());

		if (primeros.size() != segundos.size())
			return "Error: el número de primeros y segundos no coincide.";
		if (primeros.size() != numeroGrupos)
			return "Error: se esperaban " + numeroGrupos + " grupos clasificados, "
					+ "se encontraron " + primeros.size() + ".";

		// 6. Armar cruces clásico: mitad superior vs mitad inferior cruzada
		List<int[]> cruces = new ArrayList<>();
		int mitad = primeros.size() / 2;
		for (int i = 0; i < mitad; i++) {
			cruces.add(new int[]{ primeros.get(i).getIdEquipo(),        segundos.get(i + mitad).getIdEquipo() });
			cruces.add(new int[]{ primeros.get(i + mitad).getIdEquipo(), segundos.get(i).getIdEquipo() });
		}

		// 7. Insertar cruces con la fase correcta
		// MIGRADO: setIdFase usando mapa
		int creados = 0;
		for (int[] cruce : cruces) {
			if (partidoRepo.existePartido(cruce[0], cruce[1], idTorneo, faseDestino))
				continue;
			Partido p = new Partido();
			p.setIdEquipoLocal(cruce[0]);
			p.setIdEquipoVisitante(cruce[1]);
			p.setFecha(fecha);
			p.setIdFase(FASES.get(faseDestino));
			p.setFase(faseDestino);
			p.setIdTorneo(idTorneo);
			if (partidoRepo.insertar(p)) creados++;
		}

		if (creados == 0)
			return "Todos los cruces de " + faseDestino + " ya estaban generados.";
		return faseDestino + " generada: " + creados + " partidos creados.";
	}

	// PartidoService
	public String actualizarFecha(int idPartido, LocalDate fecha) {
		if (fecha == null)
			return "La fecha es obligatoria.";
		boolean ok = partidoRepo.actualizarFecha(idPartido, fecha);
		return ok ? null : "Error al actualizar la fecha.";
	}

	public String generarSemifinal(int idTorneo, LocalDate fecha) {
		if (fecha.isBefore(LocalDate.now()))
		    return "La fecha no puede ser anterior a hoy.";
		// Validar fecha posterior al último partido de cuartos
		LocalDate ultimoCuarto = partidoRepo.fechaUltimoPartidoPorFase(idTorneo, "CUARTOS");
		if (ultimoCuarto != null && !fecha.isAfter(ultimoCuarto))
			return "La fecha debe ser posterior al último partido de cuartos (" + ultimoCuarto + ").";

		// Verificar que todos los cuartos tienen resultado
		List<Partido> cuartosConResultado = partidoRepo.listarConResultadoPorFase(idTorneo, "CUARTOS");
		int totalCuartos = partidoRepo.contarPartidosPorFase(idTorneo, "CUARTOS");

		if (totalCuartos == 0)
			return "No hay partidos de cuartos registrados.";
		if (cuartosConResultado.size() < totalCuartos)
			return "Aún hay partidos de cuartos sin resultado registrado.";

		// Obtener ganadores en orden
		List<Integer> ganadores = cuartosConResultado.stream()
				.map(p -> p.getGolesLocal() >= p.getGolesVisitante() ? p.getIdEquipoLocal() : p.getIdEquipoVisitante())
				.collect(java.util.stream.Collectors.toList());

		if (ganadores.size() < 4)
			return "Se necesitan al menos 4 ganadores de cuartos para generar semifinales.";

		// Armar cruces: ganador1 vs ganador2, ganador3 vs ganador4
		// MIGRADO: setIdFase usando mapa
		int creados = 0;
		for (int i = 0; i < ganadores.size() - 1; i += 2) {
			int idLocal     = ganadores.get(i);
			int idVisitante = ganadores.get(i + 1);
			if (partidoRepo.existePartido(idLocal, idVisitante, idTorneo, "SEMIFINAL"))
				continue;
			Partido p = new Partido();
			p.setIdEquipoLocal(idLocal);
			p.setIdEquipoVisitante(idVisitante);
			p.setFecha(fecha);
			p.setIdFase(FASES.get("SEMIFINAL"));
			p.setFase("SEMIFINAL");
			p.setIdTorneo(idTorneo);
			if (partidoRepo.insertar(p)) creados++;
		}

		if (creados == 0)
			return "Las semifinales ya estaban generadas.";
		return "Semifinales generadas: " + creados + " partidos creados.";
	}

	public String generarFinal(int idTorneo, LocalDate fecha) {
		if (fecha.isBefore(LocalDate.now()))
		    return "La fecha no puede ser anterior a hoy.";
		// Validar fecha posterior al último partido de semifinal
		LocalDate ultimoSemi = partidoRepo.fechaUltimoPartidoPorFase(idTorneo, "SEMIFINAL");
		if (ultimoSemi != null && !fecha.isAfter(ultimoSemi))
			return "La fecha debe ser posterior al último partido de semifinal (" + ultimoSemi + ").";

		// Verificar que todas las semifinales tienen resultado
		List<Partido> semisConResultado = partidoRepo.listarConResultadoPorFase(idTorneo, "SEMIFINAL");
		int totalSemis = partidoRepo.contarPartidosPorFase(idTorneo, "SEMIFINAL");

		if (totalSemis == 0)
			return "No hay partidos de semifinal registrados.";
		if (semisConResultado.size() < totalSemis)
			return "Aún hay partidos de semifinal sin resultado registrado.";

		// Obtener los 2 ganadores
		List<Integer> ganadores = semisConResultado.stream()
				.map(p -> p.getGolesLocal() >= p.getGolesVisitante() ? p.getIdEquipoLocal() : p.getIdEquipoVisitante())
				.collect(java.util.stream.Collectors.toList());

		if (ganadores.size() < 2)
			return "Se necesitan 2 ganadores de semifinal para generar la final.";

		if (partidoRepo.existePartido(ganadores.get(0), ganadores.get(1), idTorneo, "FINAL"))
			return "La final ya está generada.";

		// MIGRADO: setIdFase usando mapa
		Partido p = new Partido();
		p.setIdEquipoLocal(ganadores.get(0));
		p.setIdEquipoVisitante(ganadores.get(1));
		p.setFecha(fecha);
		p.setIdFase(FASES.get("FINAL"));
		p.setFase("FINAL");
		p.setIdTorneo(idTorneo);

		boolean ok = partidoRepo.insertar(p);
		return ok ? "¡Final generada exitosamente!" : "Error al generar la final.";
	}

	public String simularGrupo(int idGrupo, int idTorneo) {
	    List<Partido> partidos = partidoRepo.listarPorTorneoYFase(idTorneo, "GRUPOS").stream()
	            .filter(p -> !p.tieneResultado()).filter(p -> {
	                Equipo local = equipoService.buscarPorId(p.getIdEquipoLocal());
	                return local != null && local.getIdGrupo() == idGrupo;
	            }).collect(java.util.stream.Collectors.toList());

	    if (partidos.isEmpty())
	        return "No hay partidos pendientes en este grupo.";

	    java.util.Random rnd = new java.util.Random();
	    int simulados = 0;

	    for (Partido partido : partidos) {
	        // 1. Generar marcador aleatorio
	        int gl = rnd.nextInt(5); // 0-4
	        int gv = rnd.nextInt(5);

	        // 2. Obtener jugadores de cada equipo
	        List<model.Jugador> jugadoresLocal = jugadorRepo.listarPorEquipo(partido.getIdEquipoLocal()).stream()
	                .filter(model.Jugador::isActivo).collect(java.util.stream.Collectors.toList());
	        List<model.Jugador> jugadoresVisitante = jugadorRepo.listarPorEquipo(partido.getIdEquipoVisitante())
	                .stream().filter(model.Jugador::isActivo).collect(java.util.stream.Collectors.toList());

	        if (jugadoresLocal.isEmpty() || jugadoresVisitante.isEmpty())
	            continue;

	        // 3. Generar minutos usados para evitar repeticiones
	        java.util.Set<Integer> minutosUsados = new java.util.HashSet<>();

	        // 4. Registrar goles locales — con peso por posición
	        for (int i = 0; i < gl; i++) {
	            model.Jugador anotador = elegirGoleador(jugadoresLocal, rnd); // ← CAMBIO
	            int minuto = generarMinutoUnico(rnd, minutosUsados);
	            model.Gol g = new model.Gol();
	            g.setIdPartido(partido.getId());
	            g.setIdJugador(anotador.getId());
	            g.setMinuto(minuto);
	            golRepo.insertar(g);
	        }

	        // 5. Registrar goles visitantes — con peso por posición
	        for (int i = 0; i < gv; i++) {
	            model.Jugador anotador = elegirGoleador(jugadoresVisitante, rnd); // ← CAMBIO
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
	            List<model.Jugador> equipo = rnd.nextBoolean() ? jugadoresLocal : jugadoresVisitante;
	            model.Jugador amonestado = equipo.get(rnd.nextInt(equipo.size()));
	            String tipo = rnd.nextInt(5) == 0 ? "Roja" : "Amarilla";
	            int idTipo = tipo.equals("Roja") ? 2 : 1;
	            int minuto = generarMinutoUnico(rnd, minutosUsados);
	            model.Tarjeta t = new model.Tarjeta();
	            t.setIdPartido(partido.getId());
	            t.setIdJugador(amonestado.getId());
	            t.setIdTipo(idTipo);
	            t.setTipoTarjeta(tipo);
	            t.setMinuto(minuto);
	            tarjetaRepo.insertar(t);
	        }

	        simulados++;
	    }

	    return "Simulación completada: " + simulados + " partidos simulados.";
	}

	// ── Nuevo método — elegir goleador con peso por posición ──
	private model.Jugador elegirGoleador(List<model.Jugador> jugadores, java.util.Random rnd) {
	    List<model.Jugador> pool = new java.util.ArrayList<>();

	    for (model.Jugador j : jugadores) {
	        String pos = j.getPosicion() != null ? j.getPosicion() : "";
	        int peso;
	        switch (pos) {
	            case "Delantero":     peso = 10; break;
	            case "Mediocampista": peso = 4;  break;
	            case "Defensa":       peso = 1;  break;
	            case "Portero":       peso = 0;  break;
	            default:              peso = 2;  break;
	        }
	        for (int i = 0; i < peso; i++) pool.add(j);
	    }

	    if (pool.isEmpty()) return jugadores.get(rnd.nextInt(jugadores.size()));
	    return pool.get(rnd.nextInt(pool.size()));
	}

	private int generarMinutoUnico(java.util.Random rnd, java.util.Set<Integer> usados) {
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

	public String generarOctavos(int idTorneo, LocalDate fecha) {
		if (fecha.isBefore(LocalDate.now()))
		    return "La fecha no puede ser anterior a hoy.";
		// Validar fecha posterior al último partido de grupos
		LocalDate ultimoGrupo = partidoRepo.fechaUltimoPartidoGrupos(idTorneo);
		if (ultimoGrupo != null && !fecha.isAfter(ultimoGrupo))
			return "La fecha debe ser posterior al último partido de grupos ("
				   + ultimoGrupo + ").";

		// Verificar que todos los octavos tienen resultado
		List<Partido> octavosConResultado = partidoRepo.listarConResultadoPorFase(idTorneo, "OCTAVOS");
		int totalOctavos = partidoRepo.contarPartidosPorFase(idTorneo, "OCTAVOS");

		if (totalOctavos == 0)
			return "No hay partidos de octavos registrados.";
		if (octavosConResultado.size() < totalOctavos)
			return "Aún hay partidos de octavos sin resultado registrado.";

		// Obtener ganadores en orden
		List<Integer> ganadores = octavosConResultado.stream()
			.map(p -> p.getGolesLocal() > p.getGolesVisitante()
				? p.getIdEquipoLocal() : p.getIdEquipoVisitante())
			.collect(java.util.stream.Collectors.toList());

		if (ganadores.size() < 8)
			return "Se necesitan 8 ganadores de octavos para generar cuartos.";

		// Armar cruces: ganador1 vs ganador2, ganador3 vs ganador4...
		// MIGRADO: setIdFase usando mapa
		int creados = 0;
		for (int i = 0; i < ganadores.size() - 1; i += 2) {
			int idLocal     = ganadores.get(i);
			int idVisitante = ganadores.get(i + 1);
			if (partidoRepo.existePartido(idLocal, idVisitante, idTorneo, "CUARTOS"))
				continue;
			Partido p = new Partido();
			p.setIdEquipoLocal(idLocal);
			p.setIdEquipoVisitante(idVisitante);
			p.setFecha(fecha);
			p.setIdFase(FASES.get("CUARTOS"));
			p.setFase("CUARTOS");
			p.setIdTorneo(idTorneo);
			if (partidoRepo.insertar(p)) creados++;
		}

		if (creados == 0) return "Los cuartos de final ya estaban generados.";
		return "Cuartos de final generados desde octavos: " + creados + " partidos.";
	}
}