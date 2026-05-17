package model;

public class Grupo {
	private int id;
	private String nombre;
	private int idTorneo;

	public Grupo() {
	}

	public Grupo(int id, String nombre, int idTorneo) {
		this.id = id;
		this.nombre = nombre;
		this.idTorneo = idTorneo;
	}

	public int getId() {
		return id;
	}

	public String getNombre() {
		return nombre;
	}

	public int getIdTorneo() {
		return idTorneo;
	}

	public void setId(int id) {
		this.id = id;
	}

	public void setNombre(String n) {
		this.nombre = n;
	}

	public void setIdTorneo(int t) {
		this.idTorneo = t;
	}

	@Override
	public String toString() {
		return "Grupo " + nombre;
	}
}