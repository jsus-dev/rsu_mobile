package com.example.rsu_moviles.ui.components;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.provider.Settings;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.ColorRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.core.content.ContextCompat;

import com.example.rsu_moviles.R;
import com.google.android.material.snackbar.Snackbar;

// Avisos de la app con Snackbar (en lugar de Toast): verde si salió bien, rojo si hubo un error,
// oscuro si es información. Se muestran sobre la barra inferior cuando está visible.
public final class Aviso {

    public enum Tipo { EXITO, ERROR, INFO }

    // Mensaje que una pantalla deja para la siguiente actividad (p. ej. "Bienvenido" tras el registro)
    public static final String EXTRA_MENSAJE = "aviso_mensaje";
    public static final String EXTRA_TIPO = "aviso_tipo";

    private Aviso() { }

    public static void exito(Activity activity, CharSequence mensaje) { mostrar(activity, mensaje, Tipo.EXITO, null, null); }
    public static void exito(Activity activity, @StringRes int mensaje) { exito(activity, activity.getString(mensaje)); }

    public static void error(Activity activity, CharSequence mensaje) { mostrar(activity, mensaje, Tipo.ERROR, null, null); }
    public static void error(Activity activity, @StringRes int mensaje) { error(activity, activity.getString(mensaje)); }

    public static void info(Activity activity, CharSequence mensaje) { mostrar(activity, mensaje, Tipo.INFO, null, null); }
    public static void info(Activity activity, @StringRes int mensaje) { info(activity, activity.getString(mensaje)); }

    // Permiso denegado: el aviso trae un botón "Ajustes" que abre los permisos de la app
    public static void permisoDenegado(Activity activity, @StringRes int mensaje) {
        mostrar(activity, activity.getString(mensaje), Tipo.ERROR, activity.getString(R.string.btn_ajustes), v -> {
            Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.fromParts("package", activity.getPackageName(), null));
            activity.startActivity(intent);
        });
    }

    public static void mostrar(@NonNull Activity activity, CharSequence mensaje, Tipo tipo,
                               @Nullable CharSequence accion, @Nullable View.OnClickListener alTocarAccion) {
        View raiz = activity.findViewById(android.R.id.content);
        if (raiz == null || mensaje == null) return;

        Snackbar snackbar = Snackbar.make(raiz, mensaje, tipo == Tipo.ERROR ? 5000 : Snackbar.LENGTH_LONG);
        snackbar.setBackgroundTint(ContextCompat.getColor(activity, color(tipo)));
        snackbar.setTextColor(ContextCompat.getColor(activity, R.color.white));
        snackbar.setActionTextColor(ContextCompat.getColor(activity, R.color.white));

        TextView texto = snackbar.getView().findViewById(com.google.android.material.R.id.snackbar_text);
        if (texto != null) texto.setMaxLines(4);

        if (accion != null && alTocarAccion != null) {
            snackbar.setAction(accion, alTocarAccion);
        }

        // Que no tape la barra de navegación inferior
        View barraInferior = activity.findViewById(R.id.bottomNav);
        if (barraInferior != null && barraInferior.getVisibility() == View.VISIBLE) {
            snackbar.setAnchorView(barraInferior);
        }
        snackbar.show();
    }

    // Deja el aviso en el Intent de la próxima actividad
    public static Intent paraLaSiguiente(Intent intent, CharSequence mensaje, Tipo tipo) {
        return intent.putExtra(EXTRA_MENSAJE, mensaje.toString()).putExtra(EXTRA_TIPO, tipo.name());
    }

    // Muestra (una sola vez) el aviso que dejó la actividad anterior
    public static void mostrarPendiente(Activity activity) {
        Intent intent = activity.getIntent();
        String mensaje = intent != null ? intent.getStringExtra(EXTRA_MENSAJE) : null;
        if (mensaje == null) return;
        Tipo tipo = Tipo.valueOf(intent.getStringExtra(EXTRA_TIPO) != null ? intent.getStringExtra(EXTRA_TIPO) : Tipo.INFO.name());
        intent.removeExtra(EXTRA_MENSAJE);
        View raiz = activity.findViewById(android.R.id.content);
        if (raiz != null) raiz.post(() -> mostrar(activity, mensaje, tipo, null, null));
    }

    @ColorRes
    private static int color(Tipo tipo) {
        switch (tipo) {
            case EXITO: return R.color.primary;
            case ERROR: return R.color.danger;
            default: return R.color.dark;
        }
    }
}
