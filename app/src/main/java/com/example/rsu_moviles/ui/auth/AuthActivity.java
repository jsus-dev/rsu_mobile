package com.example.rsu_moviles.ui.auth;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.rsu_moviles.data.local.SessionManager;
import com.example.rsu_moviles.databinding.ActivityAuthBinding;
import com.example.rsu_moviles.ui.ciudadano.CiudadanoActivity;
import com.example.rsu_moviles.ui.components.Aviso;
import com.example.rsu_moviles.ui.conductor.ConductorActivity;
import com.example.rsu_moviles.utils.Constantes;

public class AuthActivity extends AppCompatActivity {

    private ActivityAuthBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Con sesión guardada: el conductor o el ciudadano entra directo a su pantalla
        SessionManager sesion = SessionManager.getInstance(this);
        if (sesion.haySesion() && Constantes.ROL_CONDUCTOR.equals(sesion.getRol())) {
            startActivity(new Intent(this, ConductorActivity.class));
            finish();
            return;
        }
        if (sesion.haySesion() && Constantes.ROL_CIUDADANO.equals(sesion.getRol()) && sesion.getCiudadano() != null) {
            startActivity(new Intent(this, CiudadanoActivity.class));
            finish();
            return;
        }

        EdgeToEdge.enable(this);
        binding = ActivityAuthBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // P. ej. "Tu sesión expiró" al volver desde la app del conductor o del ciudadano
        Aviso.mostrarPendiente(this);
    }
}
