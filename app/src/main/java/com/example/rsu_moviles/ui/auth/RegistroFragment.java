package com.example.rsu_moviles.ui.auth;

import android.content.Intent;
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
import com.example.rsu_moviles.data.local.SessionManager;
import com.example.rsu_moviles.data.network.response.CiudadanoResponses;
import com.example.rsu_moviles.databinding.FragmentRegistroBinding;
import com.example.rsu_moviles.ui.ciudadano.CiudadanoActivity;
import com.example.rsu_moviles.utils.Constantes;
import com.google.android.material.textfield.TextInputEditText;

// Avance 09 · 1. Registro de ciudadano (con la API real). Al terminar entra directo a la app.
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

        // La zona elegida en el mapa vuelve aquí
        getParentFragmentManager().setFragmentResultListener(Constantes.RESULTADO_ZONA, getViewLifecycleOwner(),
                (clave, resultado) -> viewModel.seleccionarZonaPorId(resultado.getInt(Constantes.ARG_ZONA_ID)));

        configurarEventos();
        observarViewModel();
    }

    private void configurarEventos() {
        binding.toolbarAuth.toolbar.setNavigationOnClickListener(v ->
                Navigation.findNavController(v).navigateUp());

        // El selector restaura su texto desde el ViewModel, no por su cuenta
        binding.actvZona.setSaveEnabled(false);
        binding.actvZona.setOnItemClickListener((parent, v, position, id) ->
                viewModel.seleccionarZona((CiudadanoResponses.Zona) parent.getItemAtPosition(position)));

        binding.btnUbicarZona.setOnClickListener(v -> {
            Bundle args = new Bundle();
            args.putString("modo", Constantes.MODO_ZONA_REGISTRO);
            CiudadanoResponses.Zona actual = viewModel.getZonaSeleccionada().getValue();
            if (actual != null) args.putInt(Constantes.ARG_ZONA_ID, actual.getId());
            Navigation.findNavController(v).navigate(R.id.action_registro_a_seleccionarZona, args);
        });

        binding.btnCrearCuenta.setOnClickListener(v -> viewModel.registrar(
                texto(binding.etDni, true),
                texto(binding.etNombres, true),
                texto(binding.etApellidos, true),
                texto(binding.etEmail, true),
                texto(binding.etPassword, false),
                texto(binding.etConfirmarPassword, false)));

        binding.tvIniciaSesion.setOnClickListener(v -> irALogin());
    }

    private void observarViewModel() {
        viewModel.getZonas().observe(getViewLifecycleOwner(), zonas -> {
            ArrayAdapter<CiudadanoResponses.Zona> adapter = new ArrayAdapter<>(
                    requireContext(), android.R.layout.simple_list_item_1, zonas);
            binding.actvZona.setAdapter(adapter);
        });

        viewModel.getZonaSeleccionada().observe(getViewLifecycleOwner(), zona ->
                binding.actvZona.setText(zona != null ? zona.getNombre() : "", false));

        viewModel.getCargando().observe(getViewLifecycleOwner(), cargando -> {
            binding.btnCrearCuenta.setEnabled(!cargando);
            binding.btnCrearCuenta.setText(cargando ? R.string.registro_creando : R.string.btn_registrarse);
        });

        viewModel.getError().observe(getViewLifecycleOwner(), mensaje -> {
            if (mensaje == null) {
                binding.alertaRegistro.getRoot().setVisibility(View.GONE);
            } else {
                binding.alertaRegistro.tvMensaje.setText(mensaje);
                binding.alertaRegistro.getRoot().setVisibility(View.VISIBLE);
            }
        });

        // Cuenta creada: el servidor ya devolvió el token, se entra directo a la app del ciudadano
        viewModel.getRegistroExitoso().observe(getViewLifecycleOwner(), respuesta -> {
            if (respuesta == null) return;
            SessionManager sesion = SessionManager.getInstance(requireContext());
            sesion.guardarSesion(respuesta.getToken(), respuesta.getRol());
            sesion.guardarCiudadano(respuesta.getCiudadano());

            Toast.makeText(requireContext(), R.string.registro_bienvenida, Toast.LENGTH_SHORT).show();
            startActivity(new Intent(requireContext(), CiudadanoActivity.class));
            requireActivity().finish();
        });
    }

    private void irALogin() {
        Bundle args = new Bundle();
        args.putString(Constantes.ARG_TIPO_ACCESO, Constantes.TIPO_CIUDADANO);
        Navigation.findNavController(requireView()).navigate(R.id.action_registro_a_login, args);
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
