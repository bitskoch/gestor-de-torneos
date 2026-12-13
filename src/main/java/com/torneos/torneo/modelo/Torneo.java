package com.torneos.torneo.modelo;

import com.torneos.torneo.TorneoApi;

public class Torneo {
    public static final int MAX_EQUIPOS = TorneoApi.CUPO_MAXIMO;
    private int id;
    private String nombre;
    private String tipo;
    private String estado;
    private int maxEquipos;

    public Torneo(int id, String nombre, String tipo, String estado, int maxEquipos) {
        this.id = id; this.nombre = nombre; this.tipo = tipo; this.estado = estado; this.maxEquipos = maxEquipos;
    }
    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public String getTipo() { return tipo; }
    public String getEstado() { return estado; }
    public int getMaxEquipos() { return maxEquipos; }
}
