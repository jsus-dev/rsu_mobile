package com.example.rsu_moviles.ui.ciudadano;

import android.os.Bundle;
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
import com.example.rsu_moviles.data.network.response.CiudadanoResponses;
import com.example.rsu_moviles.databinding.FragmentCalificarBinding;
import com.example.rsu_moviles.utils.FechaUtils;

// Avance 09 · 6. El ciudadano califica el servicio (1 a 5 estrellas y un comentario opcional)
public class CalificarFragment extends Fragment {

    private FragmentCalificarBinding binding;
    private CalificarViewModel viewModel;
    private DetalleDiaViewModel detalleViewModel;
    private int recorridoId;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentCalificarBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        recorridoId = requireArguments().getInt("recorridoId");
        viewModel = new ViewModelProvider(this).get(CalificarViewModel.class);
        detalleViewModel = new ViewModelProvider(this).get(DetalleDiaViewModel.class);

        binding.btnEnviar.setOnClickListener(v -> {
            String comentario = binding.etComentario.getText() != null ? binding.etComentario.getText().toString().trim() : "";
            viewModel.enviar(recorridoId, Math.round(binding.ratingEstrellas.getRating()), comentario);
        });

        detalleViewModel.getDia().observe(getViewLifecycleOwner(), this::mostrar);
        detalleViewModel.getError().observe(getViewLifecycleOwner(), this::mostrarError);

        viewModel.getEnviando().observe(getViewLifecycleOwner(), enviando -> {
            binding.btnEnviar.setEnabled(!enviando);
            binding.btnEnviar.setText(enviando ? R.string.enviando : R.string.btn_enviar_valoracion);
        });
        viewModel.getError().observe(getViewLifecycleOwner(), this::mostrarError);
        viewModel.getEnviado().observe(getViewLifecycleOwner(), mensaje -> {
            if (mensaje == null) return;
            Toast.makeText(requireContext(), R.string.gracias_valoracion, Toast.LENGTH_LONG).show();
            NavHostFragment.findNavController(this).navigateUp();
        });

        if (detalleViewModel.getDia().getValue() == null) {
            detalleViewModel.cargar(recorridoId);
        }
    }

    private void mostrar(CiudadanoResponses.Dia dia) {
        if (dia == null) return;
        binding.tvFecha.setText(getString(R.string.fecha_valor, FechaUtils.fechaCorta(dia.getFecha())));
        binding.tvTurno.setText(getString(R.string.turno_valor, EstadoDia.turno(requireContext(), dia.getTurno())));
        binding.tvVehiculo.setText(getString(R.string.vehiculo_valor, EstadoDia.vehiculo(requireContext(), dia.getVehiculo())));

        // Ya lo calificó antes: se muestra su calificación y no se puede volver a enviar
        CiudadanoResponses.Resena mia = dia.getMiResena();
        if (mia != null) {
            binding.ratingEstrellas.setRating(mia.getCalificacion());
            binding.ratingEstrellas.setIsIndicator(true);
            binding.etComentario.setText(mia.getComentario());
            binding.etComentario.setEnabled(false);
            binding.btnEnviar.setVisibility(View.GONE);
        }
    }

    private void mostrarError(@Nullable String mensaje) {
        binding.alerta.getRoot().setVisibility(mensaje != null ? View.VISIBLE : View.GONE);
        if (mensaje != null) binding.alerta.tvMensaje.setText(mensaje);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
