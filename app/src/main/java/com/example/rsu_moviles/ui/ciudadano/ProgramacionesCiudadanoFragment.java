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
import com.example.rsu_moviles.data.local.SessionManager;
import com.example.rsu_moviles.data.network.response.CiudadanoResponses;
import com.example.rsu_moviles.databinding.FragmentProgramacionesCiudadanoBinding;
import com.example.rsu_moviles.ui.adapter.DiaCiudadanoAdapter;
import com.example.rsu_moviles.ui.conductor.BotonRecargar;
import com.example.rsu_moviles.utils.FechaUtils;

// Avance 09 · 3. Días de recolección de la zona del ciudadano, mes por mes
public class ProgramacionesCiudadanoFragment extends Fragment {

    private FragmentProgramacionesCiudadanoBinding binding;
    private ProgramacionesCiudadanoViewModel viewModel;
    private CiudadanoResponses.Dia diaEnCurso;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentProgramacionesCiudadanoBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(ProgramacionesCiudadanoViewModel.class);

        DiaCiudadanoAdapter adapter = new DiaCiudadanoAdapter(false, dia -> abrir(R.id.action_programaciones_a_detalleDia, dia.getId()));
        binding.rvDias.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvDias.setAdapter(adapter);

        BotonRecargar.agregar(this, viewModel::cargar);
        binding.swipe.setColorSchemeResources(R.color.primary);
        binding.swipe.setOnRefreshListener(viewModel::cargar);
        binding.vacio.btnReintentar.setOnClickListener(v -> viewModel.cargar());
        binding.btnMesAnterior.setOnClickListener(v -> viewModel.moverMes(-1));
        binding.btnMesSiguiente.setOnClickListener(v -> viewModel.moverMes(1));
        binding.btnVerEnVivo.setOnClickListener(v -> {
            if (diaEnCurso != null) abrir(R.id.action_programaciones_a_seguimiento, diaEnCurso.getId());
        });

        mostrarZona(null);

        viewModel.getMes().observe(getViewLifecycleOwner(), mes ->
                binding.tvMes.setText(FechaUtils.mesYAnio(mes + "-01")));

        viewModel.getCargando().observe(getViewLifecycleOwner(), c -> binding.swipe.setRefreshing(c));

        viewModel.getDatos().observe(getViewLifecycleOwner(), datos -> {
            if (datos == null) return;
            mostrarZona(datos.getZona());
            adapter.setItems(datos.getProgramaciones());

            boolean vacio = datos.getProgramaciones().isEmpty();
            binding.vacio.getRoot().setVisibility(vacio ? View.VISIBLE : View.GONE);
            binding.vacio.tvMensajeVacio.setText(R.string.sin_programaciones_mes);
            binding.vacio.btnReintentar.setVisibility(View.GONE);

            // Aviso "el camión está recorriendo tu zona" con acceso directo al seguimiento
            diaEnCurso = null;
            for (CiudadanoResponses.Dia dia : datos.getProgramaciones()) {
                if (dia.estaEnCurso()) {
                    diaEnCurso = dia;
                    break;
                }
            }
            binding.cardEnVivo.setVisibility(diaEnCurso != null ? View.VISIBLE : View.GONE);
            if (diaEnCurso != null) {
                binding.tvEnVivo.setText(getString(R.string.en_vivo_subtitulo,
                        EstadoDia.vehiculo(requireContext(), diaEnCurso.getVehiculo()),
                        FechaUtils.hora(diaEnCurso.getHoraInicio())));
            }
        });

        viewModel.getError().observe(getViewLifecycleOwner(), mensaje -> {
            if (mensaje == null) return;
            adapter.setItems(new java.util.ArrayList<>());
            binding.cardEnVivo.setVisibility(View.GONE);
            binding.vacio.getRoot().setVisibility(View.VISIBLE);
            binding.vacio.tvMensajeVacio.setText(mensaje);
            binding.vacio.btnReintentar.setVisibility(View.VISIBLE);
        });
    }

    private void mostrarZona(@Nullable CiudadanoResponses.Zona zona) {
        String nombre = zona != null ? zona.getNombre() : null;
        if (nombre == null) {
            CiudadanoResponses.Ciudadano ciudadano = SessionManager.getInstance(requireContext()).getCiudadano();
            if (ciudadano != null && ciudadano.getZona() != null) nombre = ciudadano.getZona().getNombre();
        }
        binding.tvZona.setText(nombre != null ? getString(R.string.tu_zona, nombre) : getString(R.string.sin_zona));
    }

    private void abrir(int accion, int recorridoId) {
        Bundle args = new Bundle();
        args.putInt("recorridoId", recorridoId);
        NavHostFragment.findNavController(this).navigate(accion, args);
    }

    @Override
    public void onResume() {
        super.onResume();
        // Al volver (p. ej. después de cambiar de zona) se recarga el mes
        viewModel.cargar();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
