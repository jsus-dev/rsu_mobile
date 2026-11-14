package com.example.rsu_moviles.ui.ciudadano;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.rsu_moviles.data.network.response.CiudadanoResponses;
import com.example.rsu_moviles.data.repository.CiudadanoRepository;
import com.example.rsu_moviles.data.repository.RepositoryCallback;

import java.util.List;

public class SeleccionarZonaViewModel extends ViewModel {
    private final CiudadanoRepository repository = new CiudadanoRepository();

    private final MutableLiveData<List<CiudadanoResponses.Zona>> zonas = new MutableLiveData<>();
    private final MutableLiveData<CiudadanoResponses.Zona> seleccionada = new MutableLiveData<>();
    private final MutableLiveData<Boolean> ocupado = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>();
    private final MutableLiveData<CiudadanoResponses.Ciudadano> zonaGuardada = new MutableLiveData<>();

    public LiveData<List<CiudadanoResponses.Zona>> getZonas() { return zonas; }
    public LiveData<CiudadanoResponses.Zona> getSeleccionada() { return seleccionada; }
    public LiveData<Boolean> getOcupado() { return ocupado; }
    public LiveData<String> getError() { return error; }
    public LiveData<CiudadanoResponses.Ciudadano> getZonaGuardada() { return zonaGuardada; }

    public void cargarZonas(int zonaInicialId) {
        if (zonas.getValue() != null) return;
        ocupado.setValue(true);
        repository.zonas(new RepositoryCallback<CiudadanoResponses.Zonas>() {
            @Override
            public void onSuccess(CiudadanoResponses.Zonas data) {
                ocupado.setValue(false);
                zonas.setValue(data.getZonas());
                if (seleccionada.getValue() == null && zonaInicialId != 0) {
                    seleccionarPorId(zonaInicialId);
                }
            }

            @Override
            public void onError(String mensaje) {
                ocupado.setValue(false);
                error.setValue(mensaje);
            }
        });
    }

    public void seleccionar(CiudadanoResponses.Zona zona) {
        error.setValue(null);
        seleccionada.setValue(zona);
    }

    private void seleccionarPorId(int zonaId) {
        if (zonas.getValue() == null) return;
        for (CiudadanoResponses.Zona z : zonas.getValue()) {
            if (z.getId() == zonaId) {
                seleccionada.setValue(z);
                return;
            }
        }
    }

    public void avisar(String mensaje) {
        ocupado.setValue(false);
        error.setValue(mensaje);
    }

    public void empezarBusqueda() {
        error.setValue(null);
        ocupado.setValue(true);
    }

    // El servidor dice en qué zona cae la ubicación
    public void ubicar(double latitud, double longitud, String mensajeFuera) {
        ocupado.setValue(true);
        repository.ubicarZona(latitud, longitud, new RepositoryCallback<CiudadanoResponses.UnaZona>() {
            @Override
            public void onSuccess(CiudadanoResponses.UnaZona data) {
                ocupado.setValue(false);
                if (data.getZona() == null) {
                    error.setValue(mensajeFuera);
                    return;
                }
                seleccionarPorId(data.getZona().getId());
                if (seleccionada.getValue() == null || seleccionada.getValue().getId() != data.getZona().getId()) {
                    seleccionada.setValue(data.getZona());
                }
            }

            @Override
            public void onError(String mensaje) {
                ocupado.setValue(false);
                error.setValue(mensaje);
            }
        });
    }

    // Desde el perfil: guarda la nueva zona del ciudadano en el servidor
    public void guardarZona() {
        CiudadanoResponses.Zona zona = seleccionada.getValue();
        if (zona == null) return;
        ocupado.setValue(true);
        repository.cambiarZona(zona.getId(), new RepositoryCallback<CiudadanoResponses.UnCiudadano>() {
            @Override
            public void onSuccess(CiudadanoResponses.UnCiudadano data) {
                ocupado.setValue(false);
                zonaGuardada.setValue(data.getCiudadano());
            }

            @Override
            public void onError(String mensaje) {
                ocupado.setValue(false);
                error.setValue(mensaje);
            }
        });
    }
}
