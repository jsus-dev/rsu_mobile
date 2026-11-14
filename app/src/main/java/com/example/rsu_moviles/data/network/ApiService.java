package com.example.rsu_moviles.data.network;

import com.example.rsu_moviles.data.network.request.CiudadanoRequests;
import com.example.rsu_moviles.data.network.request.ConductorRequests;
import com.example.rsu_moviles.data.network.request.LoginRequest;
import com.example.rsu_moviles.data.network.response.CiudadanoResponses;
import com.example.rsu_moviles.data.network.response.ConductorResponses;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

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

    // ===== Ciudadano: cuenta =====
    @POST("movil/ciudadano/registro")
    Call<CiudadanoResponses.Sesion> registrarCiudadano(@Body CiudadanoRequests.Registro request);

    @POST("movil/ciudadano/login")
    Call<CiudadanoResponses.Sesion> loginCiudadano(@Body LoginRequest request);

    @GET("movil/ciudadano/yo")
    Call<CiudadanoResponses.UnCiudadano> yoCiudadano();

    @PUT("movil/ciudadano/zona")
    Call<CiudadanoResponses.UnCiudadano> cambiarZona(@Body CiudadanoRequests.CambiarZona request);

    @POST("movil/ciudadano/logout")
    Call<CiudadanoResponses.Mensaje> logoutCiudadano();

    // ===== Ciudadano: zonas =====
    @GET("movil/ciudadano/zonas")
    Call<CiudadanoResponses.Zonas> zonas();

    @GET("movil/ciudadano/zonas/ubicar")
    Call<CiudadanoResponses.UnaZona> ubicarZona(@Query("latitud") double latitud, @Query("longitud") double longitud);

    // ===== Ciudadano: días de recolección y recorridos de su zona =====
    @GET("movil/ciudadano/programaciones")
    Call<CiudadanoResponses.Programaciones> programacionesCiudadano(@Query("mes") String mes);

    @GET("movil/ciudadano/recorridos")
    Call<CiudadanoResponses.Recorridos> historialCiudadano();

    @GET("movil/ciudadano/recorridos/{id}")
    Call<CiudadanoResponses.UnDia> detalleCiudadano(@Path("id") int recorridoId);

    @GET("movil/ciudadano/recorridos/{id}/seguimiento")
    Call<CiudadanoResponses.Seguimiento> seguimiento(@Path("id") int recorridoId, @Query("despues_de") int despuesDe);

    @POST("movil/ciudadano/recorridos/{id}/calificar")
    Call<CiudadanoResponses.Calificado> calificar(@Path("id") int recorridoId, @Body CiudadanoRequests.Calificar request);
}
