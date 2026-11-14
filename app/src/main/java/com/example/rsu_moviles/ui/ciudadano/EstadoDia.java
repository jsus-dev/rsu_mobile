package com.example.rsu_moviles.ui.ciudadano;

import android.content.Context;
import android.content.res.ColorStateList;
import android.widget.TextView;

import androidx.annotation.StringRes;
import androidx.core.content.ContextCompat;

import com.example.rsu_moviles.R;
import com.example.rsu_moviles.data.model.Programacion;
import com.example.rsu_moviles.data.network.response.CiudadanoResponses;
import com.example.rsu_moviles.utils.FechaUtils;

import java.util.Locale;

// Textos y colores comunes de la app del ciudadano (chip de estado, turno, vehículo...)
public final class EstadoDia {

    private EstadoDia() { }

    // Igual que pintar(), pero un día ya pasado que sigue pendiente se muestra como "No realizado"
    public static void pintar(TextView chip, String estado, String fecha) {
        boolean vencido = CiudadanoResponses.Dia.ESTADO_PENDIENTE.equals(estado)
                && fecha != null && fecha.compareTo(FechaUtils.hoy()) < 0;
        pintar(chip, vencido ? "no_realizado" : estado);
    }

    // Chip: Programado (verde), En curso (ámbar), Finalizado (verde con check), Cancelado / No realizado (gris)
    public static void pintar(TextView chip, String estado) {
        Context context = chip.getContext();
        @StringRes int texto;
        int fondo;
        int color;
        int icono;

        if (CiudadanoResponses.Dia.ESTADO_PENDIENTE.equals(estado)) {
            texto = R.string.estado_programado; fondo = R.drawable.bg_chip_exito; color = R.color.primary; icono = R.drawable.ic_calendario;
        } else if (CiudadanoResponses.Dia.ESTADO_EN_CURSO.equals(estado)) {
            texto = R.string.estado_en_curso; fondo = R.drawable.bg_chip_alerta; color = R.color.warning; icono = R.drawable.ic_reloj;
        } else if (CiudadanoResponses.Dia.ESTADO_COMPLETADO.equals(estado)) {
            texto = R.string.estado_finalizado; fondo = R.drawable.bg_chip_exito; color = R.color.primary; icono = R.drawable.ic_check_circulo;
        } else if ("cancelado".equals(estado)) {
            texto = R.string.estado_cancelado; fondo = R.drawable.bg_chip_neutro; color = R.color.muted; icono = R.drawable.ic_cancelar_circulo;
        } else {
            texto = R.string.estado_no_realizado; fondo = R.drawable.bg_chip_neutro; color = R.color.muted; icono = R.drawable.ic_cancelar_circulo;
        }

        chip.setText(texto);
        chip.setBackgroundResource(fondo);
        int c = ContextCompat.getColor(context, color);
        chip.setTextColor(c);
        chip.setCompoundDrawablesRelativeWithIntrinsicBounds(icono, 0, 0, 0);
        chip.setCompoundDrawableTintList(ColorStateList.valueOf(c));
    }

    // "Mañana (06:00 - 14:00)"
    public static String turno(Context context, Programacion.Turno turno) {
        if (turno == null) return "—";
        return context.getString(R.string.nombre_horas, turno.getNombre(), turno.getHoraInicio(), turno.getHoraFin());
    }

    // "Camión 01 (ABC-123)"
    public static String vehiculo(Context context, Programacion.Vehiculo vehiculo) {
        if (vehiculo == null) return "—";
        if (vehiculo.getPlaca() == null || vehiculo.getPlaca().isEmpty()) return vehiculo.getNombre();
        return context.getString(R.string.nombre_placa, vehiculo.getNombre(), vehiculo.getPlaca());
    }

    public static String zona(CiudadanoResponses.Zona zona) {
        return zona != null ? zona.getNombre() : "—";
    }

    // 4.5 -> "4.5"; 5.0 -> "5.0"
    public static String promedio(Double valor) {
        return valor == null ? "—" : String.format(Locale.US, "%.1f", valor);
    }
}
