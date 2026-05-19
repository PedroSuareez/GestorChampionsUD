package model;

import java.time.LocalDate;

public class Partido {
	private int id;
	private int idEquipoLocal;
	private int idEquipoVisitante;
	private LocalDate fecha;
	private Integer golesLocal;
	private Integer golesVisitante;
	private String fase;
	private int idTorneo;

	// Auxiliares para mostrar en pantalla
	private String nombreEquipoLocal;
	private String nombreEquipoVisitante;
	private String nombreGrupoLocal;
	private String nombreGrupoVisitante;

	public Partido() {
	}

	public int getId() {
		return id;
	}

	public int getIdEquipoLocal() {
		return idEquipoLocal;
	}

	public int getIdEquipoVisitante() {
		return idEquipoVisitante;
	}

	public LocalDate getFecha() {
		return fecha;
	}

	public Integer getGolesLocal() {
		return golesLocal;
	}

	public Integer getGolesVisitante() {
		return golesVisitante;
	}

	public String getFase() {
		return fase;
	}

	public int getIdTorneo() {
		return idTorneo;
	}

	public String getNombreEquipoLocal() {
		return nombreEquipoLocal;
	}

	public String getNombreEquipoVisitante() {
		return nombreEquipoVisitante;
	}

	public void setId(int id) {
		this.id = id;
	}

	public void setIdEquipoLocal(int v) {
		this.idEquipoLocal = v;
	}

	public void setIdEquipoVisitante(int v) {
		this.idEquipoVisitante = v;
	}

	public void setFecha(LocalDate f) {
		this.fecha = f;
	}

	public void setGolesLocal(Integer g) {
		this.golesLocal = g;
	}

	public void setGolesVisitante(Integer g) {
		this.golesVisitante = g;
	}

	public void setFase(String f) {
		this.fase = f;
	}

	public void setIdTorneo(int t) {
		this.idTorneo = t;
	}

	public void setNombreEquipoLocal(String n) {
		this.nombreEquipoLocal = n;
	}

	public void setNombreEquipoVisitante(String n) {
		this.nombreEquipoVisitante = n;
	}

	public boolean tieneResultado() {
		return golesLocal != null && golesVisitante != null;
	}

	// En model/Partido.java
	public boolean isTieneResultado() {
		return golesLocal != null && golesVisitante != null;
	}

	public String getNombreGrupoLocal() {
		return nombreGrupoLocal;
	}

	public void setNombreGrupoLocal(String nombreGrupoLocal) {
		this.nombreGrupoLocal = nombreGrupoLocal;
	}

	public String getNombreGrupoVisitante() {
		return nombreGrupoVisitante;
	}

	public void setNombreGrupoVisitante(String nombreGrupoVisitante) {
		this.nombreGrupoVisitante = nombreGrupoVisitante;
	}

}