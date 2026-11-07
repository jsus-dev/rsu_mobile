package com.example.rsu_moviles.ui.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.rsu_moviles.R;
import com.example.rsu_moviles.data.model.Programacion;
import com.example.rsu_moviles.databinding.ItemProgramacionBinding;
import com.example.rsu_moviles.utils.FechaUtils;

import java.util.ArrayList;
import java.util.List;

public class ProgramacionAdapter extends RecyclerView.Adapter<ProgramacionAdapter.ViewHolder> {

    public interface AlTocar {
        void alTocar(Programacion programacion);
    }

    private final List<Programacion> items = new ArrayList<>();
    private final AlTocar alTocar;

    public ProgramacionAdapter(AlTocar alTocar) {
        this.alTocar = alTocar;
    }

    public void setItems(List<Programacion> nuevos) {
        items.clear();
        items.addAll(nuevos);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(ItemProgramacionBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Programacion p = items.get(position);
        ItemProgramacionBinding b = holder.binding;
        Context context = b.getRoot().getContext();

        b.tvDia.setText(FechaUtils.dia(p.getFecha()));
        b.tvMes.setText(FechaUtils.mesCorto(p.getFecha()));
        b.tvAnio.setText(FechaUtils.anio(p.getFecha()));
        b.tvZona.setText(p.getZona() != null ? p.getZona().getNombre() : "—");

        Programacion.Vehiculo v = p.getVehiculo();
        b.tvVehiculo.setText(v != null ? context.getString(R.string.vehiculo_con_placa, v.getNombre(), v.getPlaca()) : "—");

        Programacion.Turno t = p.getTurno();
        b.tvTurno.setText(t != null ? context.getString(R.string.turno_con_horas, t.getNombre(), t.getHoraInicio(), t.getHoraFin()) : "—");

        String diaSemana = FechaUtils.diaSemana(p.getFecha());
        b.tvDias.setText(p.esHoy() ? context.getString(R.string.programacion_hoy, diaSemana) : diaSemana);
        b.tvDias.setTextColor(context.getColor(p.esHoy() ? R.color.primary : R.color.muted));
        b.getRoot().setOnClickListener(view -> alTocar.alTocar(p));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ItemProgramacionBinding binding;

        ViewHolder(ItemProgramacionBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
