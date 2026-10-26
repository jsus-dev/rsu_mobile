package com.example.rsu_moviles.data.network;

import androidx.annotation.NonNull;

import com.example.rsu_moviles.data.local.SessionManager;

import java.io.IOException;

import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

public class AuthInterceptor implements Interceptor {
    private final SessionManager session;

    public AuthInterceptor(SessionManager session) {
        this.session = session;
    }


    @NonNull
    @Override
    public Response intercept(@NonNull Chain chain) throws IOException {
        // Petición original como la armó Retrofit
        Request original = chain.request();

        // Copia que le agregamos encabezados
        Request.Builder builder = original.newBuilder()
                .header("Accept", "application/json");

        // Si existe sesión, le agregamos el token
        String token = session.getToken();
        if (token != null) {
            builder.header("Authorization", "Bearer " + token);
        }

        // Dejamos que la petición siga su camino
        return chain.proceed(builder.build());
    }
}
