package com.example.rsu_moviles.ui.conductor;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.rsu_moviles.data.model.Programacion;
import com.example.rsu_moviles.data.network.response.ConductorResponses;
import com.example.rsu_moviles.data.repository.ConductorRepository;
import com.example.rsu_moviles.data.repository.RepositoryCallback;

import java.util.List;

public class ProgramacionesViewModel extends ViewModel {
    private final ConductorRepository repository = new ConductorRepository();

    private final MutableLiveData<Boolean> cargando = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>();
    private final MutableLiveData<List<Programacion>> programaciones = new MutableLiveData<>();

    public LiveData<Boolean> getCargando() { return cargando; }
    public LiveData<String> getError() { return error; }
    public LiveData<List<Programacion>> getProgramaciones() { return programaciones; }

    public ProgramacionesViewModel() {
        cargar();
    }

    public void cargar() {
        cargando.setValue(true);
        error.setValue(null);
        repository.programaciones(new RepositoryCallback<ConductorResponses.Programaciones>() {
            @Override
            public void onSuccess(ConductorResponses.Programaciones data) {
                cargando.setValue(false);
                programaciones.setValue(data.getProgramaciones());
            }

            @Override
            public void onError(String mensaje) {
                cargando.setValue(false);
                error.setValue(mensaje);
            }
        });
    }
}
