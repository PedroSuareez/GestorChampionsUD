package model;

public class Jugador {
	private int id;
	private String nombre;
	private String apellido;
	private int numeroCamiseta;
	private String posicion;
	private int idEquipo;
	private boolean activo;
	private String nombreEquipo; // ← NUEVO: nombre del equipo para mostrar en selects

	public Jugador() {
	}

	public Jugador(int id, String nombre, String apellido, int numeroCamiseta, String posicion, int idEquipo,
			boolean activo) {
		this.id = id;
		this.nombre = nombre;
		this.apellido = apellido;
		this.numeroCamiseta = numeroCamiseta;
		this.posicion = posicion;
		this.idEquipo = idEquipo;
		this.activo = activo;
	}

	public int getId() {
		return id;
	}

	public String getNombre() {
		return nombre;
	}

	public String getApellido() {
		return apellido;
	}

	public int getNumeroCamiseta() {
		return numeroCamiseta;
	}

	public String getPosicion() {
		return posicion;
	}

	public int getIdEquipo() {
		return idEquipo;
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

	public void setApellido(String a) {
		this.apellido = a;
	}

	public void setNumeroCamiseta(int nc) {
		this.numeroCamiseta = nc;
	}

	public void setPosicion(String p) {
		this.posicion = p;
	}

	public void setIdEquipo(int e) {
		this.idEquipo = e;
	}

	public void setActivo(boolean a) {
		this.activo = a;
	}

	public String getNombreCompleto() {
		return nombre + " " + apellido;
	}

	public String getNombreEquipo() {
		return nombreEquipo;
	} // ← NUEVO

	public void setNombreEquipo(String n) {
		this.nombreEquipo = n;
	} // ← NUEVO
}