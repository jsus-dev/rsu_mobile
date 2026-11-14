package com.example.rsu_moviles.ui.auth;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import com.example.rsu_moviles.R;
import com.example.rsu_moviles.data.local.SessionManager;
import com.example.rsu_moviles.databinding.FragmentLoginBinding;
import com.example.rsu_moviles.ui.ciudadano.CiudadanoActivity;
import com.example.rsu_moviles.ui.conductor.ConductorActivity;
import com.example.rsu_moviles.utils.Constantes;

public class LoginFragment extends Fragment {

    private FragmentLoginBinding binding;
    private LoginViewModel viewModel;
    private String tipoAcceso;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentLoginBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(LoginViewModel.class);

        tipoAcceso = Constantes.TIPO_CIUDADANO;
        if (getArguments() != null) {
            tipoAcceso = getArguments().getString(Constantes.ARG_TIPO_ACCESO, Constantes.TIPO_CIUDADANO);
            String emailPrevio = getArguments().getString(Constantes.ARG_EMAIL);
            if (emailPrevio != null) {
                binding.etEmail.setText(emailPrevio);
            }
        }

        configurarSegunTipo();
        configurarEventos();
        observarViewModel();
    }

    private void configurarSegunTipo() {
        boolean esTrabajador = Constantes.TIPO_TRABAJADOR.equals(tipoAcceso);

        binding.tvTitulo.setText(esTrabajador
                ? R.string.login_titulo_trabajador : R.string.login_titulo_ciudadano);
        binding.tvSubtitulo.setText(esTrabajador
                ? R.string.login_subtitulo_trabajador : R.string.login_subtitulo_ciudadano);
        binding.etEmail.setHint(esTrabajador
                ? R.string.hint_email_trabajador : R.string.hint_email_ciudadano);
        binding.tvSinCuenta.setText(esTrabajador
                ? R.string.login_sin_cuenta_trabajador : R.string.login_sin_cuenta);

        // Los trabajadores no se registran: sus cuentas las crea un administrador
        binding.tvRegistrate.setVisibility(esTrabajador ? View.GONE : View.VISIBLE);
    }

    private void configurarEventos() {
        binding.toolbarAuth.toolbar.setNavigationOnClickListener(v ->
                Navigation.findNavController(v).navigateUp());

        binding.btnIngresar.setOnClickListener(v -> {
            String email = binding.etEmail.getText() != null
                    ? binding.etEmail.getText().toString().trim() : "";
            String password = binding.etPassword.getText() != null
                    ? binding.etPassword.getText().toString() : "";
            viewModel.login(email, password, Constantes.TIPO_TRABAJADOR.equals(tipoAcceso));
        });

        binding.tvOlvidaste.setOnClickListener(v -> {
            // Pendiente: aún no hay wireframe de recuperación de contraseña
        });

        binding.tvRegistrate.setOnClickListener(v -> {
            Navigation.findNavController(v)
                    .navigate(R.id.action_login_a_registro);
        });
    }

    private void observarViewModel() {
        // Estado de carga: deshabilita el botón para evitar doble envío
        viewModel.getCargando().observe(getViewLifecycleOwner(), cargando -> {
            binding.btnIngresar.setEnabled(!cargando);
            binding.btnIngresar.setText(cargando ? R.string.login_ingresando : R.string.btn_ingresar);
        });

        // Estado de error (34c): muestra u oculta la alerta
        viewModel.getError().observe(getViewLifecycleOwner(), mensaje -> {
            if (mensaje == null) {
                binding.alertaLogin.getRoot().setVisibility(View.GONE);
            } else {
                binding.alertaLogin.tvMensaje.setText(mensaje);
                binding.alertaLogin.getRoot().setVisibility(View.VISIBLE);
            }
        });

        // Login exitoso: guardar la sesión
        viewModel.getLoginExitoso().observe(getViewLifecycleOwner(), respuesta -> {
            if (respuesta == null) {
                return;
            }
            SessionManager sesion = SessionManager.getInstance(requireContext());
            sesion.guardarSesion(respuesta.getToken(), respuesta.getRol());

            if (Constantes.ROL_CONDUCTOR.equals(respuesta.getRol()) && respuesta.getConductor() != null) {
                sesion.guardarConductor(respuesta.getConductor());
                startActivity(new Intent(requireContext(), ConductorActivity.class));
                requireActivity().finish();
                return;
            }

            if (Constantes.ROL_CIUDADANO.equals(respuesta.getRol()) && respuesta.getCiudadano() != null) {
                sesion.guardarCiudadano(respuesta.getCiudadano());
                startActivity(new Intent(requireContext(), CiudadanoActivity.class));
                requireActivity().finish();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}