package com.example.rsu_moviles.data.network;

import androidx.annotation.NonNull;

import com.example.rsu_moviles.RecolectaApp;
import com.example.rsu_moviles.data.local.SessionManager;
import com.example.rsu_moviles.data.repository.RepositoryCallback;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.util.Map;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Traduce la respuesta de Retrofit a RepositoryCallback: éxito con el cuerpo, o error con el
 * mensaje que mandó Laravel ("mensaje", "message" o el primer error de validación).
 * Un 401 significa que el token ya no vale: se cierra la sesión y se avisa a la pantalla.
 */
public class ApiCallback<T> implements Callback<T> {
    private static final String ERROR_CONEXION = "No se pudo conectar con el servidor. Revisa tu conexión a internet.";
    private static final String ERROR_GENERICO = "Ocurrió un error inesperado. Inténtalo nuevamente.";
    private static final String SESION_EXPIRADA = "Tu sesión expiró. Vuelve a iniciar sesión.";

    private final RepositoryCallback<T> callback;
    private final boolean cerrarSesionSi401;

    public ApiCallback(RepositoryCallback<T> callback) {
        this(callback, true);
    }

    // El login usa false: ahí un 401 solo significa credenciales incorrectas
    public ApiCallback(RepositoryCallback<T> callback, boolean cerrarSesionSi401) {
        this.callback = callback;
        this.cerrarSesionSi401 = cerrarSesionSi401;
    }

    @Override
    public void onResponse(@NonNull Call<T> call, @NonNull Response<T> response) {
        if (response.isSuccessful() && response.body() != null) {
            callback.onSuccess(response.body());
            return;
        }

        if (response.code() == 401 && cerrarSesionSi401) {
            SessionManager.getInstance(RecolectaApp.getContext()).expirarSesion();
            callback.onError(SESION_EXPIRADA);
            return;
        }

        callback.onError(leerMensaje(response.errorBody()));
    }

    @Override
    public void onFailure(@NonNull Call<T> call, @NonNull Throwable t) {
        callback.onError(t instanceof IOException ? ERROR_CONEXION : ERROR_GENERICO);
    }

    static String leerMensaje(ResponseBody cuerpo) {
        if (cuerpo == null) {
            return ERROR_GENERICO;
        }
        try {
            JsonElement elemento = JsonParser.parseString(cuerpo.string());
            if (!elemento.isJsonObject()) {
                return ERROR_GENERICO;
            }
            JsonObject json = elemento.getAsJsonObject();

            // Errores de validación de Laravel (422): {"message": "...", "errors": {"campo": ["..."]}}
            if (json.has("errors") && json.get("errors").isJsonObject()) {
                for (Map.Entry<String, JsonElement> campo : json.getAsJsonObject("errors").entrySet()) {
                    if (campo.getValue().isJsonArray() && campo.getValue().getAsJsonArray().size() > 0) {
                        return campo.getValue().getAsJsonArray().get(0).getAsString();
                    }
                }
            }
            if (json.has("mensaje") && json.get("mensaje").isJsonPrimitive()) {
                return json.get("mensaje").getAsString();
            }
            if (json.has("message") && json.get("message").isJsonPrimitive()) {
                return json.get("message").getAsString();
            }
        } catch (Exception ignorado) {
            // Respuesta que no es JSON (p. ej. una página de error del servidor)
        }
        return ERROR_GENERICO;
    }
}
