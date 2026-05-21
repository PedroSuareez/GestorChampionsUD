package model;

public class Torneo {
	private int id;
	private String nombre;
	private int anio;
	private String estado;
	private Integer cantidadEquiposPorGrupo;
	private String formatoEliminatoria;
	private Integer numeroGrupos;

	
	public Torneo() {
	}

	public Torneo(int id, String nombre, int anio, String estado) {
		this.id = id;
		this.nombre = nombre;
		this.anio = anio;
		this.estado = estado;
	}

	public int getId() {
		return id;
	}

	public String getNombre() {
		return nombre;
	}

	public int getAnio() {
		return anio;
	}

	public String getEstado() {
		return estado;
	}

	public void setId(int id) {
		this.id = id;
	}

	public void setNombre(String n) {
		this.nombre = n;
	}

	public void setAnio(int a) {
		this.anio = a;
	}

	public void setEstado(String e) {
		this.estado = e;
	}

	@Override
	public String toString() {
		return nombre + " (" + anio + ")";
	}
	public Integer getCantidadEquiposPorGrupo() {
	    return cantidadEquiposPorGrupo;
	}

	public void setCantidadEquiposPorGrupo(Integer cantidadEquiposPorGrupo) {
	    this.cantidadEquiposPorGrupo = cantidadEquiposPorGrupo;
	}
	public String getFormatoEliminatoria() {
	    return formatoEliminatoria;
	}

	public void setFormatoEliminatoria(String f) {
	    this.formatoEliminatoria = f;
	}
	public Integer getNumeroGrupos() { return numeroGrupos; }
	public void setNumeroGrupos(Integer n) { this.numeroGrupos = n; }
	
}