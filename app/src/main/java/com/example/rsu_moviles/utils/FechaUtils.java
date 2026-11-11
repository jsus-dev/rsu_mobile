package com.example.rsu_moviles.utils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

// Conversión y formato de fechas que vienen de la API (yyyy-MM-dd e ISO 8601)
public final class FechaUtils {
    private static final Locale ES = new Locale("es", "PE");
    private static final TimeZone TZ_PERU = TimeZone.getTimeZone("America/Lima");
    private static final String PATRON_ISO = "yyyy-MM-dd'T'HH:mm:ssXXX";
    private static final String PATRON_FECHA = "yyyy-MM-dd";

    private FechaUtils() { }

    public static String ahoraIso() {
        SimpleDateFormat sdf = new SimpleDateFormat(PATRON_ISO, Locale.US);
        sdf.setTimeZone(TZ_PERU);
        return sdf.format(new Date());
    }

    public static Date desdeIso(String iso) {
        if (iso == null) return null;
        try {
            SimpleDateFormat sdf = new SimpleDateFormat(PATRON_ISO, Locale.US);
            sdf.setTimeZone(TZ_PERU);
            return sdf.parse(iso);
        } catch (ParseException e) {
            return null;
        }
    }

    public static Date desdeFecha(String fecha) {
        if (fecha == null) return null;
        try {
            SimpleDateFormat sdf = new SimpleDateFormat(PATRON_FECHA, Locale.US);
            sdf.setTimeZone(TZ_PERU);
            return sdf.parse(fecha);
        } catch (ParseException e) {
            return null;
        }
    }

    // "Lunes, 27 de octubre de 2026"
    public static String fechaLarga(String fecha) {
        Date d = desdeFecha(fecha);
        if (d == null) return "";
        return capitalizar(new SimpleDateFormat("EEEE, d 'de' MMMM 'de' yyyy", ES).format(d));
    }

    // Fecha de hoy en el formato de la API (Perú - Chiclayo): "2026-11-10"
    public static String hoy() {
        SimpleDateFormat sdf = new SimpleDateFormat(PATRON_FECHA, Locale.US);
        sdf.setTimeZone(TZ_PERU);
        return sdf.format(new Date());
    }

    // "Lunes"
    public static String diaSemana(String fecha) {
        Date d = desdeFecha(fecha);
        return d == null ? "" : capitalizar(new SimpleDateFormat("EEEE", ES).format(d));
    }

    // "27/10/2026"
    public static String fechaCorta(String fecha) {
        Date d = desdeFecha(fecha);
        return d == null ? "" : new SimpleDateFormat("dd/MM/yyyy", ES).format(d);
    }

    // "30", "OCT", "2026" para el bloque de fecha de las tarjetas
    public static String dia(String fecha) {
        Date d = desdeFecha(fecha);
        return d == null ? "" : new SimpleDateFormat("dd", ES).format(d);
    }

    public static String mesCorto(String fecha) {
        Date d = desdeFecha(fecha);
        if (d == null) return "";
        return new SimpleDateFormat("MMM", ES).format(d).replace(".", "").toUpperCase(ES);
    }

    public static String anio(String fecha) {
        Date d = desdeFecha(fecha);
        return d == null ? "" : new SimpleDateFormat("yyyy", ES).format(d);
    }

    // "06:15" a partir de un ISO 8601
    public static String hora(String iso) {
        Date d = desdeIso(iso);
        return d == null ? "--:--" : new SimpleDateFormat("HH:mm", ES).format(d);
    }

    // "30/10/2026 - 06:15"
    public static String fechaHora(String iso) {
        Date d = desdeIso(iso);
        return d == null ? "" : new SimpleDateFormat("dd/MM/yyyy - HH:mm", ES).format(d);
    }

    // "Vie 06/11/2026"
    public static String diaYFecha(String fecha) {
        Date d = desdeFecha(fecha);
        if (d == null) return "";
        String dia = capitalizar(new SimpleDateFormat("EEE", ES).format(d)).replace(".", "");
        String f = new SimpleDateFormat("dd/MM/yyyy", ES).format(d);
        return dia + " " + f;
    }

    // "Noviembre 2026"
    public static String mesYAnio(String fecha) {
        Date d = desdeFecha(fecha);
        if (d == null) return "";
        return capitalizar(new SimpleDateFormat("MMMM yyyy", ES).format(d));
    }

    // "7 h 53 min" a partir de dos ISO 8601
    public static String duracionHorasMin(String isoInicio, String isoFin) {
        Date inicio = desdeIso(isoInicio);
        Date fin = desdeIso(isoFin);
        if (inicio == null || fin == null) return "--";
        long diffMs = fin.getTime() - inicio.getTime();
        if (diffMs < 0) diffMs = 0;
        long horas = diffMs / (1000 * 60 * 60);
        long mins = (diffMs % (1000 * 60 * 60)) / (1000 * 60);
        if (horas > 0) {
            return String.format(Locale.US, "%d h %02d min", horas, mins);
        } else {
            return String.format(Locale.US, "%d min", mins);
        }
    }

    // ["Lunes","Martes"] -> "Lun, Mar"
    public static String diasAbreviados(List<String> dias) {
        List<String> cortos = new ArrayList<>();
        for (String dia : dias) {
            cortos.add(dia.length() > 3 ? dia.substring(0, 3) : dia);
        }
        return String.join(", ", cortos);
    }

    // 754 s -> "00:12:34"
    public static String duracion(long segundos) {
        long s = Math.max(0, segundos);
        return String.format(Locale.US, "%02d:%02d:%02d", s / 3600, (s % 3600) / 60, s % 60);
    }

    private static String capitalizar(String texto) {
        return texto.isEmpty() ? texto : texto.substring(0, 1).toUpperCase(ES) + texto.substring(1);
    }
}
