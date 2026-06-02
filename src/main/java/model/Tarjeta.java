package model;

public class Tarjeta {
	private int id;
	private int idPartido;
	private int idJugador;
	private int idTipo;           // ← MIGRADO: antes era String tipo
	private String tipoTarjeta;   // ← se mantiene para mostrar en vistas
	private int minuto;
	private String nombreJugador; // auxiliar
	private String nombreEquipo;  // ← NUEVO: para mostrar el equipo del sancionado
	private String nombreEquipoLocal;
	private String nombreEquipoVisitante;
	private String fechaPartido;

	public Tarjeta() {
	}

	public int getId() {
		return id;
	}

	public int getIdPartido() {
		return idPartido;
	}

	public int getIdJugador() {
		return idJugador;
	}

	public int getIdTipo() {
		return idTipo;
	}

	// getTipo() se mantiene para no romper XHTML que ya usen #{tarjeta.tipo}
	public String getTipo() {
		return tipoTarjeta;
	}

	public String getTipoTarjeta() {
		return tipoTarjeta;
	}

	public int getMinuto() {
		return minuto;
	}

	public String getNombreJugador() {
		return nombreJugador;
	}

	public void setId(int id) {
		this.id = id;
	}

	public void setIdPartido(int p) {
		this.idPartido = p;
	}

	public void setIdJugador(int j) {
		this.idJugador = j;
	}

	public void setIdTipo(int idTipo) {
		this.idTipo = idTipo;
	}

	public void setTipo(String t) {
		this.tipoTarjeta = t;
	}

	public void setTipoTarjeta(String t) {
		this.tipoTarjeta = t;
	}

	public void setMinuto(int m) {
		this.minuto = m;
	}

	public void setNombreJugador(String n) {
		this.nombreJugador = n;
	}

	public String getNombreEquipo() {
		return nombreEquipo;
	} // ← NUEVO

	public void setNombreEquipo(String n) {
		this.nombreEquipo = n;
	} // ← NUEVO
	
	public String getNombreEquipoLocal() { return nombreEquipoLocal; }
	public String getNombreEquipoVisitante() { return nombreEquipoVisitante; }
	public String getFechaPartido() { return fechaPartido; }
	public void setNombreEquipoLocal(String n) { this.nombreEquipoLocal = n; }
	public void setNombreEquipoVisitante(String n) { this.nombreEquipoVisitante = n; }
	public void setFechaPartido(String f) { this.fechaPartido = f; }
}