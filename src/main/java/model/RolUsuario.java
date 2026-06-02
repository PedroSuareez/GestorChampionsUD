package model;

public class RolUsuario {
	private int id;
	private String rol;

	public RolUsuario() {
	}

	public RolUsuario(int id, String rol) {
		this.id = id;
		this.rol = rol;
	}

	public int getId() {
		return id;
	}

	public String getRol() {
		return rol;
	}

	public void setId(int id) {
		this.id = id;
	}

	public void setRol(String rol) {
		this.rol = rol;
	}
}