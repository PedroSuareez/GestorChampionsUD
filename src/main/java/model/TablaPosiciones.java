package model;

public class TablaPosiciones {
    private int idTorneo;
    private int idGrupo;
    private String grupo;
    private int idEquipo;
    private String equipo;
    private int pj;
    private int g;
    private int e;
    private int p;
    private int gf;
    private int gc;
    private int dg;
    private int pts;
    private int posicionEnGrupo;


    // Getters y Setters
    public int getIdTorneo()    { return idTorneo; }
    public int getIdGrupo()     { return idGrupo; }
    public String getGrupo()    { return grupo; }
    public int getIdEquipo()    { return idEquipo; }
    public String getEquipo()   { return equipo; }
    public int getPj()          { return pj; }
    public int getG()           { return g; }
    public int getE()           { return e; }
    public int getP()           { return p; }
    public int getGf()          { return gf; }
    public int getGc()          { return gc; }
    public int getDg()          { return dg; }
    public int getPts()         { return pts; }

    public void setIdTorneo(int v)    { this.idTorneo = v; }
    public void setIdGrupo(int v)     { this.idGrupo = v; }
    public void setGrupo(String v)    { this.grupo = v; }
    public void setIdEquipo(int v)    { this.idEquipo = v; }
    public void setEquipo(String v)   { this.equipo = v; }
    public void setPj(int v)          { this.pj = v; }
    public void setG(int v)           { this.g = v; }
    public void setE(int v)           { this.e = v; }
    public void setP(int v)           { this.p = v; }
    public void setGf(int v)          { this.gf = v; }
    public void setGc(int v)          { this.gc = v; }
    public void setDg(int v)          { this.dg = v; }
    public void setPts(int v)         { this.pts = v; }
    public int getPosicionEnGrupo() { return posicionEnGrupo; }
    public void setPosicionEnGrupo(int v) { this.posicionEnGrupo = v; }
}