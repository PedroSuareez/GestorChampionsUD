package model;

public class Ciudad {
	private int id;
	private String nombreCiudad;

	public Ciudad() {
	}

	public Ciudad(int id, String nombreCiudad) {
		this.id = id;
		this.nombreCiudad = nombreCiudad;
	}

	public int getId() {
		return id;
	}

	public String getNombreCiudad() {
		return nombreCiudad;
	}

	public void setId(int id) {
		this.id = id;
	}

	public void setNombreCiudad(String n) {
		this.nombreCiudad = n;
	}
}