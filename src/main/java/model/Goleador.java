package model;

public class Goleador {
    private int id;
    private String nombre;
    private String apellido;
    private String equipo;
    private int goles;

    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public String getApellido() { return apellido; }
    public String getEquipo() { return equipo; }
    public int getGoles() { return goles; }
    public String getNombreCompleto() { return nombre + " " + apellido; }

    public void setId(int v) { this.id = v; }
    public void setNombre(String v) { this.nombre = v; }
    public void setApellido(String v) { this.apellido = v; }
    public void setEquipo(String v) { this.equipo = v; }
    public void setGoles(int v) { this.goles = v; }
}