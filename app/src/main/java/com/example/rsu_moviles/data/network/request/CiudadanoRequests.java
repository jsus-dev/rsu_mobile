package com.example.rsu_moviles.data.network.request;

import com.google.gson.annotations.SerializedName;

// Cuerpos de las peticiones de la API del ciudadano
public final class CiudadanoRequests {

    private CiudadanoRequests() { }

    public static class Registro {
        @SerializedName("dni") private final String dni;
        @SerializedName("nombres") private final String nombres;
        @SerializedName("apellidos") private final String apellidos;
        @SerializedName("email") private final String email;
        @SerializedName("password") private final String password;
        @SerializedName("zona_id") private final int zonaId;

        public Registro(String dni, String nombres, String apellidos, String email, String password, int zonaId) {
            this.dni = dni;
            this.nombres = nombres;
            this.apellidos = apellidos;
            this.email = email;
            this.password = password;
            this.zonaId = zonaId;
        }
    }

    public static class CambiarZona {
        @SerializedName("zona_id") private final int zonaId;

        public CambiarZona(int zonaId) { this.zonaId = zonaId; }
    }

    public static class Calificar {
        @SerializedName("calificacion") private final int calificacion;
        @SerializedName("comentario") private final String comentario;

        public Calificar(int calificacion, String comentario) {
            this.calificacion = calificacion;
            this.comentario = comentario;
        }
    }
}
