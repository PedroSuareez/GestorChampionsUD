package model;

public class ParticipacionPartido {
	private int idPartido;
	private int idEquipo;
	private int idRol;
	private boolean clasificado;
	private String rolPartido;
	private String nombreEquipo;

	public int getIdPartido() {
		return idPartido;
	}

	public int getIdEquipo() {
		return idEquipo;
	}

	public int getIdRol() {
		return idRol;
	}

	public boolean isClasificado() {
		return clasificado;
	}

	public String getRolPartido() {
		return rolPartido;
	}

	public String getNombreEquipo() {
		return nombreEquipo;
	}

	public void setIdPartido(int v) {
		this.idPartido = v;
	}

	public void setIdEquipo(int v) {
		this.idEquipo = v;
	}

	public void setIdRol(int v) {
		this.idRol = v;
	}

	public void setClasificado(boolean v) {
		this.clasificado = v;
	}

	public void setRolPartido(String v) {
		this.rolPartido = v;
	}

	public void setNombreEquipo(String v) {
		this.nombreEquipo = v;
	}
}