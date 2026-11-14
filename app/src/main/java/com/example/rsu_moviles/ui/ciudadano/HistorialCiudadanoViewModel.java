package com.example.rsu_moviles.ui.ciudadano;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.rsu_moviles.data.network.response.CiudadanoResponses;
import com.example.rsu_moviles.data.repository.CiudadanoRepository;
import com.example.rsu_moviles.data.repository.RepositoryCallback;

import java.util.List;

public class HistorialCiudadanoViewModel extends ViewModel {
    private final CiudadanoRepository repository = new CiudadanoRepository();

    private final MutableLiveData<Boolean> cargando = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>();
    private final MutableLiveData<List<CiudadanoResponses.Dia>> recorridos = new MutableLiveData<>();

    public LiveData<Boolean> getCargando() { return cargando; }
    public LiveData<String> getError() { return error; }
    public LiveData<List<CiudadanoResponses.Dia>> getRecorridos() { return recorridos; }

    public void cargar() {
        cargando.setValue(true);
        error.setValue(null);
        repository.historial(new RepositoryCallback<CiudadanoResponses.Recorridos>() {
            @Override
            public void onSuccess(CiudadanoResponses.Recorridos data) {
                cargando.setValue(false);
                recorridos.setValue(data.getRecorridos());
            }

            @Override
            public void onError(String mensaje) {
                cargando.setValue(false);
                error.setValue(mensaje);
            }
        });
    }
}
