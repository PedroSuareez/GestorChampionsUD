package model;

public class Equipo {
	private int id;
	private String nombre;
	private String ciudad;
	private int idGrupo;
	private boolean activo;
	private String nombreGrupo;


	public Equipo() {
	}

	public Equipo(int id, String nombre, String ciudad, int idGrupo, boolean activo) {
		this.id = id;
		this.nombre = nombre;
		this.ciudad = ciudad;
		this.idGrupo = idGrupo;
		this.activo = activo;
	}

	public int getId() {
		return id;
	}

	public String getNombre() {
		return nombre;
	}

	public String getCiudad() {
		return ciudad;
	}

	public int getIdGrupo() {
		return idGrupo;
	}

	public boolean isActivo() {
		return activo;
	}

	public void setId(int id) {
		this.id = id;
	}

	public void setNombre(String n) {
		this.nombre = n;
	}

	public void setCiudad(String c) {
		this.ciudad = c;
	}

	public void setIdGrupo(int g) {
		this.idGrupo = g;
	}

	public void setActivo(boolean a) {
		this.activo = a;
	}
	

	public String getNombreGrupo() {
		return nombreGrupo;
	}

	public void setNombreGrupo(String nombreGrupo) {
		this.nombreGrupo = nombreGrupo;
	}

	@Override
	public String toString() {
		return nombre + " — " + ciudad;
	}
	
}