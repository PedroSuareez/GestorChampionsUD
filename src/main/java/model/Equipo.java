package model;

public class Equipo {
	private int id;
	private String nombre;
	private int idCiudad;
	private String nombreCiudad;
	private int idGrupo;
	private int idEstado;
	private String estadoRegistro;
	private String nombreGrupo;


	public Equipo() {
	}

	public Equipo(int id, String nombre, int idCiudad, String nombreCiudad, int idGrupo, int idEstado, String estadoRegistro) {
		this.id = id;
		this.nombre = nombre;
		this.idCiudad = idCiudad;
		this.nombreCiudad = nombreCiudad;
		this.idGrupo = idGrupo;
		this.idEstado = idEstado;
		this.estadoRegistro = estadoRegistro;
	}

	public int getId() {
		return id;
	}

	public String getNombre() {
		return nombre;
	}

	public int getIdCiudad() {
		return idCiudad;
	}

	public String getNombreCiudad() {
		return nombreCiudad;
	}

	public int getIdGrupo() {
		return idGrupo;
	}

	// isActivo() se mantiene para no romper los XHTML que ya usan #{equipo.activo}
	public boolean isActivo() {
		return idEstado == 1;
	}

	public int getIdEstado() {
		return idEstado;
	}

	public String getEstadoRegistro() {
		return estadoRegistro;
	}

	public void setId(int id) {
		this.id = id;
	}

	public void setNombre(String n) {
		this.nombre = n;
	}

	public void setIdCiudad(int idCiudad) {
		this.idCiudad = idCiudad;
	}

	public void setNombreCiudad(String nombreCiudad) {
		this.nombreCiudad = nombreCiudad;
	}

	public void setIdGrupo(int g) {
		this.idGrupo = g;
	}

	public void setIdEstado(int idEstado) {
		this.idEstado = idEstado;
	}

	public void setEstadoRegistro(String estadoRegistro) {
		this.estadoRegistro = estadoRegistro;
	}

	public String getNombreGrupo() {
		return nombreGrupo;
	}

	public void setNombreGrupo(String nombreGrupo) {
		this.nombreGrupo = nombreGrupo;
	}

	@Override
	public String toString() {
		return nombre + " — " + nombreCiudad;
	}

}