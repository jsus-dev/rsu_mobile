package com.example.rsu_moviles.data.local;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.rsu_moviles.data.model.Conductor;
import com.example.rsu_moviles.data.network.response.CiudadanoResponses;
import com.google.gson.Gson;

public class SessionManager {
    private static final String PREFS_NAME  = "recolecta_sesion";
    private static final String KEY_TOKEN   = "token";
    private static final String KEY_ROL     = "rol";
    private static final String KEY_CONDUCTOR = "conductor";
    private static final String KEY_CIUDADANO = "ciudadano";
    private static final String KEY_RECORRIDO_EN_CURSO = "recorrido_en_curso";

    private static SessionManager instance;
    private final SharedPreferences prefs;
    private final Gson gson = new Gson();

    // Avisa a la pantalla abierta que el token dejó de valer (401) para volver al login
    private final MutableLiveData<Boolean> sesionExpirada = new MutableLiveData<>(false);

    private SessionManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(
                PREFS_NAME,
                Context.MODE_PRIVATE
        );
    }

    // Singleton
    public static synchronized SessionManager getInstance(Context context) {
        if (instance == null) {
            instance = new SessionManager(context);
        }
        return instance;
    }

    // Función que se llama después de un login exitoso
    public void guardarSesion(String token, String rol) {
        prefs.edit()
                .putString(KEY_TOKEN, token)
                .putString(KEY_ROL, rol)
                .apply();
        sesionExpirada.postValue(false);
    }

    public void guardarConductor(Conductor conductor) {
        prefs.edit().putString(KEY_CONDUCTOR, gson.toJson(conductor)).apply();
    }

    public Conductor getConductor() {
        String json = prefs.getString(KEY_CONDUCTOR, null);
        return json != null ? gson.fromJson(json, Conductor.class) : null;
    }

    public void guardarCiudadano(CiudadanoResponses.Ciudadano ciudadano) {
        prefs.edit().putString(KEY_CIUDADANO, gson.toJson(ciudadano)).apply();
    }

    public CiudadanoResponses.Ciudadano getCiudadano() {
        String json = prefs.getString(KEY_CIUDADANO, null);
        return json != null ? gson.fromJson(json, CiudadanoResponses.Ciudadano.class) : null;
    }

    // Recorrido que se está rastreando, para retomarlo si la app se cerró
    public void guardarRecorridoEnCurso(int recorridoId) {
        prefs.edit().putInt(KEY_RECORRIDO_EN_CURSO, recorridoId).apply();
    }

    public int getRecorridoEnCurso() { return prefs.getInt(KEY_RECORRIDO_EN_CURSO, 0); }

    public void limpiarRecorridoEnCurso() { prefs.edit().remove(KEY_RECORRIDO_EN_CURSO).apply(); }

    public String getToken()    { return prefs.getString(KEY_TOKEN, null); }
    public String getRol()      { return prefs.getString(KEY_ROL, null); }

    // Recordar si ya se inició sesión
    public boolean haySesion()  { return getToken() != null; }

    // Cerrar sesión
    public void cerrarSesion()  { prefs.edit().clear().apply(); }

    // El servidor rechazó el token: se borra la sesión y se avisa a quien esté observando
    public void expirarSesion() {
        cerrarSesion();
        sesionExpirada.postValue(true);
    }

    public LiveData<Boolean> getSesionExpirada() { return sesionExpirada; }
}
