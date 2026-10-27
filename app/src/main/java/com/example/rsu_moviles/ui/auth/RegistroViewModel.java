package com.example.rsu_moviles.ui.auth;

import android.util.Patterns;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.rsu_moviles.data.model.Distrito;
import com.example.rsu_moviles.data.model.Usuario;
import com.example.rsu_moviles.data.network.request.RegistroRequest;
import com.example.rsu_moviles.data.repository.AuthRepository;
import com.example.rsu_moviles.data.repository.DistritoRepository;
import com.example.rsu_moviles.data.repository.RepositoryCallback;
import com.example.rsu_moviles.utils.Constantes;

import java.util.List;

public class RegistroViewModel extends ViewModel {
    private final AuthRepository authRepository = new AuthRepository();
    private final DistritoRepository distritoRepository = new DistritoRepository();

    private final MutableLiveData<Boolean> cargando = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>();
    private final MutableLiveData<List<Distrito>> distritos = new MutableLiveData<>();
    private final MutableLiveData<String> registroExitoso = new MutableLiveData<>(); // email registrado

    // Sobrevive a la rotación porque vive en el ViewModel
    private Distrito distritoSeleccionado;

    public LiveData<Boolean> getCargando() { return cargando; }
    public LiveData<String> getError() { return error; }
    public LiveData<List<Distrito>> getDistritos() { return distritos; }
    public LiveData<String> getRegistroExitoso() { return registroExitoso; }
    public Distrito getDistritoSeleccionado() { return distritoSeleccionado; }

    public RegistroViewModel() {
        cargarDistritos();
    }

    private void cargarDistritos() {
        distritoRepository.obtenerDistritos(new RepositoryCallback<List<Distrito>>() {
            @Override
            public void onSuccess(List<Distrito> data) {
                // Primero el seleccionado por defecto, luego avisar a la vista
                if (distritoSeleccionado == null && !data.isEmpty()) {
                    distritoSeleccionado = data.get(0);
                }
                distritos.setValue(data);
            }

            @Override
            public void onError(String mensaje) {
                error.setValue(mensaje);
            }
        });
    }

    public void seleccionarDistrito(Distrito distrito) {
        distritoSeleccionado = distrito;
    }

    public void registrar(String nombre, String email, String password,
                          String confirmarPassword, String direccion, boolean aceptaTerminos) {
        error.setValue(null);

        // 36b: se muestra un solo error a la vez, en este orden
        if (nombre.isEmpty() || email.isEmpty() || password.isEmpty() || confirmarPassword.isEmpty()) {
            error.setValue("Completa los campos obligatorios");
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            error.setValue("Ingresa un email válido");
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
        if (distritoSeleccionado == null) {
            error.setValue("Selecciona tu distrito");
            return;
        }
        if (!aceptaTerminos) {
            error.setValue("Debes aceptar los Términos y Condiciones");
            return;
        }

        cargando.setValue(true);

        RegistroRequest request = new RegistroRequest(
                nombre, email, password, confirmarPassword,
                direccion.isEmpty() ? null : direccion,   // opcional: null si está vacío
                distritoSeleccionado.getId());

        authRepository.registrar(request, new RepositoryCallback<Usuario>() {
            @Override
            public void onSuccess(Usuario data) {
                cargando.setValue(false);
                registroExitoso.setValue(data.getEmail());
            }

            @Override
            public void onError(String mensaje) {
                cargando.setValue(false);
                error.setValue(mensaje);
            }
        });
    }
}
