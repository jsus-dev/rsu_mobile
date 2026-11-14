package com.example.rsu_moviles.ui.ciudadano;

import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.rsu_moviles.data.network.response.CiudadanoResponses;
import com.example.rsu_moviles.data.repository.CiudadanoRepository;
import com.example.rsu_moviles.data.repository.RepositoryCallback;

import java.util.List;

public class SeleccionarZonaViewModel extends ViewModel {
    private final CiudadanoRepository repository = new CiudadanoRepository();

    private final MutableLiveData<List<CiudadanoResponses.Zona>> zonas = new MutableLiveData<>();
    private final MutableLiveData<CiudadanoResponses.Zona> seleccionada = new MutableLiveData<>();
    // La ubicación del celular no cae en ninguna zona: no hay nada que seleccionar
    private final MutableLiveData<Boolean> fueraDeZona = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> ocupado = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>();
    private final MutableLiveData<CiudadanoResponses.Ciudadano> zonaGuardada = new MutableLiveData<>();

    public LiveData<List<CiudadanoResponses.Zona>> getZonas() { return zonas; }
    public LiveData<CiudadanoResponses.Zona> getSeleccionada() { return seleccionada; }
    public LiveData<Boolean> getFueraDeZona() { return fueraDeZona; }
    public LiveData<Boolean> getOcupado() { return ocupado; }
    public LiveData<String> getError() { return error; }
    public LiveData<CiudadanoResponses.Ciudadano> getZonaGuardada() { return zonaGuardada; }

    public void cargarZonas(int zonaInicialId) {
        if (zonas.getValue() != null) return;
        ocupado.setValue(true);
        repository.zonas(new RepositoryCallback<CiudadanoResponses.Zonas>() {
            @Override
            public void onSuccess(CiudadanoResponses.Zonas data) {
                ocupado.setValue(false);
                zonas.setValue(data.getZonas());
                if (seleccionada.getValue() == null && zonaInicialId != 0) {
                    seleccionada.setValue(buscarPorId(zonaInicialId));
                }
            }

            @Override
            public void onError(String mensaje) {
                ocupado.setValue(false);
                error.setValue(mensaje);
            }
        });
    }

    // El ciudadano tocó una zona en el mapa
    public void seleccionar(CiudadanoResponses.Zona zona) {
        fueraDeZona.setValue(false);
        seleccionada.setValue(zona);
    }

    public void avisar(String mensaje) {
        ocupado.setValue(false);
        error.setValue(mensaje);
    }

    public void empezarBusqueda() {
        ocupado.setValue(true);
    }

    public void errorMostrado() {
        error.setValue(null);
    }

    /**
     * Con la ubicación del celular elige la zona que la contiene. Si las zonas ya se cargaron se
     * busca aquí mismo con sus perímetros; si no, se le pregunta al servidor. Fuera de toda zona,
     * la selección anterior se quita: no se puede elegir una zona donde el ciudadano no está.
     */
    public void ubicar(double latitud, double longitud) {
        List<CiudadanoResponses.Zona> lista = zonas.getValue();
        if (lista != null) {
            ocupado.setValue(false);
            aplicarResultado(zonaQueContiene(lista, latitud, longitud));
            return;
        }

        ocupado.setValue(true);
        repository.ubicarZona(latitud, longitud, new RepositoryCallback<CiudadanoResponses.UnaZona>() {
            @Override
            public void onSuccess(CiudadanoResponses.UnaZona data) {
                ocupado.setValue(false);
                CiudadanoResponses.Zona zona = data.getZona();
                aplicarResultado(zona != null && buscarPorId(zona.getId()) != null ? buscarPorId(zona.getId()) : zona);
            }

            @Override
            public void onError(String mensaje) {
                // El servidor responde 404 cuando la ubicación no está en ninguna zona
                ocupado.setValue(false);
                aplicarResultado(null);
            }
        });
    }

    private void aplicarResultado(@Nullable CiudadanoResponses.Zona zona) {
        fueraDeZona.setValue(zona == null);
        seleccionada.setValue(zona);
    }

    @Nullable
    private CiudadanoResponses.Zona buscarPorId(int zonaId) {
        if (zonas.getValue() == null) return null;
        for (CiudadanoResponses.Zona z : zonas.getValue()) {
            if (z.getId() == zonaId) return z;
        }
        return null;
    }

    @Nullable
    private static CiudadanoResponses.Zona zonaQueContiene(List<CiudadanoResponses.Zona> lista, double lat, double lng) {
        for (CiudadanoResponses.Zona zona : lista) {
            if (contiene(zona.getPerimetro(), lat, lng)) return zona;
        }
        return null;
    }

    // Punto dentro de polígono (trazado de rayos sobre latitud/longitud: las zonas son pequeñas)
    private static boolean contiene(List<CiudadanoResponses.Punto> perimetro, double lat, double lng) {
        int n = perimetro.size();
        if (n < 3) return false;
        boolean dentro = false;
        for (int i = 0, j = n - 1; i < n; j = i++) {
            double yi = perimetro.get(i).getLatitud(), xi = perimetro.get(i).getLongitud();
            double yj = perimetro.get(j).getLatitud(), xj = perimetro.get(j).getLongitud();
            if ((yi > lat) != (yj > lat) && lng < (xj - xi) * (lat - yi) / (yj - yi) + xi) {
                dentro = !dentro;
            }
        }
        return dentro;
    }

    // Desde el perfil: guarda la nueva zona del ciudadano en el servidor
    public void guardarZona() {
        CiudadanoResponses.Zona zona = seleccionada.getValue();
        if (zona == null) return;
        ocupado.setValue(true);
        repository.cambiarZona(zona.getId(), new RepositoryCallback<CiudadanoResponses.UnCiudadano>() {
            @Override
            public void onSuccess(CiudadanoResponses.UnCiudadano data) {
                ocupado.setValue(false);
                zonaGuardada.setValue(data.getCiudadano());
            }

            @Override
            public void onError(String mensaje) {
                ocupado.setValue(false);
                error.setValue(mensaje);
            }
        });
    }
}
