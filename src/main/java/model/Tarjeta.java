package model;

public class Tarjeta {
	private int id;
	private int idPartido;
	private int idJugador;
	private String tipo;
	private int minuto;
	private String nombreJugador; // auxiliar
	private String nombreEquipo; // ← NUEVO: para mostrar el equipo del sancionado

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

	public String getTipo() {
		return tipo;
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

	public void setTipo(String t) {
		this.tipo = t;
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
}
