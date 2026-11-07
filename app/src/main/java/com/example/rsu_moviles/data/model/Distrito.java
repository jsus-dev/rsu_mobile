package com.example.rsu_moviles.data.model;

import androidx.annotation.NonNull;
import com.google.gson.annotations.SerializedName;

public class Distrito {
    @SerializedName("id")
    private int id;

    @SerializedName("nombre")
    private String nombre;

    public Distrito(int id, String nombre) {
        this.id = id;
        this.nombre = nombre;
    }

    public int getId() {
        return id;
    }
    public String getNombre() {
        return nombre;
    }

    @NonNull
    @Override
    public String toString() {
        return nombre != null ? nombre : "";
    }
}
