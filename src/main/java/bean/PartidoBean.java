package bean;

import jakarta.enterprise.context.SessionScoped;

import jakarta.inject.Inject;
import jakarta.inject.Named;
import model.Equipo;
import model.Partido;
import service.EquipoService;
import service.PartidoService;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;
import repository.GolRepository;
import repository.PartidoRepository;
import repository.TarjetaRepository;
import service.JugadorService;

@Named
@SessionScoped
public class PartidoBean implements Serializable {

	private final PartidoService partidoService = new PartidoService();
	private final EquipoService equipoService = new EquipoService();
	private final JugadorService jugadorService = new JugadorService();
	private final GolRepository golRepo = new GolRepository();
	private final TarjetaRepository tarjetaRepo = new TarjetaRepository();
	private final PartidoRepository partidoRepo = new PartidoRepository();

	@Inject
	private TorneoBean torneoBean;

	// Campos formulario grupos
	private int idEquipoLocal;
	private int idEquipoVisitante;
	private LocalDate fecha;
	private String fase = "GRUPOS";

	// Campos resultado
	private int idPartido;
	private int golesLocal;
	private int golesVisitante;

	private String mensaje;
	// Campos para autoprogramación
	private LocalDate fechaInicioAutop;
	private int idGrupoAutop;

	// Campos para registro de goles y tarjetas
	private int idJugadorGol;
	private int minutoGol;
	private int idJugadorTarjeta;
	private int minutoTarjeta;
	private String tipoTarjeta;
	private List<model.Gol> golesPartido = new java.util.ArrayList<>();
	private List<model.Tarjeta> tarjetasPartido = new java.util.ArrayList<>();


	// ── Listar partidos de grupos ─────────────────────────────
	public List<Partido> getPartidosGrupos() {
		if (torneoBean.getTorneoActivo() == null)
			return List.of();
		return partidoService.listarPorTorneoYFase(torneoBean.getTorneoActivo().getId(), "GRUPOS");
	}

	// ── Listar partidos eliminatorios ─────────────────────────
	public List<Partido> getPartidosEliminatorios() {
		if (torneoBean.getTorneoActivo() == null)
			return List.of();
		int id = torneoBean.getTorneoActivo().getId();
		List<Partido> lista = new java.util.ArrayList<>();
		lista.addAll(partidoService.listarPorTorneoYFase(id, "OCTAVOS"));
		lista.addAll(partidoService.listarPorTorneoYFase(id, "CUARTOS"));
		lista.addAll(partidoService.listarPorTorneoYFase(id, "SEMIFINAL"));
		lista.addAll(partidoService.listarPorTorneoYFase(id, "FINAL"));
		return lista;
	}

	// ── Equipos disponibles ───────────────────────────────────
	public List<Equipo> getEquipos() {
		if (torneoBean.getTorneoActivo() == null)
			return List.of();
		return equipoService.listarPorTorneo(torneoBean.getTorneoActivo().getId());
	}

	// ── Programar partido de grupos (Reglas 3, 4) ─────────────
	public void programarGrupos() {
		if (torneoBean.getTorneoActivo() == null) {
			mensaje = "Seleccione un torneo primero.";
			return;
		}
		mensaje = partidoService.programarGrupos(idEquipoLocal, idEquipoVisitante, fecha,
				torneoBean.getTorneoActivo().getId());
		if (mensaje == null) {
			mensaje = "Partido programado exitosamente.";
			idEquipoLocal = 0;
			idEquipoVisitante = 0;
			fecha = null;
		}
	}

	// ── Programar partido eliminatorio (Regla 14) ─────────────
	public void programarEliminatoria() {
		if (torneoBean.getTorneoActivo() == null) {
			mensaje = "Seleccione un torneo primero.";
			return;
		}
		mensaje = partidoService.programarEliminatoria(idEquipoLocal, idEquipoVisitante, fecha, fase,
				torneoBean.getTorneoActivo().getId());
		if (mensaje == null) {
			mensaje = "Partido eliminatorio programado.";
			idEquipoLocal = 0;
			idEquipoVisitante = 0;
			fecha = null;
		}
	}

	// ── Registrar resultado (Regla 7) ─────────────────────────
	// MIGRADO: registrarResultado() ya no hace UPDATE en BD,
	// solo valida que los goles registrados coincidan con el marcador.
	public void registrarResultado() {
	    mensaje = null;
	    if (golesLocal < 0 || golesVisitante < 0) {
	        mensaje = "Los goles no pueden ser negativos.";
	        return;
	    }
	    if (golesLocal > 8 || golesVisitante > 8) {
	        mensaje = "El máximo permitido es 8 goles por equipo.";
	        return;
	    }
	    String resultado = partidoService.registrarResultado(idPartido, golesLocal, golesVisitante);
	    mensaje = (resultado == null) ? "Marcador confirmado correctamente." : resultado;
	}

	// ── Autoprogramar partidos de un grupo ───────────────────
	public void autoprogramar() {
		if (torneoBean.getTorneoActivo() == null) {
			mensaje = "Seleccione un torneo primero.";
			return;
		}
		if (fechaInicioAutop == null) {
			mensaje = "La fecha de inicio es obligatoria.";
			return;
		}
		if (idGrupoAutop <= 0) {
			mensaje = "Seleccione un grupo válido.";
			return;
		}
		mensaje = partidoService.autoprogramarGrupo(idGrupoAutop, fechaInicioAutop,
				torneoBean.getTorneoActivo().getId());
		if (mensaje != null && mensaje.startsWith("Autoprogramación completada")) {
			fechaInicioAutop = null;
			idGrupoAutop = 0;
		}
	}

	// ── Cargar datos del partido seleccionado ────────────────
	public void seleccionarPartido(int id) {
	    this.idPartido = id;
	    this.golesPartido = golRepo.listarPorPartido(id);
	    this.tarjetasPartido = tarjetaRepo.listarPorPartido(id);
	    golesLocal = 0;
	    golesVisitante = 0;
	    idJugadorGol = 0;
	    minutoGol = 0;
	    idJugadorTarjeta = 0;
	    minutoTarjeta = 0;
	    tipoTarjeta = null;
	    mensaje = null;
	    sincronizarMarcador();
	}
	// ── Registrar gol ─────────────────────────────────────────
	public void registrarGol() {
	    mensaje = null;  // ← limpiar mensaje anterior
	    if (idJugadorGol <= 0) {
	        mensaje = "Seleccione un jugador.";
	        return;
	    }
		if (minutoGol < 1 || minutoGol > 120) {
			mensaje = "Minuto debe ser entre 1 y 120.";
			return;
		}
		model.Gol g = new model.Gol();
		g.setIdPartido(idPartido);
		g.setIdJugador(idJugadorGol);
		g.setMinuto(minutoGol);
		if (golRepo.insertar(g)) {
		    golesPartido = golRepo.listarPorPartido(idPartido);
		    idJugadorGol = 0;
		    minutoGol = 0;
		    mensaje = null;
		    sincronizarMarcador(); // ← vuelve a agregar esto
		} else {
		    mensaje = "Error al registrar el gol.";
		}
	}

	// ── Registrar tarjeta ───────────────────────────────────
	// ── Registrar tarjeta ───────────────────────────────────
	public void registrarTarjeta() {
	    if (idJugadorTarjeta <= 0) {
	        mensaje = "Seleccione un jugador.";
	        return;
	    }
	    if (minutoTarjeta < 1 || minutoTarjeta > 120) {
	        mensaje = "Minuto debe ser entre 1 y 120.";
	        return;
	    }
	    if (tipoTarjeta == null || tipoTarjeta.isEmpty()) {
	        mensaje = "Seleccione tipo de tarjeta.";
	        return;
	    }
	    // MIGRADO: tipo String → idTipo INT
	    int idTipo = tipoTarjeta.equals("Roja") ? 2 : 1;
	    model.Tarjeta t = new model.Tarjeta();
	    t.setIdPartido  (idPartido);
	    t.setIdJugador  (idJugadorTarjeta);
	    t.setIdTipo     (idTipo);
	    t.setTipoTarjeta(tipoTarjeta);
	    t.setMinuto     (minutoTarjeta);
	    if (tarjetaRepo.insertar(t)) {
	        tarjetasPartido = tarjetaRepo.listarPorPartido(idPartido);
	        idJugadorTarjeta = 0;
	        minutoTarjeta = 0;
	        tipoTarjeta = null;
	        mensaje = null;
	    } else {
	        mensaje = "Error al registrar la tarjeta.";
	    }
	}

	// ── Jugadores del partido activo ─────────────────────────
	public List<model.Jugador> getJugadoresPartidoActivo() {
	    System.out.println("=== getJugadoresPartidoActivo idPartido=" + idPartido);
	    
	    if (idPartido <= 0) {
	        System.out.println("=== idPartido <= 0, retorna vacío");
	        return List.of();
	    }
	    
	    Partido p = partidoRepo.buscarPorId(idPartido);
	    System.out.println("=== partido encontrado: " + (p != null ? p.getId() : "NULL"));
	    
	    if (p == null) return List.of();
	    
	    System.out.println("=== local=" + p.getIdEquipoLocal() + " visitante=" + p.getIdEquipoVisitante());
	    
	    List<model.Jugador> jugadores = jugadorService.listarPorPartido(
	        p.getIdEquipoLocal(),
	        p.getIdEquipoVisitante()
	    );
	    
	    System.out.println("=== jugadores encontrados: " + jugadores.size());
	    return jugadores;
	}
	
	
    // ── Sincronizar marcador automáticamente desde goles ─────
    private void sincronizarMarcador() {
        if (idPartido <= 0) return;
        Partido p = partidoRepo.buscarPorId(idPartido);
        if (p == null) return;
        int gl = golRepo.contarPorEquipoYPartido(idPartido, p.getIdEquipoLocal());
        int gv = golRepo.contarPorEquipoYPartido(idPartido, p.getIdEquipoVisitante());
        this.golesLocal = gl;
        this.golesVisitante = gv;
    }
    
    private LocalDate fechaEliminatoria;

    public void generarEliminatoria() {
        if (torneoBean.getTorneoActivo() == null) {
            mensaje = "Seleccione un torneo primero.";
            return;
        }
        if (fechaEliminatoria == null) {
            mensaje = "La fecha es obligatoria.";
            return;
        }
        mensaje = partidoService.generarEliminatoria(
        	    torneoBean.getTorneoActivo().getId(), fechaEliminatoria);
    }
    
    public void actualizarFechaPartido(int idPartido, LocalDate fecha) {
        if (fecha == null) {
            mensaje = "La fecha es obligatoria.";
            return;
        }
        mensaje = partidoService.actualizarFecha(idPartido, fecha);
        if (mensaje == null) mensaje = "Fecha actualizada.";
    }
    
    private LocalDate fechaSemifinal;
    private LocalDate fechaFinal;

    public void generarSemifinal() {
        if (torneoBean.getTorneoActivo() == null) {
            mensaje = "Seleccione un torneo primero.";
            return;
        }
        if (fechaSemifinal == null) {
            mensaje = "La fecha es obligatoria.";
            return;
        }
        mensaje = partidoService.generarSemifinal(
            torneoBean.getTorneoActivo().getId(), fechaSemifinal);
    }

    public void generarFinal() {
        if (torneoBean.getTorneoActivo() == null) {
            mensaje = "Seleccione un torneo primero.";
            return;
        }
        if (fechaFinal == null) {
            mensaje = "La fecha es obligatoria.";
            return;
        }
        mensaje = partidoService.generarFinal(
            torneoBean.getTorneoActivo().getId(), fechaFinal);
    }
    
    public void eliminarGol(int idGol) {
        if (golRepo.eliminar(idGol)) {
            golesPartido = golRepo.listarPorPartido(idPartido);
            sincronizarMarcador();
            mensaje = null;
        } else {
            mensaje = "Error al eliminar el gol.";
        }
    }
    
    public void simularGrupo() {
        if (torneoBean.getTorneoActivo() == null) {
            mensaje = "Seleccione un torneo primero.";
            return;
        }
        if (idGrupoAutop <= 0) {
            mensaje = "Seleccione un grupo.";
            return;
        }
        mensaje = partidoService.simularGrupo(
            idGrupoAutop, torneoBean.getTorneoActivo().getId());
    }
    
    public void generarOctavos() {
        if (torneoBean.getTorneoActivo() == null) {
            mensaje = "Seleccione un torneo primero.";
            return;
        }
        if (fechaEliminatoria == null) {
            mensaje = "La fecha es obligatoria.";
            return;
        }
        mensaje = partidoService.generarOctavos(
            torneoBean.getTorneoActivo().getId(), fechaEliminatoria);
    }
    
    public boolean isHayEliminatorias() {
        if (torneoBean.getTorneoActivo() == null) return false;
        int id = torneoBean.getTorneoActivo().getId();
        return partidoRepo.contarPartidosPorFase(id, "OCTAVOS") > 0
            || partidoRepo.contarPartidosPorFase(id, "CUARTOS") > 0
            || partidoRepo.contarPartidosPorFase(id, "SEMIFINAL") > 0
            || partidoRepo.contarPartidosPorFase(id, "FINAL") > 0;
    }
    
    

    public LocalDate getFechaSemifinal() { return fechaSemifinal; }
    public void setFechaSemifinal(LocalDate f) { this.fechaSemifinal = f; }
    public LocalDate getFechaFinal() { return fechaFinal; }
    public void setFechaFinal(LocalDate f) { this.fechaFinal = f; }
    

    public LocalDate getFechaEliminatoria() { return fechaEliminatoria; }
    public void setFechaEliminatoria(LocalDate f) { this.fechaEliminatoria = f; }

	// ── Getters y Setters ─────────────────────────────────────
	public int getIdEquipoLocal() {
		return idEquipoLocal;
	}

	public int getIdEquipoVisitante() {
		return idEquipoVisitante;
	}

	public LocalDate getFecha() {
		return fecha;
	}

	public String getFase() {
		return fase;
	}

	public int getIdPartido() {
		return idPartido;
	}

	public int getGolesLocal() {
		return golesLocal;
	}

	public int getGolesVisitante() {
		return golesVisitante;
	}

	public String getMensaje() {
		return mensaje;
	}

	public void setIdEquipoLocal(int v) {
		this.idEquipoLocal = v;
	}

	public void setIdEquipoVisitante(int v) {
		this.idEquipoVisitante = v;
	}

	public void setFecha(LocalDate f) {
		this.fecha = f;
	}

	public void setFase(String f) {
		this.fase = f;
	}

	public void setIdPartido(int p) {
		this.idPartido = p;
	}

	public void setGolesLocal(int g) {
		this.golesLocal = g;
	}

	public void setGolesVisitante(int g) {
		this.golesVisitante = g;
	}

	// Getters y setters nuevos para autoprogramación
	public LocalDate getFechaInicioAutop() {
		return fechaInicioAutop;
	}

	public void setFechaInicioAutop(LocalDate f) {
		this.fechaInicioAutop = f;
	}

	public int getIdGrupoAutop() {
		return idGrupoAutop;
	}

	public void setIdGrupoAutop(int g) {
		this.idGrupoAutop = g;
	}

	// Getters y setters nuevos para goles y tarjetas
	public int getIdJugadorGol() {
		return idJugadorGol;
	}

	public void setIdJugadorGol(int v) {
		this.idJugadorGol = v;
	}

	public int getMinutoGol() {
		return minutoGol;
	}

	public void setMinutoGol(int v) {
		this.minutoGol = v;
	}

	public int getIdJugadorTarjeta() {
		return idJugadorTarjeta;
	}

	public void setIdJugadorTarjeta(int v) {
		this.idJugadorTarjeta = v;
	}

	public int getMinutoTarjeta() {
		return minutoTarjeta;
	}

	public void setMinutoTarjeta(int v) {
		this.minutoTarjeta = v;
	}

	public String getTipoTarjeta() {
		return tipoTarjeta;
	}

	public void setTipoTarjeta(String v) {
		this.tipoTarjeta = v;
	}

	public List<model.Gol> getGolesPartido() {
		return golesPartido;
	}

	public List<model.Tarjeta> getTarjetasPartido() {
		return tarjetasPartido;
	}
}