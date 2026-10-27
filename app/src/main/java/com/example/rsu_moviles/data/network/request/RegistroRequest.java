package com.example.rsu_moviles.data.network.request;

import com.google.gson.annotations.SerializedName;

public class RegistroRequest {
    @SerializedName("nombre")
    private final String nombre;

    @SerializedName("email")
    private final String email;

    @SerializedName("password")
    private final String password;

    @SerializedName("password_confirmation")
    private final String passwordConfirmation;

    @SerializedName("direccion")
    private final String direccion;

    @SerializedName("distrito_id")
    private final int distritoId;

    public RegistroRequest(String nombre, String email, String password, String passwordConfirmation, String direccion, int distritoId) {
        this.nombre = nombre;
        this.email = email;
        this.password = password;
        this.passwordConfirmation = passwordConfirmation;
        this.direccion = direccion;
        this.distritoId = distritoId;
    }

    public String getNombre() {
        return nombre;
    }
    public String getEmail() {
        return email;
    }
    public String getPassword() {
        return password;
    }
}
