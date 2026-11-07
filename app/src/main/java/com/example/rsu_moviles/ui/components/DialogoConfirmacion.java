package com.example.rsu_moviles.ui.components;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.appcompat.app.AlertDialog;

import com.example.rsu_moviles.databinding.DialogConfirmacionBinding;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

// Diálogo con check verde, título, mensaje y botones Aceptar / (opcional) Cancelar
public final class DialogoConfirmacion {

    private DialogoConfirmacion() { }

    public static void mostrar(Context context, @StringRes int titulo, @StringRes int mensaje,
                               boolean conCancelar, Runnable alAceptar, @Nullable Runnable alCancelar) {
        DialogConfirmacionBinding vista = DialogConfirmacionBinding.inflate(LayoutInflater.from(context));
        vista.tvTituloDialogo.setText(titulo);
        vista.tvMensajeDialogo.setText(mensaje);
        vista.btnCancelarDialogo.setVisibility(conCancelar ? View.VISIBLE : View.GONE);

        AlertDialog dialogo = new MaterialAlertDialogBuilder(context)
                .setView(vista.getRoot())
                .setCancelable(conCancelar)
                .create();

        vista.btnAceptarDialogo.setOnClickListener(v -> {
            dialogo.dismiss();
            alAceptar.run();
        });
        vista.btnCancelarDialogo.setOnClickListener(v -> {
            dialogo.dismiss();
            if (alCancelar != null) alCancelar.run();
        });
        dialogo.show();
    }
}
