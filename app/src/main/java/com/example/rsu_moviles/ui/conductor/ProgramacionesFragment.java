package com.example.rsu_moviles.ui.conductor;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.rsu_moviles.R;
import com.example.rsu_moviles.data.local.SessionManager;
import com.example.rsu_moviles.data.model.Conductor;
import com.example.rsu_moviles.databinding.FragmentProgramacionesBinding;
import com.example.rsu_moviles.ui.adapter.ProgramacionAdapter;
import com.example.rsu_moviles.utils.FechaUtils;

// 2. Lista de programaciones del conductor, ordenadas por fecha
public class ProgramacionesFragment extends Fragment {

    private FragmentProgramacionesBinding binding;
    private ProgramacionesViewModel viewModel;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentProgramacionesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(ProgramacionesViewModel.class);

        Conductor conductor = SessionManager.getInstance(requireContext()).getConductor();
        if (conductor != null) {
            binding.tvConductor.setText(getString(R.string.conductor_nombre, conductor.getNombre()));
            binding.tvDni.setText(getString(R.string.conductor_dni, conductor.getDni()));
        }

        // La de hoy lleva a la pantalla donde se inicia el recorrido; las de otros días solo se informan
        ProgramacionAdapter adapter = new ProgramacionAdapter(p -> {
            if (p.esHoy()) {
                ((ConductorActivity) requireActivity()).irAPestana(R.id.programacionHoyFragment);
            } else {
                Toast.makeText(requireContext(),
                        getString(R.string.programacion_otro_dia, FechaUtils.fechaLarga(p.getFecha())),
                        Toast.LENGTH_SHORT).show();
            }
        });
        binding.rvProgramaciones.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvProgramaciones.setAdapter(adapter);

        binding.alerta.getRoot().setVisibility(View.GONE);
        binding.swipe.setColorSchemeResources(R.color.primary);
        binding.swipe.setOnRefreshListener(viewModel::cargar);
        binding.vacio.btnReintentar.setOnClickListener(v -> viewModel.cargar());
        BotonRecargar.agregar(this, viewModel::cargar);

        viewModel.getCargando().observe(getViewLifecycleOwner(), cargando -> binding.swipe.setRefreshing(cargando));

        viewModel.getProgramaciones().observe(getViewLifecycleOwner(), lista -> {
            adapter.setItems(lista);
            boolean vacia = lista.isEmpty();
            binding.vacio.getRoot().setVisibility(vacia ? View.VISIBLE : View.GONE);
            binding.vacio.tvMensajeVacio.setText(R.string.sin_programaciones);
            binding.vacio.btnReintentar.setVisibility(View.GONE);
        });

        viewModel.getError().observe(getViewLifecycleOwner(), mensaje -> {
            boolean hayError = mensaje != null;
            binding.alerta.getRoot().setVisibility(hayError ? View.VISIBLE : View.GONE);
            if (hayError) {
                binding.alerta.tvMensaje.setText(mensaje);
                binding.vacio.getRoot().setVisibility(View.VISIBLE);
                binding.vacio.tvMensajeVacio.setText("");
                binding.vacio.btnReintentar.setVisibility(View.VISIBLE);
            }
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        // Al volver a la pantalla se traen las programaciones nuevas creadas en la web
        viewModel.cargar();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
