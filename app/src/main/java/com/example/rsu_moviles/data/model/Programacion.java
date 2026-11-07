package com.example.rsu_moviles.data.model;

import com.example.rsu_moviles.utils.FechaUtils;
import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.List;

// Programación de recolección (tabla "programaciones")
public class Programacion {
    @SerializedName("id")
    private int id;

    @SerializedName("estado")
    private String estado;

    @SerializedName("fecha_inicio")
    private String fechaInicio;      // yyyy-MM-dd

    @SerializedName("fecha_termino")
    private String fechaTermino;     // yyyy-MM-dd

    @SerializedName("fecha")
    private String fecha;            // día concreto de la lista "Mis Programaciones" (yyyy-MM-dd)

    @SerializedName("dias_semana")
    private List<String> diasSemana;

    @SerializedName("zona")
    private Zona zona;

    @SerializedName("vehiculo")
    private Vehiculo vehiculo;

    @SerializedName("turno")
    private Turno turno;

    @SerializedName("ayudantes")
    private List<Persona> ayudantes;

    public int getId() { return id; }
    public String getEstado() { return estado; }
    public String getFechaInicio() { return fechaInicio; }
    public String getFechaTermino() { return fechaTermino; }
    public String getFecha() { return fecha != null ? fecha : fechaInicio; }
    public boolean esHoy() { return FechaUtils.hoy().equals(getFecha()); }
    public List<String> getDiasSemana() { return diasSemana != null ? diasSemana : new ArrayList<>(); }
    public Zona getZona() { return zona; }
    public Vehiculo getVehiculo() { return vehiculo; }
    public Turno getTurno() { return turno; }
    public List<Persona> getAyudantes() { return ayudantes != null ? ayudantes : new ArrayList<>(); }

    public static class Zona {
        @SerializedName("id")
        private int id;

        @SerializedName("nombre")
        private String nombre;

        public int getId() { return id; }
        public String getNombre() { return nombre; }
    }

    public static class Vehiculo {
        @SerializedName("id")
        private int id;

        @SerializedName("nombre")
        private String nombre;

        @SerializedName("placa")
        private String placa;

        public int getId() { return id; }
        public String getNombre() { return nombre; }
        public String getPlaca() { return placa; }
    }

    public static class Turno {
        @SerializedName("id")
        private int id;

        @SerializedName("nombre")
        private String nombre;

        @SerializedName("hora_inicio")
        private String horaInicio;   // HH:mm

        @SerializedName("hora_fin")
        private String horaFin;      // HH:mm

        public int getId() { return id; }
        public String getNombre() { return nombre; }
        public String getHoraInicio() { return horaInicio; }
        public String getHoraFin() { return horaFin; }
    }

    public static class Persona {
        @SerializedName("id")
        private int id;

        @SerializedName("nombre")
        private String nombre;

        public int getId() { return id; }
        public String getNombre() { return nombre; }
    }
}
