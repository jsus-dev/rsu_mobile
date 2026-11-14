package com.example.rsu_moviles.ui.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewbinding.ViewBinding;

import com.example.rsu_moviles.R;
import com.example.rsu_moviles.data.network.response.CiudadanoResponses;
import com.example.rsu_moviles.databinding.ItemDiaCiudadanoBinding;
import com.example.rsu_moviles.databinding.ItemRecorridoCiudadanoBinding;
import com.example.rsu_moviles.ui.ciudadano.EstadoDia;
import com.example.rsu_moviles.utils.FechaUtils;

import java.util.ArrayList;
import java.util.List;

// Lista de la app del ciudadano: días de recolección (Inicio) o recorridos finalizados (Historial)
public class DiaCiudadanoAdapter extends RecyclerView.Adapter<DiaCiudadanoAdapter.ViewHolder> {

    public interface AlTocar {
        void alTocar(CiudadanoResponses.Dia dia);
    }

    private final List<CiudadanoResponses.Dia> items = new ArrayList<>();
    private final boolean modoHistorial;
    private final AlTocar alTocar;

    public DiaCiudadanoAdapter(boolean modoHistorial, AlTocar alTocar) {
        this.modoHistorial = modoHistorial;
        this.alTocar = alTocar;
    }

    public void setItems(List<CiudadanoResponses.Dia> nuevos) {
        items.clear();
        items.addAll(nuevos);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        return new ViewHolder(modoHistorial
                ? ItemRecorridoCiudadanoBinding.inflate(inflater, parent, false)
                : ItemDiaCiudadanoBinding.inflate(inflater, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CiudadanoResponses.Dia dia = items.get(position);
        Context context = holder.itemView.getContext();

        if (holder.binding instanceof ItemDiaCiudadanoBinding) {
            ItemDiaCiudadanoBinding b = (ItemDiaCiudadanoBinding) holder.binding;
            b.tvDia.setText(FechaUtils.dia(dia.getFecha()));
            b.tvMes.setText(FechaUtils.mesCorto(dia.getFecha()));
            b.tvAnio.setText(FechaUtils.anio(dia.getFecha()));
            b.tvFecha.setText(FechaUtils.diaSemana(dia.getFecha()) + ", " + FechaUtils.fechaCorta(dia.getFecha()));
            b.tvTurno.setText(context.getString(R.string.turno_corto, EstadoDia.turno(context, dia.getTurno())));
            b.tvVehiculo.setText(EstadoDia.vehiculo(context, dia.getVehiculo()));
            EstadoDia.pintar(b.tvEstado, dia.getEstado(), dia.getFecha());
        } else {
            ItemRecorridoCiudadanoBinding b = (ItemRecorridoCiudadanoBinding) holder.binding;
            b.tvFecha.setText(FechaUtils.fechaCorta(dia.getFecha()));
            b.tvZona.setText(context.getString(R.string.zona_valor, EstadoDia.zona(dia.getZona())));
            b.tvTurno.setText(context.getString(R.string.turno_corto,
                    dia.getTurno() != null ? dia.getTurno().getNombre() : "—"));
            b.tvCalificacion.setText(dia.getCalificacionPromedio() == null
                    ? context.getString(R.string.sin_calificaciones)
                    : "★ " + context.getString(R.string.calificacion_corta,
                    EstadoDia.promedio(dia.getCalificacionPromedio()), dia.getTotalCalificaciones()));
            EstadoDia.pintar(b.tvEstado, dia.getEstado(), dia.getFecha());
        }

        holder.itemView.setOnClickListener(v -> alTocar.alTocar(dia));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ViewBinding binding;

        ViewHolder(ViewBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
