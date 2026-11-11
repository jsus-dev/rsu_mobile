package com.example.rsu_moviles.ui.conductor;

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
import com.example.rsu_moviles.ui.adapter.RecorridoAdapter;
import com.example.rsu_moviles.utils.FechaUtils;

// 8. Mis recorridos realizados y su estado
public class HistorialFragment extends Fragment {

    private FragmentHistorialBinding binding;
    private HistorialViewModel viewModel;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentHistorialBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(HistorialViewModel.class);

        RecorridoAdapter adapter = new RecorridoAdapter(r -> {
            Bundle args = new Bundle();
            args.putInt("recorridoId", r.getId());
            NavHostFragment.findNavController(this).navigate(R.id.action_historial_a_detalle, args);
        });
        binding.rvRecorridos.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvRecorridos.setAdapter(adapter);

        binding.swipe.setColorSchemeResources(R.color.primary);
        binding.swipe.setOnRefreshListener(viewModel::cargar);
        binding.vacio.btnReintentar.setOnClickListener(v -> viewModel.cargar());

        viewModel.getCargando().observe(getViewLifecycleOwner(), c -> binding.swipe.setRefreshing(c));

        viewModel.getRecorridos().observe(getViewLifecycleOwner(), lista -> {
            adapter.setItems(lista);
            boolean vacio = lista.isEmpty();
            binding.vacio.getRoot().setVisibility(vacio ? View.VISIBLE : View.GONE);
            binding.vacio.tvMensajeVacio.setText(R.string.sin_recorridos);
            binding.vacio.btnReintentar.setVisibility(View.GONE);

            if (!vacio) {
                String mesAnio = FechaUtils.mesYAnio(lista.get(0).getFecha());
                int count = lista.size();
                String resumen = getString(count == 1 ? R.string.recorrido_resumen_singular : R.string.recorridos_resumen, mesAnio, count);
                binding.tvResumenMes.setText(resumen);
                binding.tvResumenMes.setVisibility(View.VISIBLE);
            } else {
                binding.tvResumenMes.setVisibility(View.GONE);
            }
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
