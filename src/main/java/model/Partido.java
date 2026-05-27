package model;

import java.time.LocalDate;

public class Partido {
	private int id;
	private LocalDate fecha;
	private int idFase;       // ← MIGRADO: antes era String fase directa
	private String fase;      // ← se mantiene para mostrar en vistas (viene del JOIN con FasePartido)
	private int idTorneo;

	// MIGRADO: idEquipoLocal/Visitante ya no están en la tabla Partido,
	// ahora vienen de ParticipacionPartido. Se mantienen como campos
	// transient para no romper las vistas y services existentes.
	private int idEquipoLocal;
	private int idEquipoVisitante;

	// MIGRADO: golesLocal/Visitante ya no están en la tabla Partido,
	// el marcador se calcula desde la tabla Gol. Se mantienen como
	// campos transient para que las vistas sigan funcionando.
	private Integer golesLocal;
	private Integer golesVisitante;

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

	public int getIdFase() {
		return idFase;
	}

	public String getFase() {
		return fase;
	}

	public int getIdTorneo() {
		return idTorneo;
	}

	// Campos calculados desde ParticipacionPartido
	public int getIdEquipoLocal() {
		return idEquipoLocal;
	}

	public int getIdEquipoVisitante() {
		return idEquipoVisitante;
	}

	// Campos calculados desde tabla Gol
	public Integer getGolesLocal() {
		return golesLocal;
	}

	public Integer getGolesVisitante() {
		return golesVisitante;
	}

	public LocalDate getFecha() {
		return fecha;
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

	public void setIdFase(int idFase) {
		this.idFase = idFase;
	}

	public void setFase(String f) {
		this.fase = f;
	}

	public void setIdTorneo(int t) {
		this.idTorneo = t;
	}

	public void setIdEquipoLocal(int v) {
		this.idEquipoLocal = v;
	}

	public void setIdEquipoVisitante(int v) {
		this.idEquipoVisitante = v;
	}

	public void setGolesLocal(Integer g) {
		this.golesLocal = g;
	}

	public void setGolesVisitante(Integer g) {
		this.golesVisitante = g;
	}

	public void setFecha(LocalDate f) {
		this.fecha = f;
	}

	public void setNombreEquipoLocal(String n) {
		this.nombreEquipoLocal = n;
	}

	public void setNombreEquipoVisitante(String n) {
		this.nombreEquipoVisitante = n;
	}

	// tieneResultado() ahora se basa en si los goles calculados fueron cargados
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