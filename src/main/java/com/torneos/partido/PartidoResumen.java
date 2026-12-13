package com.torneos.partido;

import com.torneos.partido.modelo.Partido;

/**
 * Vista publica e inmutable de un partido para otros modulos y para la API REST (DTO).
 * Evita exponer la entidad interna Partido (contexto delimitado "Calendario y resultados").
 */
public final class PartidoResumen {

    private final int id;
    private final int torneoId;
    private final int localId;
    private final int visitanteId;
    private final Integer golesLocal;
    private final Integer golesVisitante;
    private final int jornada;
    private final FasePartido fase;
    private final String localNombre;
    private final String visitanteNombre;

    public PartidoResumen(int id, int torneoId, int localId, int visitanteId, Integer golesLocal,
                          Integer golesVisitante, int jornada, FasePartido fase,
                          String localNombre, String visitanteNombre) {
        this.id = id;
        this.torneoId = torneoId;
        this.localId = localId;
        this.visitanteId = visitanteId;
        this.golesLocal = golesLocal;
        this.golesVisitante = golesVisitante;
        this.jornada = jornada;
        this.fase = fase;
        this.localNombre = localNombre;
        this.visitanteNombre = visitanteNombre;
    }

    static PartidoResumen de(Partido p) {
        return new PartidoResumen(p.getId(), p.getTorneoId(), p.getLocalId(), p.getVisitanteId(),
                p.getGolesLocal(), p.getGolesVisitante(), p.getJornada(), p.getFase(),
                p.getLocalNombre(), p.getVisitanteNombre());
    }

    public int getId() { return id; }
    public int getTorneoId() { return torneoId; }
    public int getLocalId() { return localId; }
    public int getVisitanteId() { return visitanteId; }
    public Integer getGolesLocal() { return golesLocal; }
    public Integer getGolesVisitante() { return golesVisitante; }
    public int getJornada() { return jornada; }
    public FasePartido getFase() { return fase; }
    public String getLocalNombre() { return localNombre; }
    public String getVisitanteNombre() { return visitanteNombre; }
    public boolean isJugado() { return golesLocal != null && golesVisitante != null; }

    public String getGanadorNombre() {
        if (!isJugado() || golesLocal.equals(golesVisitante)) {
            return null;
        }
        return golesLocal > golesVisitante ? localNombre : visitanteNombre;
    }
}
