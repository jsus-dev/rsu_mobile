package com.example.rsu_moviles.ui.ciudadano;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.rsu_moviles.data.network.response.CiudadanoResponses;
import com.example.rsu_moviles.data.repository.CiudadanoRepository;
import com.example.rsu_moviles.data.repository.RepositoryCallback;

public class CalificarViewModel extends ViewModel {
    private final CiudadanoRepository repository = new CiudadanoRepository();

    private final MutableLiveData<Boolean> enviando = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>();
    private final MutableLiveData<String> enviado = new MutableLiveData<>();   // mensaje de éxito

    public LiveData<Boolean> getEnviando() { return enviando; }
    public LiveData<String> getError() { return error; }
    public LiveData<String> getEnviado() { return enviado; }

    public void enviar(int recorridoId, int estrellas, String comentario) {
        error.setValue(null);
        if (estrellas < 1 || estrellas > 5) {
            error.setValue("Selecciona de 1 a 5 estrellas");
            return;
        }

        enviando.setValue(true);
        repository.calificar(recorridoId, estrellas, comentario.isEmpty() ? null : comentario,
                new RepositoryCallback<CiudadanoResponses.Calificado>() {
                    @Override
                    public void onSuccess(CiudadanoResponses.Calificado data) {
                        enviando.setValue(false);
                        enviado.setValue(data.getMensaje());
                    }

                    @Override
                    public void onError(String mensaje) {
                        enviando.setValue(false);
                        error.setValue(mensaje);
                    }
                });
    }
}
