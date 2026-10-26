package com.example.rsu_moviles.ui.auth;

import android.os.Bundle;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.example.rsu_moviles.R;
import com.example.rsu_moviles.databinding.FragmentTipoAccesoBinding;
import com.example.rsu_moviles.databinding.ViewTarjetaOpcionBinding;
import com.google.android.material.appbar.MaterialToolbar;

public class TipoAccesoFragment extends Fragment {

    private FragmentTipoAccesoBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentTipoAccesoBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Lógica de la flecha "←", retroceder a la pantalla anterior
        binding.toolbarAuth.toolbar.setNavigationOnClickListener(v -> {
            Navigation.findNavController(view).navigateUp();
        });

        // Rellenar tarjetas
        configurarTarjeta(binding.cardTrabajador, R.drawable.ic_people,
                R.string.tipo_trabajador_titulo, R.string.tipo_trabajador_desc);
        configurarTarjeta(binding.cardCiudadano, R.drawable.ic_people,
                R.string.tipo_ciudadano_titulo, R.string.tipo_ciudadano_desc);

        binding.cardTrabajador.getRoot().setOnClickListener(v -> {
            // Lógica para redirigir al login como "trabajador"
        });

        binding.cardCiudadano.getRoot().setOnClickListener(v -> {
            // Lógica para redirigir al login como "ciudadano"
        });
    }

    private void configurarTarjeta(ViewTarjetaOpcionBinding tarjeta, @DrawableRes int icono, @StringRes int titulo, @StringRes int descripcion) {
        tarjeta.ivIcono.setImageResource(icono);
        tarjeta.tvTitulo.setText(titulo);
        tarjeta.tvDescripcion.setText(descripcion);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}