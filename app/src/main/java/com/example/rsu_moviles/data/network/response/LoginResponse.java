package com.example.rsu_moviles.data.network.response;

import com.example.rsu_moviles.data.model.Usuario;
import com.google.gson.annotations.SerializedName;

public class LoginResponse {
    @SerializedName("token")
    private String token;

    @SerializedName("rol")
    private String rol;

    @SerializedName("usuario")
    private Usuario usuario;

    public LoginResponse(String token, String rol, Usuario usuario) {
        this.token = token;
        this.rol = rol;
        this.usuario = usuario;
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
}
