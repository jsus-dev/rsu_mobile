package com.example.rsu_moviles.data.repository;

public interface RepositoryCallback<T> {
    void onSuccess(T data);
    void onError(String mensaje);
}
