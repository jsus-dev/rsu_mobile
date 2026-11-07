package com.example.rsu_moviles.ui.conductor;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.rsu_moviles.data.model.Recorrido;
import com.example.rsu_moviles.data.network.response.ConductorResponses;
import com.example.rsu_moviles.data.repository.ConductorRepository;
import com.example.rsu_moviles.data.repository.RepositoryCallback;

public class ProgramacionHoyViewModel extends ViewModel {
    private final ConductorRepository repository = new ConductorRepository();

    private final MutableLiveData<Boolean> cargando = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> iniciando = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>();
    private final MutableLiveData<ConductorResponses.ProgramacionHoy> datos = new MutableLiveData<>();
    // Evento de una sola vez: el Fragment lo consume y lo vuelve a null
    private final MutableLiveData<Recorrido> recorridoIniciado = new MutableLiveData<>();

    public LiveData<Boolean> getCargando() { return cargando; }
    public LiveData<Boolean> getIniciando() { return iniciando; }
    public LiveData<String> getError() { return error; }
    public LiveData<ConductorResponses.ProgramacionHoy> getDatos() { return datos; }
    public LiveData<Recorrido> getRecorridoIniciado() { return recorridoIniciado; }

    public void cargar() {
        cargar(true);
    }

    private void cargar(boolean limpiarError) {
        cargando.setValue(true);
        if (limpiarError) error.setValue(null);
        repository.programacionHoy(new RepositoryCallback<ConductorResponses.ProgramacionHoy>() {
            @Override
            public void onSuccess(ConductorResponses.ProgramacionHoy data) {
                cargando.setValue(false);
                datos.setValue(data);
            }

            @Override
            public void onError(String mensaje) {
                cargando.setValue(false);
                error.setValue(mensaje);
            }
        });
    }

    public void iniciar(int programacionId) {
        if (Boolean.TRUE.equals(iniciando.getValue())) return;
        iniciando.setValue(true);
        error.setValue(null);
        repository.iniciarRecorrido(programacionId, new RepositoryCallback<ConductorResponses.UnRecorrido>() {
            @Override
            public void onSuccess(ConductorResponses.UnRecorrido data) {
                iniciando.setValue(false);
                recorridoIniciado.setValue(data.getRecorrido());
            }

            @Override
            public void onError(String mensaje) {
                iniciando.setValue(false);
                error.setValue(mensaje);
                cargar(false);   // la asistencia pudo cambiar: se refresca la pantalla
            }
        });
    }

    public void recorridoIniciadoConsumido() {
        recorridoIniciado.setValue(null);
    }
}
