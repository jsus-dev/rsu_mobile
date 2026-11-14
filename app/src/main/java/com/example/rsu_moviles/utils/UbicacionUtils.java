package com.example.rsu_moviles.utils;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

// Ubicación actual del celular, una sola vez (para encontrar la zona del ciudadano o mostrarlo en el mapa)
public final class UbicacionUtils {
    private static final long ESPERA_MAXIMA_MS = 15_000;
    // Solo se reutiliza una lectura de hace muy poco: el usuario pudo moverse desde la anterior
    private static final long LECTURA_RECIENTE_MS = 10_000;

    public interface AlObtener {
        // null si no se pudo obtener a tiempo (GPS apagado, sin señal)
        void alObtener(@Nullable Location ubicacion);
    }

    private UbicacionUtils() { }

    public static boolean tienePermiso(Context context) {
        return ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                || ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    public static boolean hayProveedorActivo(Context context) {
        LocationManager lm = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
        return lm != null && (lm.isProviderEnabled(LocationManager.GPS_PROVIDER)
                || lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER));
    }

    // Usa una lectura reciente si la hay; si no, espera la primera del GPS o de la red
    @SuppressLint("MissingPermission")
    public static void obtenerUna(Context context, AlObtener alObtener) {
        LocationManager lm = (LocationManager) context.getApplicationContext().getSystemService(Context.LOCATION_SERVICE);
        if (lm == null || !tienePermiso(context)) {
            alObtener.alObtener(null);
            return;
        }

        Location reciente = masReciente(lm);
        if (reciente != null && System.currentTimeMillis() - reciente.getTime() < LECTURA_RECIENTE_MS) {
            alObtener.alObtener(reciente);
            return;
        }

        Handler handler = new Handler(Looper.getMainLooper());
        boolean[] terminado = {false};

        LocationListener listener = new LocationListener() {
            @Override
            public void onLocationChanged(@NonNull Location ubicacion) {
                if (terminado[0]) return;
                terminado[0] = true;
                lm.removeUpdates(this);
                handler.removeCallbacksAndMessages(null);
                alObtener.alObtener(ubicacion);
            }

            // Necesarios en Android 9 y anteriores
            @Override public void onProviderEnabled(@NonNull String provider) { }
            @Override public void onProviderDisabled(@NonNull String provider) { }
            @Override public void onStatusChanged(String provider, int status, android.os.Bundle extras) { }
        };

        for (String proveedor : new String[]{LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER}) {
            if (lm.isProviderEnabled(proveedor)) {
                lm.requestLocationUpdates(proveedor, 1000L, 0f, listener, Looper.getMainLooper());
            }
        }

        // Si no llega a tiempo, se usa la última conocida (aunque sea antigua) o null
        handler.postDelayed(() -> {
            if (terminado[0]) return;
            terminado[0] = true;
            lm.removeUpdates(listener);
            alObtener.alObtener(masReciente(lm));
        }, ESPERA_MAXIMA_MS);
    }

    @SuppressLint("MissingPermission")
    @Nullable
    private static Location masReciente(LocationManager lm) {
        Location mejor = null;
        for (String proveedor : new String[]{LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER}) {
            try {
                Location l = lm.getLastKnownLocation(proveedor);
                if (l != null && (mejor == null || l.getTime() > mejor.getTime())) {
                    mejor = l;
                }
            } catch (IllegalArgumentException ignorado) {
                // Proveedor que no existe en este equipo
            }
        }
        return mejor;
    }
}
