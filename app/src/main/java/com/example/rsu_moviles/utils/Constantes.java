package com.example.rsu_moviles.utils;

public class Constantes {
    // Claves del argumento que se le pasa al login
    public static final String ARG_TIPO_ACCESO = "tipoAcceso";

    // Tipos de acceso
    public static final String TIPO_TRABAJADOR = "TRABAJADOR";
    public static final String TIPO_CIUDADANO = "CIUDADANO";

    // Roles (debe coincidir con los nombres de la tabla "roles")
    public static final String ROL_CONDUCTOR = "conductor";
    public static final String ROL_CIUDADANO = "ciudadano";

    // Email que el Registro le pasa al Login para dejarlo escrito
    public static final String ARG_EMAIL = "email";

    // Debe coincidir con la regla min:X del backend
    public static final int PASSWORD_MIN = 8;

    // Avance 09: "Seleccionar zona" devuelve la zona elegida al Registro
    public static final String RESULTADO_ZONA = "zona_elegida";
    public static final String ARG_ZONA_ID = "zonaId";
    public static final String MODO_ZONA_REGISTRO = "registro";
}
