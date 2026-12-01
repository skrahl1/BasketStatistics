package com.skrahl.basketstatistics.model;

public class Partido {
    private int id;
    private String rival;
    private String fecha;
    private int puntosFavor;
    private int puntosContra;
    private String condicion; // "Local" o "Visita"
    private boolean esOficial;
    private float calificacion;
    private String cancha;

    public Partido() {
    }

    public Partido(int id, String rival, String fecha, int puntosFavor, int puntosContra,
                   String condicion, boolean esOficial, float calificacion, String cancha) {
        this.id = id;
        this.rival = rival;
        this.fecha = fecha;
        this.puntosFavor = puntosFavor;
        this.puntosContra = puntosContra;
        this.condicion = condicion;
        this.esOficial = esOficial;
        this.calificacion = calificacion;
        this.cancha = cancha;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getRival() { return rival; }
    public void setRival(String rival) { this.rival = rival; }

    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }

    public int getPuntosFavor() { return puntosFavor; }
    public void setPuntosFavor(int puntosFavor) { this.puntosFavor = puntosFavor; }

    public int getPuntosContra() { return puntosContra; }
    public void setPuntosContra(int puntosContra) { this.puntosContra = puntosContra; }

    public String getCondicion() { return condicion; }
    public void setCondicion(String condicion) { this.condicion = condicion; }

    public boolean isEsOficial() { return esOficial; }
    public void setEsOficial(boolean esOficial) { this.esOficial = esOficial; }

    public float getCalificacion() { return calificacion; }
    public void setCalificacion(float calificacion) { this.calificacion = calificacion; }

    public String getCancha() { return cancha; }
    public void setCancha(String cancha) { this.cancha = cancha; }
}