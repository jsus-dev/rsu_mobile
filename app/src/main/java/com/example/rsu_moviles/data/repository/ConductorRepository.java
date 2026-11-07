package com.example.rsu_moviles.data.repository;

import com.example.rsu_moviles.data.model.Coordenada;
import com.example.rsu_moviles.data.network.ApiCallback;
import com.example.rsu_moviles.data.network.ApiClient;
import com.example.rsu_moviles.data.network.ApiService;
import com.example.rsu_moviles.data.network.request.ConductorRequests;
import com.example.rsu_moviles.data.network.response.ConductorResponses;

import java.util.List;

// Único punto de acceso a los datos del conductor (API real de la web)
public class ConductorRepository {
    private final ApiService api = ApiClient.api();

    public void programaciones(RepositoryCallback<ConductorResponses.Programaciones> callback) {
        api.programaciones().enqueue(new ApiCallback<>(callback));
    }

    public void programacionHoy(RepositoryCallback<ConductorResponses.ProgramacionHoy> callback) {
        api.programacionHoy().enqueue(new ApiCallback<>(callback));
    }

    public void iniciarRecorrido(int programacionId, RepositoryCallback<ConductorResponses.UnRecorrido> callback) {
        api.iniciarRecorrido(new ConductorRequests.Iniciar(programacionId)).enqueue(new ApiCallback<>(callback));
    }

    public void enviarCoordenadas(int recorridoId, List<Coordenada> puntos,
                                  RepositoryCallback<ConductorResponses.Mensaje> callback) {
        api.enviarCoordenadas(recorridoId, new ConductorRequests.Coordenadas(puntos)).enqueue(new ApiCallback<>(callback));
    }

    public void finalizarRecorrido(int recorridoId, String observacion,
                                   RepositoryCallback<ConductorResponses.UnRecorrido> callback) {
        api.finalizarRecorrido(recorridoId, new ConductorRequests.Finalizar(observacion)).enqueue(new ApiCallback<>(callback));
    }

    public void historial(RepositoryCallback<ConductorResponses.Recorridos> callback) {
        api.historial().enqueue(new ApiCallback<>(callback));
    }

    public void detalleRecorrido(int recorridoId, RepositoryCallback<ConductorResponses.UnRecorrido> callback) {
        api.detalleRecorrido(recorridoId).enqueue(new ApiCallback<>(callback));
    }

    public void logout(RepositoryCallback<ConductorResponses.Mensaje> callback) {
        api.logout().enqueue(new ApiCallback<>(callback, false));
    }
}
