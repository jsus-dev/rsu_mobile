package com.example.rsu_moviles.data.network.response;

import com.example.rsu_moviles.data.model.Conductor;

// Resultado común de iniciar sesión: token, rol y los datos del conductor o del ciudadano
public class LoginResponse {
    private final String token;
    private final String rol;
    private Conductor conductor;
    private CiudadanoResponses.Ciudadano ciudadano;

    public LoginResponse(String token, String rol, Conductor conductor) {
        this.token = token;
        this.rol = rol;
        this.conductor = conductor;
    }

    public LoginResponse(String token, String rol, CiudadanoResponses.Ciudadano ciudadano) {
        this.token = token;
        this.rol = rol;
        this.ciudadano = ciudadano;
    }

    public String getToken() {
        return token;
    }
    public String getRol() {
        return rol;
    }
    public Conductor getConductor() {
        return conductor;
    }
    public CiudadanoResponses.Ciudadano getCiudadano() {
        return ciudadano;
    }
}
