package com.example.rsu_moviles.ui.auth;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.example.rsu_moviles.R;
import com.example.rsu_moviles.databinding.FragmentBienvenidaBinding;

public class BienvenidaFragment extends Fragment {

    private FragmentBienvenidaBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentBienvenidaBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.btnIniciarSesion.setOnClickListener(v -> {
            Navigation.findNavController(v)
                    .navigate(R.id.action_bienvenida_a_tipoAcceso);
        });

        binding.btnRegistrarme.setOnClickListener(v -> {
            Navigation.findNavController(v)
                    .navigate(R.id.action_bienvenida_a_registro);
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}