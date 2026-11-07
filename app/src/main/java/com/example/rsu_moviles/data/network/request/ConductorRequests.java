package com.example.rsu_moviles.data.network.request;

import com.example.rsu_moviles.data.model.Coordenada;
import com.google.gson.annotations.SerializedName;

import java.util.List;

// Cuerpos que la app envía a la API del conductor
public final class ConductorRequests {

    private ConductorRequests() { }

    // POST movil/recorridos/iniciar
    public static class Iniciar {
        @SerializedName("programacion_id")
        private final int programacionId;

        public Iniciar(int programacionId) { this.programacionId = programacionId; }
    }

    // POST movil/recorridos/{id}/coordenadas
    public static class Coordenadas {
        @SerializedName("coordenadas")
        private final List<Coordenada> coordenadas;

        public Coordenadas(List<Coordenada> coordenadas) { this.coordenadas = coordenadas; }
    }

    // POST movil/recorridos/{id}/finalizar
    public static class Finalizar {
        @SerializedName("observacion")
        private final String observacion;

        public Finalizar(String observacion) { this.observacion = observacion; }
    }
}
