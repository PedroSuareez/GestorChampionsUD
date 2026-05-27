package model;

public class Jugador {
	private int id;
	private String nombre;
	private String apellido;
	private int numeroCamiseta;
	private int idPosicion;       // ← MIGRADO: antes era String posicion
	private String posicion;      // ← se mantiene para mostrar en vistas
	private int idEquipo;
	private int idEstado;         // ← MIGRADO: antes era boolean activo
	private String nombreEquipo;  // ← NUEVO: nombre del equipo para mostrar en selects

	public Jugador() {
	}

	public Jugador(int id, String nombre, String apellido, int numeroCamiseta, int idPosicion, String posicion,
			int idEquipo, int idEstado) {
		this.id = id;
		this.nombre = nombre;
		this.apellido = apellido;
		this.numeroCamiseta = numeroCamiseta;
		this.idPosicion = idPosicion;
		this.posicion = posicion;
		this.idEquipo = idEquipo;
		this.idEstado = idEstado;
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

	public int getIdPosicion() {
		return idPosicion;
	}

	public String getPosicion() {
		return posicion;
	}

	public int getIdEquipo() {
		return idEquipo;
	}

	// isActivo() se mantiene para no romper los XHTML que ya usan #{jugador.activo}
	public boolean isActivo() {
		return idEstado == 1;
	}

	public int getIdEstado() {
		return idEstado;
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

	public void setIdPosicion(int idPosicion) {
		this.idPosicion = idPosicion;
	}

	public void setPosicion(String p) {
		this.posicion = p;
	}

	public void setIdEquipo(int e) {
		this.idEquipo = e;
	}

	public void setIdEstado(int idEstado) {
		this.idEstado = idEstado;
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