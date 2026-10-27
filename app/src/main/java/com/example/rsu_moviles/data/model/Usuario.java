package com.example.rsu_moviles.data.model;

import com.google.gson.annotations.SerializedName;

public class Usuario {
    // Verificar esto luego con la tabla que corresponda en la BD
    @SerializedName("id")
    private int id;

    @SerializedName("nombre")
    private String nombre;

    @SerializedName("email")
    private String email;

    public Usuario(int id, String nombre, String email) {
        this.id = id;
        this.nombre = nombre;
        this.email = email;
    }

    public int getId() {
        return id;
    }
    public String getNombre() {
        return nombre;
    }
    public String getEmail() {
        return email;
    }
}
