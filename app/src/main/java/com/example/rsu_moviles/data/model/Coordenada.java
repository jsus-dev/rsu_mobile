package com.example.rsu_moviles.data.model;

import com.google.gson.annotations.SerializedName;

// Punto GPS de un recorrido (tabla "coordenadas_recorrido")
public class Coordenada {
    @SerializedName("latitud")
    private double latitud;

    @SerializedName("longitud")
    private double longitud;

    @SerializedName("registrado_en")
    private String registradoEn;     // ISO 8601

    public Coordenada(double latitud, double longitud, String registradoEn) {
        this.latitud = latitud;
        this.longitud = longitud;
        this.registradoEn = registradoEn;
    }

    public double getLatitud() { return latitud; }
    public double getLongitud() { return longitud; }
    public String getRegistradoEn() { return registradoEn; }
}
