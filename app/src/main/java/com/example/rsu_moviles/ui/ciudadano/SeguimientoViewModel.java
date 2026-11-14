package com.example.rsu_moviles.ui.ciudadano;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.rsu_moviles.data.network.response.CiudadanoResponses;
import com.example.rsu_moviles.data.repository.CiudadanoRepository;
import com.example.rsu_moviles.data.repository.RepositoryCallback;

import org.osmdroid.util.GeoPoint;

import java.util.ArrayList;
import java.util.List;

// Seguimiento del camión: primero el detalle (zona, vehículo y trayecto hasta ahora) y luego,
// cada pocos segundos, solo los puntos nuevos
public class SeguimientoViewModel extends ViewModel {
    private final CiudadanoRepository repository = new CiudadanoRepository();

    private final MutableLiveData<CiudadanoResponses.Dia> dia = new MutableLiveData<>();
    private final MutableLiveData<List<GeoPoint>> trayectoria = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<String> estado = new MutableLiveData<>();
    private final MutableLiveData<String> error = new MutableLiveData<>();
    private final MutableLiveData<Long> ultimaActualizacion = new MutableLiveData<>();

    private int recorridoId;
    private int ultimoPuntoId = 0;
    private String horaInicio;
    private boolean consultando = false;

    public LiveData<CiudadanoResponses.Dia> getDia() { return dia; }
    public LiveData<List<GeoPoint>> getTrayectoria() { return trayectoria; }
    public LiveData<String> getEstado() { return estado; }
    public LiveData<String> getError() { return error; }
    public LiveData<Long> getUltimaActualizacion() { return ultimaActualizacion; }
    public String getHoraInicio() { return horaInicio; }

    public void iniciar(int recorridoId) {
        if (this.recorridoId == recorridoId && dia.getValue() != null) return;
        this.recorridoId = recorridoId;
        consultando = true;

        repository.detalle(recorridoId, new RepositoryCallback<CiudadanoResponses.UnDia>() {
            @Override
            public void onSuccess(CiudadanoResponses.UnDia data) {
                consultando = false;
                CiudadanoResponses.Dia d = data.getRecorrido();
                horaInicio = d.getHoraInicio();
                agregarPuntos(d.getCoordenadas());
                dia.setValue(d);
                estado.setValue(d.getEstado());
                error.setValue(null);
                ultimaActualizacion.setValue(System.currentTimeMillis());
            }

            @Override
            public void onError(String mensaje) {
                consultando = false;
                error.setValue(mensaje);
            }
        });
    }

    // Lo llama la pantalla cada 5 segundos
    public void actualizar() {
        if (dia.getValue() == null) {
            if (!consultando && recorridoId != 0) {
                int id = recorridoId;
                recorridoId = 0;
                iniciar(id);
            }
            return;
        }
        if (consultando) return;
        consultando = true;

        repository.seguimiento(recorridoId, ultimoPuntoId, new RepositoryCallback<CiudadanoResponses.Seguimiento>() {
            @Override
            public void onSuccess(CiudadanoResponses.Seguimiento data) {
                consultando = false;
                if (data.getHoraInicio() != null) horaInicio = data.getHoraInicio();
                agregarPuntos(data.getCoordenadas());
                error.setValue(null);
                ultimaActualizacion.setValue(System.currentTimeMillis());
                if (!data.getEstado().equals(estado.getValue())) {
                    estado.setValue(data.getEstado());
                }
            }

            @Override
            public void onError(String mensaje) {
                consultando = false;
                error.setValue(mensaje);
            }
        });
    }

    private void agregarPuntos(List<CiudadanoResponses.PuntoGps> nuevos) {
        if (nuevos.isEmpty()) return;
        List<GeoPoint> puntos = new ArrayList<>(trayectoria.getValue());
        for (CiudadanoResponses.PuntoGps p : nuevos) {
            puntos.add(new GeoPoint(p.getLatitud(), p.getLongitud()));
            ultimoPuntoId = Math.max(ultimoPuntoId, p.getId());
        }
        trayectoria.setValue(puntos);
    }
}
