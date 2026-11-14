package com.example.rsu_moviles.ui.auth;

import android.util.Patterns;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.rsu_moviles.data.network.request.CiudadanoRequests;
import com.example.rsu_moviles.data.network.response.CiudadanoResponses;
import com.example.rsu_moviles.data.network.response.LoginResponse;
import com.example.rsu_moviles.data.repository.AuthRepository;
import com.example.rsu_moviles.data.repository.CiudadanoRepository;
import com.example.rsu_moviles.data.repository.RepositoryCallback;
import com.example.rsu_moviles.utils.Constantes;

import java.util.List;

// Avance 09 · 1. Registro del ciudadano: DNI, nombres, apellidos, correo, contraseña y zona
public class RegistroViewModel extends ViewModel {
    private final AuthRepository authRepository = new AuthRepository();
    private final CiudadanoRepository ciudadanoRepository = new CiudadanoRepository();

    private final MutableLiveData<Boolean> cargando = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>();
    private final MutableLiveData<List<CiudadanoResponses.Zona>> zonas = new MutableLiveData<>();
    private final MutableLiveData<CiudadanoResponses.Zona> zonaSeleccionada = new MutableLiveData<>();
    private final MutableLiveData<LoginResponse> registroExitoso = new MutableLiveData<>();

    public LiveData<Boolean> getCargando() { return cargando; }
    public LiveData<String> getError() { return error; }
    public LiveData<List<CiudadanoResponses.Zona>> getZonas() { return zonas; }
    public LiveData<CiudadanoResponses.Zona> getZonaSeleccionada() { return zonaSeleccionada; }
    public LiveData<LoginResponse> getRegistroExitoso() { return registroExitoso; }

    public RegistroViewModel() {
        cargarZonas();
    }

    public void cargarZonas() {
        ciudadanoRepository.zonas(new RepositoryCallback<CiudadanoResponses.Zonas>() {
            @Override
            public void onSuccess(CiudadanoResponses.Zonas data) {
                zonas.setValue(data.getZonas());
            }

            @Override
            public void onError(String mensaje) {
                error.setValue(mensaje);
            }
        });
    }

    public void seleccionarZona(CiudadanoResponses.Zona zona) {
        zonaSeleccionada.setValue(zona);
    }

    // La zona que devolvió "Seleccionar zona" (por id, buscándola en la lista ya cargada)
    public void seleccionarZonaPorId(int zonaId) {
        List<CiudadanoResponses.Zona> lista = zonas.getValue();
        if (lista == null) return;
        for (CiudadanoResponses.Zona z : lista) {
            if (z.getId() == zonaId) {
                zonaSeleccionada.setValue(z);
                return;
            }
        }
    }

    public void registrar(String dni, String nombres, String apellidos, String email,
                          String password, String confirmarPassword) {
        error.setValue(null);

        // Se muestra un solo error a la vez, en el orden del formulario
        if (dni.isEmpty() || nombres.isEmpty() || apellidos.isEmpty() || email.isEmpty()
                || password.isEmpty() || confirmarPassword.isEmpty()) {
            error.setValue("Completa todos los campos");
            return;
        }
        if (!dni.matches("\\d{8}")) {
            error.setValue("El DNI debe tener 8 dígitos");
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            error.setValue("Ingresa un correo válido");
            return;
        }
        if (password.length() < Constantes.PASSWORD_MIN) {
            error.setValue("La contraseña debe tener al menos " + Constantes.PASSWORD_MIN + " caracteres");
            return;
        }
        if (!password.equals(confirmarPassword)) {
            error.setValue("Las contraseñas no coinciden");
            return;
        }
        CiudadanoResponses.Zona zona = zonaSeleccionada.getValue();
        if (zona == null) {
            error.setValue("Selecciona tu zona");
            return;
        }

        cargando.setValue(true);
        CiudadanoRequests.Registro request = new CiudadanoRequests.Registro(dni, nombres, apellidos, email, password, zona.getId());

        authRepository.registrar(request, new RepositoryCallback<LoginResponse>() {
            @Override
            public void onSuccess(LoginResponse data) {
                cargando.setValue(false);
                registroExitoso.setValue(data);
            }

            @Override
            public void onError(String mensaje) {
                cargando.setValue(false);
                error.setValue(mensaje);
            }
        });
    }
}
