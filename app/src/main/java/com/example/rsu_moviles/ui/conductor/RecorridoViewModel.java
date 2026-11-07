package com.example.rsu_moviles.ui.conductor;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.rsu_moviles.data.model.Recorrido;
import com.example.rsu_moviles.data.network.response.ConductorResponses;
import com.example.rsu_moviles.data.repository.ConductorRepository;
import com.example.rsu_moviles.data.repository.RepositoryCallback;

// Carga el detalle de un recorrido (lo usan "en curso", "finalizar" y "detalle")
public class RecorridoViewModel extends ViewModel {
    protected final ConductorRepository repository = new ConductorRepository();

    protected final MutableLiveData<Boolean> cargando = new MutableLiveData<>(false);
    protected final MutableLiveData<String> error = new MutableLiveData<>();
    protected final MutableLiveData<Recorrido> recorrido = new MutableLiveData<>();
    private int cargadoId;

    public LiveData<Boolean> getCargando() { return cargando; }
    public LiveData<String> getError() { return error; }
    public LiveData<Recorrido> getRecorrido() { return recorrido; }

    // Solo pide al servidor la primera vez (sobrevive a la rotación)
    public void cargarSiHaceFalta(int recorridoId) {
        if (cargadoId == recorridoId && recorrido.getValue() != null) return;
        cargar(recorridoId);
    }

    public void cargar(int recorridoId) {
        cargadoId = recorridoId;
        cargando.setValue(true);
        error.setValue(null);
        repository.detalleRecorrido(recorridoId, new RepositoryCallback<ConductorResponses.UnRecorrido>() {
            @Override
            public void onSuccess(ConductorResponses.UnRecorrido data) {
                cargando.setValue(false);
                recorrido.setValue(data.getRecorrido());
            }

            @Override
            public void onError(String mensaje) {
                cargando.setValue(false);
                error.setValue(mensaje);
            }
        });
    }
}
