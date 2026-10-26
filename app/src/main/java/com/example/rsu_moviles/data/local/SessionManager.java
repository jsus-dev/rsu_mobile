package com.example.rsu_moviles.data.local;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {
    private static final String PREFS_NAME  = "recolecta_sesion";
    private static final String KEY_TOKEN   = "token";
    private static final String KEY_ROL     = "rol";

    private static SessionManager instance;
    private final SharedPreferences prefs;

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
    }

    public String getToken()    { return prefs.getString(KEY_TOKEN, null); }
    public String getRol()      { return prefs.getString(KEY_ROL, null); }

    // Recordar si ya se inició sesión
    public boolean haySesion()  { return getToken() != null; }

    // Cerrar sesión
    public void cerrarSesion()  { prefs.edit().clear().apply(); }
}
