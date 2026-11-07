package com.example.rsu_moviles.service;

import android.Manifest;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ServiceInfo;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;
import androidx.core.app.ServiceCompat;
import androidx.core.content.ContextCompat;

import com.example.rsu_moviles.R;
import com.example.rsu_moviles.data.local.SessionManager;
import com.example.rsu_moviles.data.model.Coordenada;
import com.example.rsu_moviles.data.network.response.ConductorResponses;
import com.example.rsu_moviles.data.repository.ConductorRepository;
import com.example.rsu_moviles.data.repository.RepositoryCallback;
import com.example.rsu_moviles.ui.conductor.ConductorActivity;
import com.example.rsu_moviles.utils.FechaUtils;

import java.util.Collections;
import java.util.List;

/**
 * Servicio en primer plano que registra la ubicación del camión cada 5 segundos mientras el
 * recorrido está en curso, aunque la pantalla esté apagada o la app en segundo plano.
 */
public class RastreoRecorridoService extends Service {
    public static final long INTERVALO_MS = 5000;
    private static final long LECTURA_VALIDA_MS = 60_000;
    private static final float DISTANCIA_MINIMA_M = 5f;   // por debajo se considera que no se movió

    private static final String ACCION_INICIAR = "rastreo.INICIAR";
    private static final String ACCION_DETENER = "rastreo.DETENER";
    private static final String EXTRA_RECORRIDO_ID = "recorrido_id";
    private static final String CANAL_ID = "rastreo_recorrido";
    private static final int NOTIFICACION_ID = 1001;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final ConductorRepository repository = new ConductorRepository();
    private LocationManager locationManager;
    private Location ultimaLectura;
    private int recorridoId;
    private boolean enviando;

    private final LocationListener listenerGps = location -> ultimaLectura = location;

    // Respaldo cuando el GPS tarda en fijar (bajo techo, al arrancar): solo se usa si no hay GPS reciente
    private final LocationListener listenerRed = location -> {
        boolean gpsReciente = ultimaLectura != null
                && LocationManager.GPS_PROVIDER.equals(ultimaLectura.getProvider())
                && System.currentTimeMillis() - ultimaLectura.getTime() < INTERVALO_MS * 3;
        if (!gpsReciente) {
            ultimaLectura = location;
        }
    };

    private final Runnable tick = new Runnable() {
        @Override
        public void run() {
            registrarPunto();
            enviarPendientes();
            handler.postDelayed(this, INTERVALO_MS);
        }
    };

    public static void iniciar(Context context, int recorridoId) {
        Intent intent = new Intent(context, RastreoRecorridoService.class)
                .setAction(ACCION_INICIAR)
                .putExtra(EXTRA_RECORRIDO_ID, recorridoId);
        ContextCompat.startForegroundService(context, intent);
    }

    public static void detener(Context context) {
        context.startService(new Intent(context, RastreoRecorridoService.class).setAction(ACCION_DETENER));
    }

    public static boolean tienePermisoUbicacion(Context context) {
        return ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
    }

    @Override
    public int onStartCommand(@Nullable Intent intent, int flags, int startId) {
        if (intent != null && ACCION_DETENER.equals(intent.getAction())) {
            detenerTodo();
            return START_NOT_STICKY;
        }

        int id = intent != null ? intent.getIntExtra(EXTRA_RECORRIDO_ID, 0) : 0;
        if (id == 0) {
            id = SessionManager.getInstance(this).getRecorridoEnCurso();
        }
        if (id == 0 || !tienePermisoUbicacion(this)) {
            stopSelf();
            return START_NOT_STICKY;
        }

        if (id != recorridoId) {
            recorridoId = id;
            SessionManager.getInstance(this).guardarRecorridoEnCurso(id);
            if (RastreoEstado.get().getRecorridoId() != id) {
                RastreoEstado.get().preparar(id, Collections.emptyList());
            }
        }

        ServiceCompat.startForeground(this, NOTIFICACION_ID, crearNotificacion(),
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q ? ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION : 0);

        empezarLecturas();
        handler.removeCallbacks(tick);
        handler.post(tick);
        RastreoEstado.get().setActivo(true);

        // Si Android mata el servicio, lo vuelve a crear con el mismo recorrido
        return START_REDELIVER_INTENT;
    }

    private void empezarLecturas() {
        if (locationManager == null) {
            locationManager = (LocationManager) getSystemService(LOCATION_SERVICE);
        }
        try {
            quitarLecturas();
            if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, INTERVALO_MS, 0f, listenerGps, Looper.getMainLooper());
                Location ultimaGps = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
                if (ultimaGps != null && ultimaLectura == null) {
                    ultimaLectura = ultimaGps;
                }
            }
            if (locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                locationManager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, INTERVALO_MS, 0f, listenerRed, Looper.getMainLooper());
            }
        } catch (SecurityException sinPermiso) {
            stopSelf();
        }
    }

    private void quitarLecturas() {
        if (locationManager != null) {
            locationManager.removeUpdates(listenerGps);
            locationManager.removeUpdates(listenerRed);
        }
    }

    private void registrarPunto() {
        // Una lectura de hace más de un minuto (p. ej. la última conocida al arrancar) no es la posición actual
        if (ultimaLectura == null || System.currentTimeMillis() - ultimaLectura.getTime() > LECTURA_VALIDA_MS) {
            return;
        }
        // Vehículo detenido: la misma posición no se vuelve a registrar; solo cuando se mueve.
        // Se usa un margen porque, aun quieto, el GPS varía unos metros entre lecturas.
        if (RastreoEstado.get().sinMovimiento(ultimaLectura.getLatitude(), ultimaLectura.getLongitude(), DISTANCIA_MINIMA_M)) {
            return;
        }
        RastreoEstado.get().agregar(new Coordenada(
                ultimaLectura.getLatitude(),
                ultimaLectura.getLongitude(),
                FechaUtils.ahoraIso()));
    }

    private void enviarPendientes() {
        if (enviando || recorridoId == 0) {
            return;
        }
        List<Coordenada> lote = RastreoEstado.get().tomarPendientes();
        if (lote.isEmpty()) {
            return;
        }
        enviando = true;
        repository.enviarCoordenadas(recorridoId, lote, new RepositoryCallback<ConductorResponses.Mensaje>() {
            @Override
            public void onSuccess(ConductorResponses.Mensaje data) {
                enviando = false;
            }

            @Override
            public void onError(String mensaje) {
                // Sin señal o error temporal: se reintenta en el siguiente ciclo
                RastreoEstado.get().devolver(lote);
                enviando = false;
            }
        });
    }

    private void detenerTodo() {
        handler.removeCallbacks(tick);
        if (locationManager != null) {
            quitarLecturas();
        }
        RastreoEstado.get().setActivo(false);
        recorridoId = 0;
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE);
        stopSelf();
    }

    private Notification crearNotificacion() {
        NotificationManager manager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && manager.getNotificationChannel(CANAL_ID) == null) {
            NotificationChannel canal = new NotificationChannel(CANAL_ID,
                    getString(R.string.rastreo_canal), NotificationManager.IMPORTANCE_LOW);
            manager.createNotificationChannel(canal);
        }

        PendingIntent abrirApp = PendingIntent.getActivity(this, 0,
                new Intent(this, ConductorActivity.class).setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);

        return new NotificationCompat.Builder(this, CANAL_ID)
                .setSmallIcon(R.drawable.ic_camion)
                .setContentTitle(getString(R.string.rastreo_notificacion_titulo))
                .setContentText(getString(R.string.rastreo_notificacion_texto))
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setContentIntent(abrirApp)
                .build();
    }

    @Override
    public void onDestroy() {
        handler.removeCallbacks(tick);
        if (locationManager != null) {
            quitarLecturas();
        }
        RastreoEstado.get().setActivo(false);
        super.onDestroy();
    }

    @Nullable
    @Override
    public IBinder onBind(@NonNull Intent intent) {
        return null;
    }
}
