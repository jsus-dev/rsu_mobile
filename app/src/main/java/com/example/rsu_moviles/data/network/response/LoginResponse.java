package com.example.rsu_moviles.data.network.response;

import com.example.rsu_moviles.data.model.Conductor;
import com.example.rsu_moviles.data.model.Usuario;
import com.google.gson.annotations.SerializedName;

public class LoginResponse {
    @SerializedName("token")
    private String token;

    @SerializedName("rol")
    private String rol;

    // Ciudadano (mock)
    @SerializedName("usuario")
    private Usuario usuario;

    // Trabajador municipal (API real)
    @SerializedName("conductor")
    private Conductor conductor;

    public LoginResponse(String token, String rol, Usuario usuario) {
        this.token = token;
        this.rol = rol;
        this.usuario = usuario;
    }

    public LoginResponse(String token, String rol, Conductor conductor) {
        this.token = token;
        this.rol = rol;
        this.conductor = conductor;
    }

    public String getToken() {
        return token;
    }
    public String getRol() {
        return rol;
    }
    public Usuario getUsuario() {
        return usuario;
    }
    public Conductor getConductor() {
        return conductor;
    }
}
