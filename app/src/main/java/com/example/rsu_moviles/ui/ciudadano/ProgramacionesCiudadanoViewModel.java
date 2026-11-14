package com.example.rsu_moviles.ui.ciudadano;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.rsu_moviles.data.network.response.CiudadanoResponses;
import com.example.rsu_moviles.data.repository.CiudadanoRepository;
import com.example.rsu_moviles.data.repository.RepositoryCallback;
import com.example.rsu_moviles.utils.FechaUtils;

import java.util.Locale;

public class ProgramacionesCiudadanoViewModel extends ViewModel {
    private final CiudadanoRepository repository = new CiudadanoRepository();

    private final MutableLiveData<Boolean> cargando = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>();
    private final MutableLiveData<CiudadanoResponses.Programaciones> datos = new MutableLiveData<>();
    private final MutableLiveData<String> mes = new MutableLiveData<>();   // yyyy-MM

    // Evita que una respuesta lenta de otro mes pise la del mes elegido
    private int peticionActual = 0;

    public ProgramacionesCiudadanoViewModel() {
        mes.setValue(FechaUtils.hoy().substring(0, 7));
    }

    public LiveData<Boolean> getCargando() { return cargando; }
    public LiveData<String> getError() { return error; }
    public LiveData<CiudadanoResponses.Programaciones> getDatos() { return datos; }
    public LiveData<String> getMes() { return mes; }

    public void moverMes(int delta) {
        String actual = mes.getValue();
        int anio = Integer.parseInt(actual.substring(0, 4));
        int numero = Integer.parseInt(actual.substring(5, 7)) + delta;
        while (numero < 1) { numero += 12; anio--; }
        while (numero > 12) { numero -= 12; anio++; }
        mes.setValue(String.format(Locale.US, "%04d-%02d", anio, numero));
        cargar();
    }

    public void cargar() {
        int peticion = ++peticionActual;
        cargando.setValue(true);
        error.setValue(null);
        repository.programaciones(mes.getValue(), new RepositoryCallback<CiudadanoResponses.Programaciones>() {
            @Override
            public void onSuccess(CiudadanoResponses.Programaciones data) {
                if (peticion != peticionActual) return;
                cargando.setValue(false);
                datos.setValue(data);
            }

            @Override
            public void onError(String mensaje) {
                if (peticion != peticionActual) return;
                cargando.setValue(false);
                error.setValue(mensaje);
            }
        });
    }
}
