package bean;

//Por esto:
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.event.AjaxBehaviorEvent;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import model.Gol;
import model.Tarjeta;
import repository.GolRepository;
import repository.PartidoRepository;
import service.GolService;
import service.PartidoService;
import service.TarjetaService;
import model.Jugador;
import model.Partido;
import service.JugadorService;
import java.io.Serializable;
import java.util.List;

@Named
@SessionScoped
public class EstadisticaBean implements Serializable {

	private final GolService golService = new GolService();
	private final TarjetaService tarjetaService = new TarjetaService();
	private final PartidoService partidoService = new PartidoService();
	private final JugadorService jugadorService = new JugadorService();
	private List<Gol> golesDelPartido = List.of();
	private List<Tarjeta> tarjetasDelPartido = List.of();
	private Partido partidoActual;

	@Inject
	private TorneoBean torneoBean;

	// Partido seleccionado para registrar goles/tarjetas
	private int idPartido;
	private int idJugador;
	private int minuto;
	private String tipoTarjeta;
	private String mensaje;

	// ── Tabla de posiciones habilitada solo si todos tienen resultado
	// Regla 10 ────────────────────────────────────────────────
	public boolean isPosicionesDisponibles() {
		if (torneoBean.getTorneoActivo() == null)
			return false;
		return partidoService.todosLosPartidosTienenResultado(torneoBean.getTorneoActivo().getId());
	}

	// ── Registrar gol (Reglas 5, 15) ──────────────────────────
	public void registrarGol() {
		mensaje = golService.registrar(idPartido, idJugador, minuto);
		if (mensaje == null) {
			mensaje = "Gol registrado exitosamente.";
			idJugador = 0;
			minuto = 0;
		}
	}

	// ── Registrar tarjeta (Reglas 5, 15) ──────────────────────
	public void registrarTarjeta() {
		mensaje = tarjetaService.registrar(idPartido, idJugador, tipoTarjeta, minuto);
		if (mensaje == null) {
			mensaje = "Tarjeta registrada exitosamente.";
			idJugador = 0;
			minuto = 0;
			tipoTarjeta = null;
		}
	}

	// ── Disciplina por torneo ─────────────────────────────────
	public List<Tarjeta> getDisciplina() {
		if (torneoBean.getTorneoActivo() == null)
			return List.of();
		return tarjetaService.disciplinaPorTorneo(torneoBean.getTorneoActivo().getId());
	}
	
	// Agrega estos métodos:
	public List<Jugador> getJugadoresDelPartido() {
	    if (idPartido <= 0) return List.of();
	    var partido = partidoService.buscarPorId(idPartido);
	    if (partido == null) return List.of();
	    return jugadorService.listarPorPartido(
	        partido.getIdEquipoLocal(),
	        partido.getIdEquipoVisitante()
	    );
	}
	
	public List<model.Goleador> getGoleadores() {
	    if (torneoBean.getTorneoActivo() == null) return List.of();
	    return golService.rankingGoleadoresPorTorneo(
	        torneoBean.getTorneoActivo().getId());
	}

	public List<Tarjeta> getDisciplinaFiltrada() {
	    if (torneoBean.getTorneoActivo() == null) return List.of();
	    return tarjetaService.disciplinaPorTorneoFiltrada(
	        torneoBean.getTorneoActivo().getId());
	}
	
	public List<Gol> getGolesDelPartido() {
	    if (idPartido <= 0) return List.of();
	    return golService.listarPorPartido(idPartido);
	}
	
	public List<Tarjeta> getTarjetasDelPartido() {
	    if (idPartido <= 0) return List.of();
	    return tarjetaService.listarPorPartido(idPartido);
	}
	
	public List<Object[]> getEquiposMasGoleadores() {
	    if (torneoBean.getTorneoActivo() == null) return List.of();
	    return golService.equiposMasGoleadores(torneoBean.getTorneoActivo().getId());
	}
	
	public List<Object[]> getEquiposMenosGoleados() {
	    if (torneoBean.getTorneoActivo() == null) return List.of();
	    return golService.equiposMenosGoleados(torneoBean.getTorneoActivo().getId());
	}
	
	public List<Object[]> getPartidosConMasGoles() {
	    if (torneoBean.getTorneoActivo() == null) return List.of();
	    return partidoService.partidosConMasGoles(torneoBean.getTorneoActivo().getId());
	}
	
	public List<Object[]> getMasAmarillas() {
	    if (torneoBean.getTorneoActivo() == null) return List.of();
	    return tarjetaService.masAmarillas(torneoBean.getTorneoActivo().getId());
	}
	
	public List<Object[]> getMasRojas() {
	    if (torneoBean.getTorneoActivo() == null) return List.of();
	    return tarjetaService.masRojas(torneoBean.getTorneoActivo().getId());
	}
	
	public void cargarPartido(AjaxBehaviorEvent event) {
	    this.golesDelPartido = golService.listarPorPartido(idPartido);
	    this.tarjetasDelPartido = tarjetaService.listarPorPartido(idPartido);
	    this.partidoActual = partidoService.buscarPorId(idPartido);
	}

	public void seleccionarPartidoViewer(int id) {
	    this.idPartido = id;
	    this.golesDelPartido = golService.listarPorPartido(id);
	    this.tarjetasDelPartido = tarjetaService.listarPorPartido(id);
	    this.partidoActual = partidoService.buscarPorId(id);
	}
	
	private final GolRepository golRepo = new GolRepository();
	private final PartidoRepository partidoRepo = new PartidoRepository();

	public int getTotalGoles() {
	    if (torneoBean.getTorneoActivo() == null) return 0;
	    return golRepo.contarPorTorneo(torneoBean.getTorneoActivo().getId());
	}

	public int getTotalPartidosJugados() {
	    if (torneoBean.getTorneoActivo() == null) return 0;
	    return partidoRepo.contarJugados(torneoBean.getTorneoActivo().getId());
	}

	public int getTotalPartidos() {
	    if (torneoBean.getTorneoActivo() == null) return 0;
	    return partidoRepo.contarTotalPorTorneo(torneoBean.getTorneoActivo().getId());
	}
	

	// ── Getters y Setters ─────────────────────────────────────
	public int getIdPartido() {
		return idPartido;
	}

	public int getIdJugador() {
		return idJugador;
	}

	public int getMinuto() {
		return minuto;
	}

	public String getTipoTarjeta() {
		return tipoTarjeta;
	}

	public String getMensaje() {
		return mensaje;
	}

	public void setIdPartido(int p) {
		this.idPartido = p;
	}

	public void setIdJugador(int j) {
		this.idJugador = j;
	}

	public void setMinuto(int m) {
		this.minuto = m;
	}

	public void setTipoTarjeta(String t) {
		this.tipoTarjeta = t;
	}
	
	public Partido getPartidoActual() { return partidoActual; }
}