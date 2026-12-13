package com.torneos.partido.modelo;

import com.torneos.partido.FasePartido;

/**
 * Entidad interna del modulo Partido. Los demas modulos no la ven: usan PartidoResumen.
 */
public class Partido {
    private int id;
    private int torneoId;
    private int localId;
    private int visitanteId;
    private Integer golesLocal;
    private Integer golesVisitante;
    private int jornada;
    private final FasePartido fase;
    private String localNombre;
    private String visitanteNombre;

    public Partido(int id, int torneoId, int localId, int visitanteId,
                   Integer golesLocal, Integer golesVisitante, int jornada) {
        this(id, torneoId, localId, visitanteId, golesLocal, golesVisitante, jornada, FasePartido.LIGUILLA);
    }

    public Partido(int id, int torneoId, int localId, int visitanteId,
                   Integer golesLocal, Integer golesVisitante, int jornada, FasePartido fase) {
        this.id = id; this.torneoId = torneoId; this.localId = localId; this.visitanteId = visitanteId;
        this.golesLocal = golesLocal; this.golesVisitante = golesVisitante; this.jornada = jornada;
        this.fase = fase;
    }
    public int getId() { return id; }
    public int getTorneoId() { return torneoId; }
    public int getLocalId() { return localId; }
    public int getVisitanteId() { return visitanteId; }
    public Integer getGolesLocal() { return golesLocal; }
    public Integer getGolesVisitante() { return golesVisitante; }
    public int getJornada() { return jornada; }
    public FasePartido getFase() { return fase; }
    public boolean isJugado() { return golesLocal != null && golesVisitante != null; }
    public String getLocalNombre() { return localNombre; }
    public String getVisitanteNombre() { return visitanteNombre; }
    public String getGanadorNombre() {
        if (!isJugado() || golesLocal.equals(golesVisitante)) {
            return null;
        }
        return golesLocal > golesVisitante ? localNombre : visitanteNombre;
    }
    public void setLocalNombre(String n) { this.localNombre = n; }
    public void setVisitanteNombre(String n) { this.visitanteNombre = n; }
}
