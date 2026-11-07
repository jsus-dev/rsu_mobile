package com.example.rsu_moviles.data.network;

import com.example.rsu_moviles.data.network.request.ConductorRequests;
import com.example.rsu_moviles.data.network.request.LoginRequest;
import com.example.rsu_moviles.data.network.response.ConductorResponses;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;

// Endpoints de la API (Laravel). Las rutas son relativas a ApiClient.BASE_URL
public interface ApiService {

    // ===== Sesión del conductor =====
    @POST("movil/login")
    Call<ConductorResponses.Login> login(@Body LoginRequest request);

    @GET("movil/yo")
    Call<ConductorResponses.Yo> yo();

    @POST("movil/logout")
    Call<ConductorResponses.Mensaje> logout();

    // ===== Programaciones =====
    @GET("movil/programaciones")
    Call<ConductorResponses.Programaciones> programaciones();

    @GET("movil/programacion-hoy")
    Call<ConductorResponses.ProgramacionHoy> programacionHoy();

    // ===== Recorridos =====
    @POST("movil/recorridos/iniciar")
    Call<ConductorResponses.UnRecorrido> iniciarRecorrido(@Body ConductorRequests.Iniciar request);

    @POST("movil/recorridos/{id}/coordenadas")
    Call<ConductorResponses.Mensaje> enviarCoordenadas(@Path("id") int recorridoId,
                                                       @Body ConductorRequests.Coordenadas request);

    @POST("movil/recorridos/{id}/finalizar")
    Call<ConductorResponses.UnRecorrido> finalizarRecorrido(@Path("id") int recorridoId,
                                                            @Body ConductorRequests.Finalizar request);

    @GET("movil/recorridos")
    Call<ConductorResponses.Recorridos> historial();

    @GET("movil/recorridos/{id}")
    Call<ConductorResponses.UnRecorrido> detalleRecorrido(@Path("id") int recorridoId);
}
