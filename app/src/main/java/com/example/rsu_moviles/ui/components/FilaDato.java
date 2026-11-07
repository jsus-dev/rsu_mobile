package com.example.rsu_moviles.ui.components;

import android.content.Context;

import androidx.annotation.DrawableRes;
import androidx.annotation.StringRes;

import com.example.rsu_moviles.R;
import com.example.rsu_moviles.data.model.Programacion;
import com.example.rsu_moviles.databinding.ViewFilaDatoBinding;

import java.util.ArrayList;
import java.util.List;

// Llena las filas reutilizables (view_fila_dato.xml) y arma los textos comunes
public final class FilaDato {

    private FilaDato() { }

    public static void llenar(ViewFilaDatoBinding fila, @DrawableRes int icono, @StringRes int etiqueta, String valor) {
        fila.ivIcono.setImageResource(icono);
        fila.tvEtiqueta.setText(etiqueta);
        fila.tvValor.setText(valor);
    }

    public static String zona(Programacion.Zona zona) {
        return zona != null ? zona.getNombre() : "—";
    }

    // "Camión 01 (ABC-123)"
    public static String vehiculo(Context context, Programacion.Vehiculo vehiculo) {
        if (vehiculo == null) return "—";
        return context.getString(R.string.nombre_placa, vehiculo.getNombre(), vehiculo.getPlaca());
    }

    // "Mañana (06:00 - 14:00)"
    public static String turno(Context context, Programacion.Turno turno) {
        if (turno == null) return "—";
        return context.getString(R.string.nombre_horas, turno.getNombre(), turno.getHoraInicio(), turno.getHoraFin());
    }

    // Un ayudante por línea, como en el diseño
    public static String ayudantes(Context context, List<Programacion.Persona> ayudantes) {
        if (ayudantes.isEmpty()) return context.getString(R.string.sin_ayudantes);
        List<String> nombres = new ArrayList<>();
        for (Programacion.Persona p : ayudantes) nombres.add(p.getNombre());
        return String.join("\n", nombres);
    }
}
