package com.example.rsu_moviles.data.repository;

import com.example.rsu_moviles.data.network.ApiCallback;
import com.example.rsu_moviles.data.network.ApiClient;
import com.example.rsu_moviles.data.network.request.CiudadanoRequests;
import com.example.rsu_moviles.data.network.request.LoginRequest;
import com.example.rsu_moviles.data.network.response.CiudadanoResponses;
import com.example.rsu_moviles.data.network.response.ConductorResponses;
import com.example.rsu_moviles.data.network.response.LoginResponse;
import com.example.rsu_moviles.utils.Constantes;

// Inicio de sesión y registro con la API real de la web (conductor y ciudadano)
public class AuthRepository {

    // Trabajador municipal (conductor)
    public void loginTrabajador(LoginRequest request, RepositoryCallback<LoginResponse> callback) {
        ApiClient.api().login(request).enqueue(new ApiCallback<>(new RepositoryCallback<ConductorResponses.Login>() {
            @Override
            public void onSuccess(ConductorResponses.Login data) {
                callback.onSuccess(new LoginResponse(data.getToken(), Constantes.ROL_CONDUCTOR, data.getConductor()));
            }

            @Override
            public void onError(String mensaje) {
                callback.onError(mensaje);
            }
        }, false));
    }

    // Ciudadano
    public void login(LoginRequest request, RepositoryCallback<LoginResponse> callback) {
        ApiClient.api().loginCiudadano(request).enqueue(new ApiCallback<>(alSesionDeCiudadano(callback), false));
    }

    // El registro devuelve el token: el ciudadano entra directamente a la app
    public void registrar(CiudadanoRequests.Registro request, RepositoryCallback<LoginResponse> callback) {
        ApiClient.api().registrarCiudadano(request).enqueue(new ApiCallback<>(alSesionDeCiudadano(callback), false));
    }

    private RepositoryCallback<CiudadanoResponses.Sesion> alSesionDeCiudadano(RepositoryCallback<LoginResponse> callback) {
        return new RepositoryCallback<CiudadanoResponses.Sesion>() {
            @Override
            public void onSuccess(CiudadanoResponses.Sesion data) {
                callback.onSuccess(new LoginResponse(data.getToken(), Constantes.ROL_CIUDADANO, data.getCiudadano()));
            }

            @Override
            public void onError(String mensaje) {
                callback.onError(mensaje);
            }
        };
    }
}
