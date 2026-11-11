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
    private final MutableLiveData<ConductorResponses.ProgramacionHoy> datosHoy = new MutableLiveData<>();

    public LiveData<Boolean> getCargando() { return cargando; }
    public LiveData<String> getError() { return error; }
    public LiveData<List<Programacion>> getProgramaciones() { return programaciones; }
    public LiveData<ConductorResponses.ProgramacionHoy> getDatosHoy() { return datosHoy; }

    public void cargar() {
        cargando.setValue(true);
        error.setValue(null);

        // 1. Cargar la programación del día (con su recorrido y estado si existe)
        repository.programacionHoy(new RepositoryCallback<ConductorResponses.ProgramacionHoy>() {
            @Override
            public void onSuccess(ConductorResponses.ProgramacionHoy hoy) {
                datosHoy.setValue(hoy);
                cargarListaGeneral();
            }

            @Override
            public void onError(String mensaje) {
                // Si falla la consulta específica de hoy, intentamos cargar la lista de programaciones
                cargarListaGeneral();
            }
        });
    }

    private void cargarListaGeneral() {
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
