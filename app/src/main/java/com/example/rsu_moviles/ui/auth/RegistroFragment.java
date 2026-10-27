package com.example.rsu_moviles.ui.auth;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.example.rsu_moviles.R;
import com.example.rsu_moviles.data.model.Distrito;
import com.example.rsu_moviles.databinding.FragmentRegistroBinding;
import com.example.rsu_moviles.utils.Constantes;
import com.google.android.material.textfield.TextInputEditText;

public class RegistroFragment extends Fragment {

    private FragmentRegistroBinding binding;
    private RegistroViewModel viewModel;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentRegistroBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(RegistroViewModel.class);

        configurarEventos();
        observarViewModel();
    }

    private void configurarEventos() {
        binding.toolbarAuth.toolbar.setNavigationOnClickListener(v ->
                Navigation.findNavController(v).navigateUp());

        // El selector restaura su texto desde el ViewModel, no por su cuenta (ver nota abajo)
        binding.actvDistrito.setSaveEnabled(false);
        binding.actvDistrito.setOnItemClickListener((parent, v, position, id) ->
                viewModel.seleccionarDistrito((Distrito) parent.getItemAtPosition(position)));

        binding.btnCrearCuenta.setOnClickListener(v -> viewModel.registrar(
                texto(binding.etNombre, true),
                texto(binding.etEmail, true),
                texto(binding.etPassword, false),
                texto(binding.etConfirmarPassword, false),
                texto(binding.etDireccion, true),
                binding.cbTerminos.isChecked()));

        binding.tvIniciaSesion.setOnClickListener(v -> irALogin(null));
    }

    private void observarViewModel() {
        viewModel.getDistritos().observe(getViewLifecycleOwner(), distritos -> {
            ArrayAdapter<Distrito> adapter = new ArrayAdapter<>(
                    requireContext(), android.R.layout.simple_list_item_1, distritos);
            binding.actvDistrito.setAdapter(adapter);

            Distrito seleccionado = viewModel.getDistritoSeleccionado();
            if (seleccionado != null) {
                binding.actvDistrito.setText(seleccionado.getNombre(), false);
            }
        });

        viewModel.getCargando().observe(getViewLifecycleOwner(), cargando -> {
            binding.btnCrearCuenta.setEnabled(!cargando);
            binding.btnCrearCuenta.setText(cargando ? R.string.registro_creando : R.string.btn_crear_cuenta);
        });

        viewModel.getError().observe(getViewLifecycleOwner(), mensaje -> {
            if (mensaje == null) {
                binding.alertaRegistro.getRoot().setVisibility(View.GONE);
            } else {
                binding.alertaRegistro.tvMensaje.setText(mensaje);
                binding.alertaRegistro.getRoot().setVisibility(View.VISIBLE);
            }
        });

        viewModel.getRegistroExitoso().observe(getViewLifecycleOwner(), email -> {
            Toast.makeText(requireContext(), R.string.registro_exito, Toast.LENGTH_SHORT).show();
            irALogin(email);
        });
    }

    // Va al Login de ciudadano; si viene un email, el Login lo deja escrito
    private void irALogin(@Nullable String email) {
        Bundle args = new Bundle();
        args.putString(Constantes.ARG_TIPO_ACCESO, Constantes.TIPO_CIUDADANO);
        if (email != null) {
            args.putString(Constantes.ARG_EMAIL, email);
        }
        Navigation.findNavController(requireView())
                .navigate(R.id.action_registro_a_login, args);
    }

    private String texto(TextInputEditText campo, boolean recortar) {
        String valor = campo.getText() != null ? campo.getText().toString() : "";
        return recortar ? valor.trim() : valor;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}