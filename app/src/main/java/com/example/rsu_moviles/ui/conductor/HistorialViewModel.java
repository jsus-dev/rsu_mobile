package com.example.rsu_moviles.ui.conductor;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.rsu_moviles.data.model.Recorrido;
import com.example.rsu_moviles.data.network.response.ConductorResponses;
import com.example.rsu_moviles.data.repository.ConductorRepository;
import com.example.rsu_moviles.data.repository.RepositoryCallback;

import java.util.List;

public class HistorialViewModel extends ViewModel {
    private final ConductorRepository repository = new ConductorRepository();

    private final MutableLiveData<Boolean> cargando = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>();
    private final MutableLiveData<List<Recorrido>> recorridos = new MutableLiveData<>();

    public LiveData<Boolean> getCargando() { return cargando; }
    public LiveData<String> getError() { return error; }
    public LiveData<List<Recorrido>> getRecorridos() { return recorridos; }

    public void cargar() {
        cargando.setValue(true);
        error.setValue(null);
        repository.historial(new RepositoryCallback<ConductorResponses.Recorridos>() {
            @Override
            public void onSuccess(ConductorResponses.Recorridos data) {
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
