package model;

public class Usuario {
	private int id;
	private String nombre;
	private RolUsuario rol;

	public Usuario() {
	}

	public Usuario(int id, String nombre, RolUsuario rol) {
		this.id = id;
		this.nombre = nombre;
		this.rol = rol;
	}

	public int getId() {
		return id;
	}

	public String getNombre() {
		return nombre;
	}

	public RolUsuario getRol() {
		return rol;
	}

	public void setId(int id) {
		this.id = id;
	}

	public void setNombre(String n) {
		this.nombre = n;
	}

	public void setRol(RolUsuario r) {
		this.rol = r;
	}

	public boolean esAdmin() {
		return rol != null && ("ADMIN".equals(rol.getRol()) || "SUPERADMIN".equals(rol.getRol()));
	}

	public boolean esSuperAdmin() {
		return rol != null && "SUPERADMIN".equals(rol.getRol());
	}

	public boolean esViewer() {
		return rol != null && "VIEWER".equals(rol.getRol());
	}
}