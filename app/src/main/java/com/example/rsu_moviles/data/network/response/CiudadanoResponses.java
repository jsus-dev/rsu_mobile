package com.example.rsu_moviles.data.network.response;

import com.example.rsu_moviles.data.model.Programacion;
import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.List;

// Formas de las respuestas de la API del ciudadano (https://kiara.website/api/movil/ciudadano/...)
public final class CiudadanoResponses {

    private CiudadanoResponses() { }

    public static class Mensaje {
        @SerializedName("mensaje") private String mensaje;
        public String getMensaje() { return mensaje; }
    }

    // ===== Cuenta =====

    public static class Ciudadano {
        @SerializedName("id") private int id;
        @SerializedName("nombre") private String nombre;
        @SerializedName("dni") private String dni;
        @SerializedName("email") private String email;
        @SerializedName("telefono") private String telefono;
        @SerializedName("zona") private ZonaCorta zona;

        public int getId() { return id; }
        public String getNombre() { return nombre; }
        public String getDni() { return dni; }
        public String getEmail() { return email; }
        public String getTelefono() { return telefono; }
        public ZonaCorta getZona() { return zona; }
    }

    // Respuesta de registro y login: token + datos del ciudadano
    public static class Sesion {
        @SerializedName("mensaje") private String mensaje;
        @SerializedName("token") private String token;
        @SerializedName("ciudadano") private Ciudadano ciudadano;

        public String getMensaje() { return mensaje; }
        public String getToken() { return token; }
        public Ciudadano getCiudadano() { return ciudadano; }
    }

    public static class UnCiudadano {
        @SerializedName("ciudadano") private Ciudadano ciudadano;
        public Ciudadano getCiudadano() { return ciudadano; }
    }

    // ===== Zonas =====

    public static class ZonaCorta {
        @SerializedName("id") private int id;
        @SerializedName("nombre") private String nombre;

        public int getId() { return id; }
        public String getNombre() { return nombre; }
    }

    public static class Punto {
        @SerializedName("latitud") private double latitud;
        @SerializedName("longitud") private double longitud;

        public double getLatitud() { return latitud; }
        public double getLongitud() { return longitud; }
    }

    public static class Zona {
        @SerializedName("id") private int id;
        @SerializedName("nombre") private String nombre;
        @SerializedName("descripcion") private String descripcion;
        @SerializedName("distrito") private String distrito;
        @SerializedName("perimetro") private List<Punto> perimetro;

        public int getId() { return id; }
        public String getNombre() { return nombre; }
        public String getDescripcion() { return descripcion; }
        public String getDistrito() { return distrito; }
        public List<Punto> getPerimetro() { return perimetro != null ? perimetro : new ArrayList<>(); }

        // El selector de zona del registro muestra el nombre
        @Override
        public String toString() { return nombre; }
    }

    public static class Zonas {
        @SerializedName("zonas") private List<Zona> zonas;
        public List<Zona> getZonas() { return zonas != null ? zonas : new ArrayList<>(); }
    }

    public static class UnaZona {
        @SerializedName("zona") private Zona zona;
        public Zona getZona() { return zona; }
    }

    // ===== Días de recolección / recorridos =====

    public static class PuntoGps {
        @SerializedName("id") private int id;
        @SerializedName("latitud") private double latitud;
        @SerializedName("longitud") private double longitud;
        @SerializedName("registrado_en") private String registradoEn;

        public int getId() { return id; }
        public double getLatitud() { return latitud; }
        public double getLongitud() { return longitud; }
        public String getRegistradoEn() { return registradoEn; }
    }

    public static class Resena {
        @SerializedName("calificacion") private int calificacion;
        @SerializedName("comentario") private String comentario;

        public int getCalificacion() { return calificacion; }
        public String getComentario() { return comentario; }
    }

    // Un día de recolección de la zona (registro de la tabla "recorridos")
    public static class Dia {
        public static final String ESTADO_PENDIENTE = "pendiente";
        public static final String ESTADO_EN_CURSO = "en_curso";
        public static final String ESTADO_COMPLETADO = "completado";

        @SerializedName("id") private int id;
        @SerializedName("programacion_id") private int programacionId;
        @SerializedName("fecha") private String fecha;              // yyyy-MM-dd
        @SerializedName("estado") private String estado;
        @SerializedName("hora_inicio") private String horaInicio;    // ISO 8601
        @SerializedName("hora_fin") private String horaFin;          // ISO 8601
        @SerializedName("zona") private Zona zona;
        @SerializedName("vehiculo") private Programacion.Vehiculo vehiculo;
        @SerializedName("turno") private Programacion.Turno turno;
        @SerializedName("conductor") private Programacion.Persona conductor;
        @SerializedName("ayudantes") private List<Programacion.Persona> ayudantes;

        // Historial y detalle
        @SerializedName("calificacion_promedio") private Double calificacionPromedio;
        @SerializedName("total_calificaciones") private int totalCalificaciones;
        @SerializedName("mi_calificacion") private Integer miCalificacion;

        // Solo en el detalle
        @SerializedName("observacion") private String observacion;
        @SerializedName("coordenadas") private List<PuntoGps> coordenadas;
        @SerializedName("mi_resena") private Resena miResena;
        @SerializedName("puede_calificar") private boolean puedeCalificar;

        public int getId() { return id; }
        public int getProgramacionId() { return programacionId; }
        public String getFecha() { return fecha; }
        public String getEstado() { return estado; }
        public String getHoraInicio() { return horaInicio; }
        public String getHoraFin() { return horaFin; }
        public Zona getZona() { return zona; }
        public Programacion.Vehiculo getVehiculo() { return vehiculo; }
        public Programacion.Turno getTurno() { return turno; }
        public Programacion.Persona getConductor() { return conductor; }
        public List<Programacion.Persona> getAyudantes() { return ayudantes != null ? ayudantes : new ArrayList<>(); }
        public Double getCalificacionPromedio() { return calificacionPromedio; }
        public int getTotalCalificaciones() { return totalCalificaciones; }
        public Integer getMiCalificacion() { return miCalificacion; }
        public String getObservacion() { return observacion; }
        public List<PuntoGps> getCoordenadas() { return coordenadas != null ? coordenadas : new ArrayList<>(); }
        public Resena getMiResena() { return miResena; }
        public boolean puedeCalificar() { return puedeCalificar; }

        public boolean estaEnCurso() { return ESTADO_EN_CURSO.equals(estado); }
        public boolean estaCompletado() { return ESTADO_COMPLETADO.equals(estado); }
    }

    public static class Programaciones {
        @SerializedName("mes") private String mes;   // yyyy-MM
        @SerializedName("zona") private Zona zona;
        @SerializedName("programaciones") private List<Dia> programaciones;

        public String getMes() { return mes; }
        public Zona getZona() { return zona; }
        public List<Dia> getProgramaciones() { return programaciones != null ? programaciones : new ArrayList<>(); }
    }

    public static class Recorridos {
        @SerializedName("recorridos") private List<Dia> recorridos;
        public List<Dia> getRecorridos() { return recorridos != null ? recorridos : new ArrayList<>(); }
    }

    public static class UnDia {
        @SerializedName("recorrido") private Dia recorrido;
        public Dia getRecorrido() { return recorrido; }
    }

    // Posición del camión en vivo (solo los puntos nuevos desde "despues_de")
    public static class Seguimiento {
        @SerializedName("id") private int id;
        @SerializedName("estado") private String estado;
        @SerializedName("hora_inicio") private String horaInicio;
        @SerializedName("hora_fin") private String horaFin;
        @SerializedName("coordenadas") private List<PuntoGps> coordenadas;
        @SerializedName("ultima") private PuntoGps ultima;

        public int getId() { return id; }
        public String getEstado() { return estado; }
        public String getHoraInicio() { return horaInicio; }
        public String getHoraFin() { return horaFin; }
        public List<PuntoGps> getCoordenadas() { return coordenadas != null ? coordenadas : new ArrayList<>(); }
        public PuntoGps getUltima() { return ultima; }
    }

    public static class Calificado {
        @SerializedName("mensaje") private String mensaje;
        @SerializedName("resena") private Resena resena;

        public String getMensaje() { return mensaje; }
        public Resena getResena() { return resena; }
    }
}
