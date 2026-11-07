package com.example.rsu_moviles.data.model;

import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.List;

// Recorrido de un día (tabla "recorridos"): pendiente → en_curso → completado
public class Recorrido {
    public static final String ESTADO_EN_CURSO = "en_curso";
    public static final String ESTADO_COMPLETADO = "completado";
    public static final String ESTADO_CANCELADO = "cancelado";

    @SerializedName("id")
    private int id;

    @SerializedName("programacion_id")
    private int programacionId;

    @SerializedName("fecha")
    private String fecha;            // yyyy-MM-dd

    @SerializedName("estado")
    private String estado;

    @SerializedName("hora_inicio")
    private String horaInicio;       // ISO 8601

    @SerializedName("hora_fin")
    private String horaFin;          // ISO 8601

    @SerializedName("observacion")
    private String observacion;

    @SerializedName("zona")
    private Programacion.Zona zona;

    @SerializedName("vehiculo")
    private Programacion.Vehiculo vehiculo;

    @SerializedName("turno")
    private Programacion.Turno turno;

    @SerializedName("ayudantes")
    private List<Programacion.Persona> ayudantes;

    // Solo viene en el detalle
    @SerializedName("coordenadas")
    private List<Coordenada> coordenadas;

    public int getId() { return id; }
    public int getProgramacionId() { return programacionId; }
    public String getFecha() { return fecha; }
    public String getEstado() { return estado; }
    public String getHoraInicio() { return horaInicio; }
    public String getHoraFin() { return horaFin; }
    public String getObservacion() { return observacion; }
    public Programacion.Zona getZona() { return zona; }
    public Programacion.Vehiculo getVehiculo() { return vehiculo; }
    public Programacion.Turno getTurno() { return turno; }
    public List<Programacion.Persona> getAyudantes() { return ayudantes != null ? ayudantes : new ArrayList<>(); }
    public List<Coordenada> getCoordenadas() { return coordenadas != null ? coordenadas : new ArrayList<>(); }

    public boolean estaEnCurso() { return ESTADO_EN_CURSO.equals(estado); }
}
