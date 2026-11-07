package com.example.rsu_moviles.data.network.response;

import com.example.rsu_moviles.data.model.Conductor;
import com.example.rsu_moviles.data.model.PersonalAsistencia;
import com.example.rsu_moviles.data.model.Programacion;
import com.example.rsu_moviles.data.model.Recorrido;
import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.List;

// Formas de las respuestas de la API del conductor (https://kiara.website/api/movil/...)
public final class ConductorResponses {

    private ConductorResponses() { }

    // POST movil/login
    public static class Login {
        @SerializedName("token")
        private String token;

        @SerializedName("conductor")
        private Conductor conductor;

        public String getToken() { return token; }
        public Conductor getConductor() { return conductor; }
    }

    // GET movil/yo
    public static class Yo {
        @SerializedName("conductor")
        private Conductor conductor;

        public Conductor getConductor() { return conductor; }
    }

    // GET movil/programaciones
    public static class Programaciones {
        @SerializedName("programaciones")
        private List<Programacion> programaciones;

        public List<Programacion> getProgramaciones() {
            return programaciones != null ? programaciones : new ArrayList<>();
        }
    }

    // GET movil/programacion-hoy
    public static class ProgramacionHoy {
        @SerializedName("fecha")
        private String fecha;

        @SerializedName("hay_programacion")
        private boolean hayProgramacion;

        @SerializedName("programacion")
        private Programacion programacion;

        @SerializedName("recorrido")
        private Recorrido recorrido;

        @SerializedName("personal")
        private List<PersonalAsistencia> personal;

        @SerializedName("todos_asistieron")
        private boolean todosAsistieron;

        @SerializedName("puede_iniciar")
        private boolean puedeIniciar;

        @SerializedName("motivo")
        private String motivo;

        public String getFecha() { return fecha; }
        public boolean isHayProgramacion() { return hayProgramacion; }
        public Programacion getProgramacion() { return programacion; }
        public Recorrido getRecorrido() { return recorrido; }
        public List<PersonalAsistencia> getPersonal() { return personal != null ? personal : new ArrayList<>(); }
        public boolean isTodosAsistieron() { return todosAsistieron; }
        public boolean isPuedeIniciar() { return puedeIniciar; }
        public String getMotivo() { return motivo; }
    }

    // POST iniciar / finalizar y GET detalle
    public static class UnRecorrido {
        @SerializedName("mensaje")
        private String mensaje;

        @SerializedName("recorrido")
        private Recorrido recorrido;

        public String getMensaje() { return mensaje; }
        public Recorrido getRecorrido() { return recorrido; }
    }

    // GET movil/recorridos
    public static class Recorridos {
        @SerializedName("recorridos")
        private List<Recorrido> recorridos;

        public List<Recorrido> getRecorridos() { return recorridos != null ? recorridos : new ArrayList<>(); }
    }

    // Respuestas que solo traen un mensaje (logout, coordenadas)
    public static class Mensaje {
        @SerializedName("mensaje")
        private String mensaje;

        @SerializedName("guardadas")
        private int guardadas;

        public String getMensaje() { return mensaje; }
        public int getGuardadas() { return guardadas; }
    }
}
