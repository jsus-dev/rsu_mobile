package com.example.rsu_moviles.data.network;

import com.example.rsu_moviles.BuildConfig;
import com.example.rsu_moviles.RecolectaApp;
import com.example.rsu_moviles.data.local.SessionManager;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {
    // Debe terminar en "/"
    public static final String BASE_URL = "https://kiara.website/api/";

    private static Retrofit retrofit;
    private static ApiService apiService;

    private static OkHttpClient crearOkHttpClient() {
        // Solo en debug: el cuerpo incluye contraseñas y tokens, no debe quedar en el logcat de producción
        HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
        logging.setLevel(BuildConfig.DEBUG
                ? HttpLoggingInterceptor.Level.BODY
                : HttpLoggingInterceptor.Level.NONE);
        logging.redactHeader("Authorization");

        SessionManager session = SessionManager.getInstance(RecolectaApp.getContext());

        return new OkHttpClient.Builder()
                .addInterceptor(new AuthInterceptor(session))
                .addInterceptor(logging)
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build();
    }

    public static synchronized Retrofit getClient() {
        if (retrofit == null) {
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(crearOkHttpClient())
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit;
    }

    public static <T> T createService(Class<T> serviceClass) {
        return getClient().create(serviceClass);
    }

    // Instancia única de los endpoints
    public static synchronized ApiService api() {
        if (apiService == null) {
            apiService = createService(ApiService.class);
        }
        return apiService;
    }
}
