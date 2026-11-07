package com.example.rsu_moviles.data.model;

import com.google.gson.annotations.SerializedName;

// Integrante del equipo de hoy con su estado de asistencia
public class PersonalAsistencia {
    @SerializedName("id")
    private int id;

    @SerializedName("nombre")
    private String nombre;

    @SerializedName("rol")
    private String rol;              // conductor | ayudante

    @SerializedName("es_usuario_actual")
    private boolean esUsuarioActual;

    @SerializedName("asistio")
    private boolean asistio;

    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public String getRol() { return rol; }
    public boolean isEsUsuarioActual() { return esUsuarioActual; }
    public boolean isAsistio() { return asistio; }
}
