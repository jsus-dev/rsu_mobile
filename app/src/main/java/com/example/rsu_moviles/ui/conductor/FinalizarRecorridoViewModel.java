package com.example.rsu_moviles.ui.conductor;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.rsu_moviles.data.model.Coordenada;
import com.example.rsu_moviles.data.network.response.ConductorResponses;
import com.example.rsu_moviles.data.repository.RepositoryCallback;
import com.example.rsu_moviles.service.RastreoEstado;

import java.util.List;

public class FinalizarRecorridoViewModel extends RecorridoViewModel {
    private final MutableLiveData<Boolean> finalizando = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> finalizado = new MutableLiveData<>(false);

    public LiveData<Boolean> getFinalizando() { return finalizando; }
    public LiveData<Boolean> getFinalizado() { return finalizado; }

    // Primero se envían los puntos GPS que falten; luego se cierra el recorrido
    public void finalizar(int recorridoId, String observacion) {
        if (Boolean.TRUE.equals(finalizando.getValue())) return;
        finalizando.setValue(true);
        error.setValue(null);
        enviarPendientesYFinalizar(recorridoId, observacion);
    }

    private void enviarPendientesYFinalizar(int recorridoId, String observacion) {
        List<Coordenada> lote = RastreoEstado.get().tomarPendientes();
        if (lote.isEmpty()) {
            cerrar(recorridoId, observacion);
            return;
        }
        repository.enviarCoordenadas(recorridoId, lote, new RepositoryCallback<ConductorResponses.Mensaje>() {
            @Override
            public void onSuccess(ConductorResponses.Mensaje data) {
                enviarPendientesYFinalizar(recorridoId, observacion);
            }

            @Override
            public void onError(String mensaje) {
                // Sin conexión no se puede cerrar: los puntos se conservan para el siguiente intento
                RastreoEstado.get().devolver(lote);
                finalizando.setValue(false);
                error.setValue(mensaje);
            }
        });
    }

    private void cerrar(int recorridoId, String observacion) {
        repository.finalizarRecorrido(recorridoId, observacion, new RepositoryCallback<ConductorResponses.UnRecorrido>() {
            @Override
            public void onSuccess(ConductorResponses.UnRecorrido data) {
                finalizando.setValue(false);
                finalizado.setValue(true);
            }

            @Override
            public void onError(String mensaje) {
                finalizando.setValue(false);
                error.setValue(mensaje);
            }
        });
    }
}
