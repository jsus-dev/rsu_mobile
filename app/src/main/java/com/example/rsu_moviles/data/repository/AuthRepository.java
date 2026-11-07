package com.example.rsu_moviles.data.repository;

import android.os.Handler;
import android.os.Looper;

import com.example.rsu_moviles.data.mock.MockUsuarios;
import com.example.rsu_moviles.data.model.Usuario;
import com.example.rsu_moviles.data.network.ApiCallback;
import com.example.rsu_moviles.data.network.ApiClient;
import com.example.rsu_moviles.data.network.request.LoginRequest;
import com.example.rsu_moviles.data.network.response.ConductorResponses;
import com.example.rsu_moviles.data.network.request.RegistroRequest;
import com.example.rsu_moviles.data.network.response.LoginResponse;
import com.example.rsu_moviles.utils.Constantes;

public class AuthRepository {
    private static final long DEMORA_MOCK_MS = 800;
    private final Handler handler = new Handler(Looper.getMainLooper());

    // Trabajador municipal (conductor): API real de la web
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

    // Ciudadano: sigue con datos mock hasta que exista su API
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

    public void registrar(RegistroRequest request, RepositoryCallback<Usuario> callback) {
        // MOCK. Con la API real: api.registrar(request).enqueue(...)
        handler.postDelayed(() -> {
            // 36b: email duplicado
            for (MockUsuarios.CuentaMock cuenta : MockUsuarios.CUENTAS) {
                if (cuenta.email.equalsIgnoreCase(request.getEmail())) {
                    callback.onError("Este email ya está registrado");
                    return;
                }
            }

            // Se agrega a las cuentas de prueba para poder iniciar sesión con ella
            Usuario nuevo = new Usuario(MockUsuarios.CUENTAS.size() + 1,
                    request.getNombre(), request.getEmail());
            MockUsuarios.CUENTAS.add(new MockUsuarios.CuentaMock(
                    request.getEmail(), request.getPassword(), Constantes.ROL_CIUDADANO, nuevo));

            callback.onSuccess(nuevo);
        }, DEMORA_MOCK_MS);
    }
}
