package com.example.rsu_moviles.ui.adapter;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.rsu_moviles.R;
import com.example.rsu_moviles.data.model.Recorrido;
import com.example.rsu_moviles.databinding.ItemRecorridoBinding;
import com.example.rsu_moviles.utils.FechaUtils;

import java.util.ArrayList;
import java.util.List;

public class RecorridoAdapter extends RecyclerView.Adapter<RecorridoAdapter.ViewHolder> {

    public interface AlTocar {
        void alTocar(Recorrido recorrido);
    }

    private final List<Recorrido> items = new ArrayList<>();
    private final AlTocar alTocar;

    public RecorridoAdapter(AlTocar alTocar) {
        this.alTocar = alTocar;
    }

    public void setItems(List<Recorrido> nuevos) {
        items.clear();
        items.addAll(nuevos);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(ItemRecorridoBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Recorrido r = items.get(position);
        ItemRecorridoBinding b = holder.binding;

        b.tvFecha.setText(FechaUtils.diaYFecha(r.getFecha()));

        String horaInicio = FechaUtils.hora(r.getHoraInicio());
        String horaFin = FechaUtils.hora(r.getHoraFin());
        String duracion = FechaUtils.duracionHorasMin(r.getHoraInicio(), r.getHoraFin());
        b.tvHorasDuracion.setText(String.format("%s – %s · %s", horaInicio, horaFin, duracion));

        String zona = r.getZona() != null ? r.getZona().getNombre() : "—";
        String vehiculo = r.getVehiculo() != null ? r.getVehiculo().getNombre() : "—";
        b.tvZonaVehiculo.setText(String.format("%s · %s", zona, vehiculo));

        pintarEstado(b.tvEstado, r.getEstado());
        b.getRoot().setOnClickListener(v -> alTocar.alTocar(r));
    }

    public static void pintarEstado(TextView chip, String estado) {
        Context context = chip.getContext();
        int texto;
        int fondo;
        int color;
        int icono;
        if (Recorrido.ESTADO_COMPLETADO.equals(estado)) {
            texto = R.string.estado_completado; fondo = R.drawable.bg_chip_exito; color = R.color.primary; icono = R.drawable.ic_check_circulo;
        } else if (Recorrido.ESTADO_EN_CURSO.equals(estado)) {
            texto = R.string.estado_en_curso; fondo = R.drawable.bg_chip_alerta; color = R.color.warning; icono = R.drawable.ic_reloj;
        } else {
            texto = R.string.estado_cancelado; fondo = R.drawable.bg_chip_neutro; color = R.color.muted; icono = R.drawable.ic_cancelar_circulo;
        }
        chip.setText(texto);
        chip.setBackgroundResource(fondo);
        int c = ContextCompat.getColor(context, color);
        chip.setTextColor(c);
        chip.setCompoundDrawablesRelativeWithIntrinsicBounds(icono, 0, 0, 0);
        chip.setCompoundDrawableTintList(ColorStateList.valueOf(c));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ItemRecorridoBinding binding;

        ViewHolder(ItemRecorridoBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
