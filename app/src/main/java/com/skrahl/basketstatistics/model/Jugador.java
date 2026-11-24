package com.skrahl.basketstatistics.model;

public class Jugador {
    private String id;
    private String uid;
    private String nombre;
    private int dorsal;
    private String posicion;
    private double puntosPromedio;

    public Jugador() {
    }

    public Jugador(String id, String uid, String nombre, int dorsal, String posicion, double puntosPromedio) {
        this.id = id;
        this.uid = uid;
        this.nombre = nombre;
        this.dorsal = dorsal;
        this.posicion = posicion;
        this.puntosPromedio = puntosPromedio;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public int getDorsal() {
        return dorsal;
    }

    public void setDorsal(int dorsal) {
        this.dorsal = dorsal;
    }

    public String getPosicion() {
        return posicion;
    }

    public void setPosicion(String posicion) {
        this.posicion = posicion;
    }

    public double getPuntosPromedio() {
        return puntosPromedio;
    }

    public void setPuntosPromedio(double puntosPromedio) {
        this.puntosPromedio = puntosPromedio;
    }
}