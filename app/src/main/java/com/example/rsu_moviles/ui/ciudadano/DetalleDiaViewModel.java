package com.example.rsu_moviles.ui.ciudadano;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.rsu_moviles.data.network.response.CiudadanoResponses;
import com.example.rsu_moviles.data.repository.CiudadanoRepository;
import com.example.rsu_moviles.data.repository.RepositoryCallback;

// Detalle de un día de recolección de la zona (lo usan el detalle y la pantalla de calificar)
public class DetalleDiaViewModel extends ViewModel {
    private final CiudadanoRepository repository = new CiudadanoRepository();

    private final MutableLiveData<Boolean> cargando = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>();
    private final MutableLiveData<CiudadanoResponses.Dia> dia = new MutableLiveData<>();

    public LiveData<Boolean> getCargando() { return cargando; }
    public LiveData<String> getError() { return error; }
    public LiveData<CiudadanoResponses.Dia> getDia() { return dia; }

    public void cargar(int recorridoId) {
        cargando.setValue(true);
        error.setValue(null);
        repository.detalle(recorridoId, new RepositoryCallback<CiudadanoResponses.UnDia>() {
            @Override
            public void onSuccess(CiudadanoResponses.UnDia data) {
                cargando.setValue(false);
                dia.setValue(data.getRecorrido());
            }

            @Override
            public void onError(String mensaje) {
                cargando.setValue(false);
                error.setValue(mensaje);
            }
        });
    }
}
