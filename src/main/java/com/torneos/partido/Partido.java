package com.torneos.partido;

public class Partido {
    private int id;
    private int torneoId;
    private int localId;
    private int visitanteId;
    private Integer golesLocal;
    private Integer golesVisitante;
    private int jornada;
    private String localNombre;
    private String visitanteNombre;

    public Partido(int id, int torneoId, int localId, int visitanteId,
                   Integer golesLocal, Integer golesVisitante, int jornada) {
        this.id = id; this.torneoId = torneoId; this.localId = localId; this.visitanteId = visitanteId;
        this.golesLocal = golesLocal; this.golesVisitante = golesVisitante; this.jornada = jornada;
    }
    public int getId() { return id; }
    public int getTorneoId() { return torneoId; }
    public int getLocalId() { return localId; }
    public int getVisitanteId() { return visitanteId; }
    public Integer getGolesLocal() { return golesLocal; }
    public Integer getGolesVisitante() { return golesVisitante; }
    public int getJornada() { return jornada; }
    public String getLocalNombre() { return localNombre; }
    public String getVisitanteNombre() { return visitanteNombre; }
    public void setLocalNombre(String n) { this.localNombre = n; }
    public void setVisitanteNombre(String n) { this.visitanteNombre = n; }
}
