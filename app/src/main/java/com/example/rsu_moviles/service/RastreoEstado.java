package com.example.rsu_moviles.service;

import android.location.Location;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.rsu_moviles.data.model.Coordenada;

import java.util.ArrayList;
import java.util.List;

/**
 * Estado compartido entre el servicio de rastreo y las pantallas:
 * - la trayectoria que se dibuja en el mapa,
 * - la última ubicación,
 * - los puntos que aún no llegan al servidor (si no hubo señal se reintentan después).
 *
 * Los pendientes se "toman" y se "devuelven" de forma atómica para que el servicio y la
 * pantalla de finalizar nunca envíen el mismo punto dos veces.
 */
public final class RastreoEstado {
    private static final int MAX_POR_ENVIO = 200;
    private static final int MAX_PENDIENTES = 5000;

    private static RastreoEstado instance;

    private final MutableLiveData<List<Coordenada>> trayectoria = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<Coordenada> ultimaUbicacion = new MutableLiveData<>();
    private final MutableLiveData<Boolean> activo = new MutableLiveData<>(false);
    private final List<Coordenada> pendientes = new ArrayList<>();
    private int recorridoId;
    private Coordenada ultimoRegistrado;   // para no repetir el punto si el vehículo no se movió

    private RastreoEstado() { }

    public static synchronized RastreoEstado get() {
        if (instance == null) {
            instance = new RastreoEstado();
        }
        return instance;
    }

    // Empieza (o retoma) el recorrido: los puntos previos vienen del servidor
    public synchronized void preparar(int recorridoId, List<Coordenada> puntosPrevios) {
        if (this.recorridoId != recorridoId) {
            pendientes.clear();
        }
        this.recorridoId = recorridoId;
        List<Coordenada> puntos = new ArrayList<>(puntosPrevios);
        puntos.addAll(pendientes);
        trayectoria.postValue(puntos);
        if (!puntos.isEmpty()) {
            ultimoRegistrado = puntos.get(puntos.size() - 1);
            ultimaUbicacion.postValue(ultimoRegistrado);
        }
    }

    // ¿El punto está a menos de "metros" del último registrado? (vehículo detenido)
    public synchronized boolean sinMovimiento(double latitud, double longitud, float metros) {
        if (ultimoRegistrado == null) return false;
        float[] distancia = new float[1];
        Location.distanceBetween(ultimoRegistrado.getLatitud(), ultimoRegistrado.getLongitud(), latitud, longitud, distancia);
        return distancia[0] < metros;
    }

    public synchronized void agregar(Coordenada punto) {
        ultimoRegistrado = punto;
        pendientes.add(punto);
        if (pendientes.size() > MAX_PENDIENTES) {
            pendientes.remove(0);
        }
        List<Coordenada> actual = trayectoria.getValue() != null
                ? new ArrayList<>(trayectoria.getValue()) : new ArrayList<>();
        actual.add(punto);
        trayectoria.postValue(actual);
        ultimaUbicacion.postValue(punto);
    }

    public synchronized List<Coordenada> tomarPendientes() {
        int cantidad = Math.min(MAX_POR_ENVIO, pendientes.size());
        List<Coordenada> lote = new ArrayList<>(pendientes.subList(0, cantidad));
        pendientes.subList(0, cantidad).clear();
        return lote;
    }

    // Si el envío falló, los puntos vuelven al inicio de la cola en su mismo orden
    public synchronized void devolver(List<Coordenada> lote) {
        pendientes.addAll(0, lote);
    }

    public synchronized int cantidadPendientes() { return pendientes.size(); }

    public synchronized int getRecorridoId() { return recorridoId; }

    void setActivo(boolean valor) { activo.postValue(valor); }

    public synchronized void limpiar() {
        pendientes.clear();
        recorridoId = 0;
        ultimoRegistrado = null;
        trayectoria.postValue(new ArrayList<>());
        ultimaUbicacion.postValue(null);
    }

    public LiveData<List<Coordenada>> getTrayectoria() { return trayectoria; }
    public LiveData<Coordenada> getUltimaUbicacion() { return ultimaUbicacion; }
    public LiveData<Boolean> getActivo() { return activo; }
}
