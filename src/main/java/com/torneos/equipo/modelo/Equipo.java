package com.torneos.equipo.modelo;

public class Equipo {
    private int id;
    private String nombre;
    private String ciudad;
    private int torneoId;

    public Equipo(int id, String nombre, String ciudad, int torneoId) {
        this.id = id; this.nombre = nombre; this.ciudad = ciudad; this.torneoId = torneoId;
    }
    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public String getCiudad() { return ciudad; }
    public int getTorneoId() { return torneoId; }
}
