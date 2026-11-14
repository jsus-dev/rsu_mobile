package com.example.rsu_moviles.data.repository;

import com.example.rsu_moviles.data.network.ApiCallback;
import com.example.rsu_moviles.data.network.ApiClient;
import com.example.rsu_moviles.data.network.ApiService;
import com.example.rsu_moviles.data.network.request.CiudadanoRequests;
import com.example.rsu_moviles.data.network.response.CiudadanoResponses;

// Único punto de acceso a los datos del ciudadano (API real de la web)
public class CiudadanoRepository {
    private final ApiService api = ApiClient.api();

    // Públicas: se usan también en el registro, sin sesión (un 401 no cierra nada)
    public void zonas(RepositoryCallback<CiudadanoResponses.Zonas> callback) {
        api.zonas().enqueue(new ApiCallback<>(callback, false));
    }

    public void ubicarZona(double latitud, double longitud, RepositoryCallback<CiudadanoResponses.UnaZona> callback) {
        api.ubicarZona(latitud, longitud).enqueue(new ApiCallback<>(callback, false));
    }

    public void cambiarZona(int zonaId, RepositoryCallback<CiudadanoResponses.UnCiudadano> callback) {
        api.cambiarZona(new CiudadanoRequests.CambiarZona(zonaId)).enqueue(new ApiCallback<>(callback));
    }

    // mes: "yyyy-MM"
    public void programaciones(String mes, RepositoryCallback<CiudadanoResponses.Programaciones> callback) {
        api.programacionesCiudadano(mes).enqueue(new ApiCallback<>(callback));
    }

    public void historial(RepositoryCallback<CiudadanoResponses.Recorridos> callback) {
        api.historialCiudadano().enqueue(new ApiCallback<>(callback));
    }

    public void detalle(int recorridoId, RepositoryCallback<CiudadanoResponses.UnDia> callback) {
        api.detalleCiudadano(recorridoId).enqueue(new ApiCallback<>(callback));
    }

    public void seguimiento(int recorridoId, int despuesDe, RepositoryCallback<CiudadanoResponses.Seguimiento> callback) {
        api.seguimiento(recorridoId, despuesDe).enqueue(new ApiCallback<>(callback));
    }

    public void calificar(int recorridoId, int estrellas, String comentario,
                          RepositoryCallback<CiudadanoResponses.Calificado> callback) {
        api.calificar(recorridoId, new CiudadanoRequests.Calificar(estrellas, comentario)).enqueue(new ApiCallback<>(callback));
    }

    public void logout(RepositoryCallback<CiudadanoResponses.Mensaje> callback) {
        api.logoutCiudadano().enqueue(new ApiCallback<>(callback, false));
    }
}
