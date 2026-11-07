package com.example.rsu_moviles.ui.conductor;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.example.rsu_moviles.R;
import com.example.rsu_moviles.data.local.SessionManager;
import com.example.rsu_moviles.data.model.Recorrido;
import com.example.rsu_moviles.databinding.FragmentFinalizarRecorridoBinding;
import com.example.rsu_moviles.service.RastreoEstado;
import com.example.rsu_moviles.service.RastreoRecorridoService;
import com.example.rsu_moviles.ui.components.DialogoConfirmacion;
import com.example.rsu_moviles.ui.components.FilaDato;
import com.example.rsu_moviles.utils.FechaUtils;

// 6 y 7. Finalizar recorrido con observación obligatoria y confirmación
public class FinalizarRecorridoFragment extends Fragment {

    private FragmentFinalizarRecorridoBinding binding;
    private FinalizarRecorridoViewModel viewModel;
    private int recorridoId;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentFinalizarRecorridoBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        recorridoId = requireArguments().getInt("recorridoId");
        viewModel = new ViewModelProvider(this).get(FinalizarRecorridoViewModel.class);

        binding.alerta.getRoot().setVisibility(View.GONE);
        binding.etObservacion.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                binding.tilObservacion.setError(null);
            }
            @Override public void afterTextChanged(Editable s) { }
        });

        binding.btnFinalizar.setOnClickListener(v -> {
            String observacion = textoObservacion();
            if (observacion.isEmpty()) {
                binding.tilObservacion.setError(getString(R.string.observacion_obligatoria));
                return;
            }
            DialogoConfirmacion.mostrar(requireContext(), R.string.finalizar_titulo, R.string.finalizar_mensaje,
                    true, () -> finalizar(observacion), null);
        });

        viewModel.getRecorrido().observe(getViewLifecycleOwner(), this::mostrar);

        viewModel.getFinalizando().observe(getViewLifecycleOwner(), finalizando -> {
            binding.btnFinalizar.setEnabled(!finalizando);
            binding.btnFinalizar.setText(finalizando ? R.string.finalizando : R.string.btn_finalizar_recorrido);
        });

        viewModel.getError().observe(getViewLifecycleOwner(), mensaje -> {
            binding.alerta.getRoot().setVisibility(mensaje != null ? View.VISIBLE : View.GONE);
            if (mensaje != null) binding.alerta.tvMensaje.setText(mensaje);
        });

        viewModel.getFinalizado().observe(getViewLifecycleOwner(), finalizado -> {
            if (Boolean.TRUE.equals(finalizado)) alFinalizar();
        });

        viewModel.cargarSiHaceFalta(recorridoId);
    }

    private String textoObservacion() {
        return binding.etObservacion.getText() != null ? binding.etObservacion.getText().toString().trim() : "";
    }

    private void mostrar(Recorrido r) {
        if (r == null) return;
        FilaDato.llenar(binding.filaZona, R.drawable.ic_ubicacion, R.string.label_zona, FilaDato.zona(r.getZona()));
        FilaDato.llenar(binding.filaVehiculo, R.drawable.ic_camion, R.string.label_vehiculo, FilaDato.vehiculo(requireContext(), r.getVehiculo()));
        FilaDato.llenar(binding.filaAyudantes, R.drawable.ic_grupo, R.string.label_ayudantes, FilaDato.ayudantes(requireContext(), r.getAyudantes()));
        FilaDato.llenar(binding.filaTurno, R.drawable.ic_reloj, R.string.label_turno, FilaDato.turno(requireContext(), r.getTurno()));
        FilaDato.llenar(binding.filaInicio, R.drawable.ic_calendario, R.string.label_fecha_hora_inicio, FechaUtils.fechaHora(r.getHoraInicio()));
    }

    private void finalizar(String observacion) {
        // Se deja de registrar ubicación; los puntos pendientes se envían antes de cerrar
        RastreoRecorridoService.detener(requireContext());
        viewModel.finalizar(recorridoId, observacion);
    }

    private void alFinalizar() {
        SessionManager.getInstance(requireContext()).limpiarRecorridoEnCurso();
        RastreoEstado.get().limpiar();
        Toast.makeText(requireContext(), R.string.recorrido_finalizado, Toast.LENGTH_LONG).show();

        // Se cierra el flujo del recorrido y se abre el historial
        NavHostFragment.findNavController(this).popBackStack(R.id.programacionHoyFragment, false);
        ((ConductorActivity) requireActivity()).irAPestana(R.id.historialFragment);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
