package com.example.rsu_moviles.ui.auth;

import android.util.Patterns;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.rsu_moviles.data.network.request.LoginRequest;
import com.example.rsu_moviles.data.network.response.LoginResponse;
import com.example.rsu_moviles.data.repository.AuthRepository;
import com.example.rsu_moviles.data.repository.RepositoryCallback;

public class LoginViewModel extends ViewModel {

    private final AuthRepository repository = new AuthRepository();

    // MutableLiveData: solo el ViewModel puede cambiar el valor
    private final MutableLiveData<Boolean> cargando = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>();
    private final MutableLiveData<LoginResponse> loginExitoso = new MutableLiveData<>();

    // LiveData: el Fragment solo puede observar, no modificar
    public LiveData<Boolean> getCargando() { return cargando; }
    public LiveData<String> getError() { return error; }
    public LiveData<LoginResponse> getLoginExitoso() { return loginExitoso; }

    public void login(String email, String password, boolean esTrabajador) {
        error.setValue(null); // oculta el error del intento anterior

        // Validaciones locales: no tiene sentido llamar al servidor si faltan datos
        if (email.isEmpty() || password.isEmpty()) {
            error.setValue("Completa tu email y contraseña");
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            error.setValue("Ingresa un email válido");
            return;
        }

        cargando.setValue(true);

        RepositoryCallback<LoginResponse> alTerminar = new RepositoryCallback<LoginResponse>() {
            @Override
            public void onSuccess(LoginResponse data) {
                cargando.setValue(false);
                loginExitoso.setValue(data);
            }

            @Override
            public void onError(String mensaje) {
                cargando.setValue(false);
                error.setValue(mensaje);
            }
        };

        LoginRequest request = new LoginRequest(email, password);
        if (esTrabajador) {
            repository.loginTrabajador(request, alTerminar);   // API real
        } else {
            repository.login(request, alTerminar);             // mock
        }
    }
}