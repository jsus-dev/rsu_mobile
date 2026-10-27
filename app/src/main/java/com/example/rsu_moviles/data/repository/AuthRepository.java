package com.example.rsu_moviles.data.repository;

import android.os.Handler;
import android.os.Looper;

import com.example.rsu_moviles.data.mock.MockUsuarios;
import com.example.rsu_moviles.data.network.request.LoginRequest;
import com.example.rsu_moviles.data.network.response.LoginResponse;

public class AuthRepository {
    private static final long DEMORA_MOCK_MS = 800;
    private final Handler handler = new Handler(Looper.getMainLooper());

    public void login(LoginRequest request, RepositoryCallback<LoginResponse> callback) {
        // MOCK. Con la API real esto será: api.login(request).enqueue(...)
        handler.postDelayed(() -> {
            for (MockUsuarios.CuentaMock cuenta : MockUsuarios.CUENTAS) {
                boolean coincide = cuenta.email.equalsIgnoreCase(request.getEmail())
                        && cuenta.password.equals(request.getPassword());

                if (coincide) {
                    callback.onSuccess(new LoginResponse(
                            "mock-token-" + cuenta.usuario.getId(),
                            cuenta.rol,
                            cuenta.usuario));
                    return;
                }
            }
            callback.onError("Email o contraseña incorrectos");
        }, DEMORA_MOCK_MS);
    }
}
