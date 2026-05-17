package model;

public class Gol {
	private int id;
	private int idPartido;
	private int idJugador;
	private int minuto;
	private String nombreJugador; // auxiliar

	public Gol() {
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

	public void setMinuto(int m) {
		this.minuto = m;
	}

	public void setNombreJugador(String n) {
		this.nombreJugador = n;
	}
}