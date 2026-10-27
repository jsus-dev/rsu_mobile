package com.example.rsu_moviles.data.repository;

import com.example.rsu_moviles.data.mock.MockDistrito;
import com.example.rsu_moviles.data.model.Distrito;

import java.util.List;

public class DistritoRepository {
    public void obtenerDistritos(RepositoryCallback<List<Distrito>> callback) {
        callback.onSuccess(MockDistrito.DISTRITOS);
    }
}
