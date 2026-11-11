package com.example.rsu_moviles.ui.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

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

        b.tvDia.setText(FechaUtils.dia(p.getFecha()));
        b.tvMes.setText(FechaUtils.mesCorto(p.getFecha()));
        b.tvZona.setText(p.getZona() != null ? p.getZona().getNombre() : "—");

        Programacion.Turno t = p.getTurno();
        if (t != null) {
            b.tvTurno.setText(String.format("%s · %s – %s", t.getNombre(), t.getHoraInicio(), t.getHoraFin()));
        } else {
            b.tvTurno.setText("—");
        }

        Programacion.Vehiculo v = p.getVehiculo();
        if (v != null) {
            b.tvVehiculo.setText(v.getPlaca() != null && !v.getPlaca().isEmpty()
                    ? String.format("%s · %s", v.getNombre(), v.getPlaca())
                    : v.getNombre());
        } else {
            b.tvVehiculo.setText("—");
        }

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
