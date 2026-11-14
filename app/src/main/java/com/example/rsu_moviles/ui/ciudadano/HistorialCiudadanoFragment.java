package com.example.rsu_moviles.ui.ciudadano;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.rsu_moviles.R;
import com.example.rsu_moviles.databinding.FragmentHistorialBinding;
import com.example.rsu_moviles.ui.adapter.DiaCiudadanoAdapter;
import com.example.rsu_moviles.ui.conductor.BotonRecargar;

// Avance 09 · 7. Recorridos ya finalizados en la zona del ciudadano, con su calificación promedio
public class HistorialCiudadanoFragment extends Fragment {

    private FragmentHistorialBinding binding;
    private HistorialCiudadanoViewModel viewModel;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentHistorialBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(HistorialCiudadanoViewModel.class);

        DiaCiudadanoAdapter adapter = new DiaCiudadanoAdapter(true, dia -> {
            Bundle args = new Bundle();
            args.putInt("recorridoId", dia.getId());
            NavHostFragment.findNavController(this).navigate(R.id.action_historialCiudadano_a_detalleDia, args);
        });
        binding.rvRecorridos.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvRecorridos.setAdapter(adapter);

        BotonRecargar.agregar(this, viewModel::cargar);
        binding.swipe.setColorSchemeResources(R.color.primary);
        binding.swipe.setOnRefreshListener(viewModel::cargar);
        binding.vacio.btnReintentar.setOnClickListener(v -> viewModel.cargar());

        viewModel.getCargando().observe(getViewLifecycleOwner(), c -> binding.swipe.setRefreshing(c));

        viewModel.getRecorridos().observe(getViewLifecycleOwner(), lista -> {
            adapter.setItems(lista);
            boolean vacio = lista.isEmpty();
            binding.vacio.getRoot().setVisibility(vacio ? View.VISIBLE : View.GONE);
            binding.vacio.tvMensajeVacio.setText(R.string.sin_recorridos_zona);
            binding.vacio.btnReintentar.setVisibility(View.GONE);
            binding.tvResumenMes.setVisibility(vacio ? View.GONE : View.VISIBLE);
            binding.tvResumenMes.setText(getString(R.string.historial_resumen, lista.size()));
        });

        viewModel.getError().observe(getViewLifecycleOwner(), mensaje -> {
            if (mensaje == null) return;
            binding.vacio.getRoot().setVisibility(View.VISIBLE);
            binding.vacio.tvMensajeVacio.setText(mensaje);
            binding.vacio.btnReintentar.setVisibility(View.VISIBLE);
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        viewModel.cargar();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
