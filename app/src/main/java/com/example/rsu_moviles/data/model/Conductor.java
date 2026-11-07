package com.example.rsu_moviles.data.model;

import com.google.gson.annotations.SerializedName;

// Datos del personal que inició sesión en la app (tabla "personal" de la web)
public class Conductor {
    @SerializedName("id")
    private int id;

    @SerializedName("nombre")
    private String nombre;

    @SerializedName("dni")
    private String dni;

    @SerializedName("email")
    private String email;

    @SerializedName("telefono")
    private String telefono;

    @SerializedName("funcion")
    private String funcion;

    @SerializedName("foto")
    private String foto;

    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public String getDni() { return dni; }
    public String getEmail() { return email; }
    public String getTelefono() { return telefono; }
    public String getFuncion() { return funcion; }
    public String getFoto() { return foto; }
}
