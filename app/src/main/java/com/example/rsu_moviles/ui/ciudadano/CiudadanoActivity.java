package com.example.rsu_moviles.ui.ciudadano;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;

import com.example.rsu_moviles.R;
import com.example.rsu_moviles.data.local.SessionManager;
import com.example.rsu_moviles.data.network.response.CiudadanoResponses;
import com.example.rsu_moviles.data.repository.CiudadanoRepository;
import com.example.rsu_moviles.data.repository.RepositoryCallback;
import com.example.rsu_moviles.databinding.ActivityCiudadanoBinding;
import com.example.rsu_moviles.ui.auth.AuthActivity;
import com.example.rsu_moviles.ui.components.Aviso;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

// Avance 09: contenedor de la app del ciudadano (barra superior, navegación inferior y sesión)
public class CiudadanoActivity extends AppCompatActivity {

    private static final Set<Integer> DESTINOS_PRINCIPALES = new HashSet<>(Arrays.asList(
            R.id.programacionesCiudadanoFragment, R.id.historialCiudadanoFragment, R.id.perfilCiudadanoFragment));

    private ActivityCiudadanoBinding binding;
    private NavController navController;
    private SessionManager sesion;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityCiudadanoBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        WindowCompat.getInsetsController(getWindow(), binding.getRoot()).setAppearanceLightStatusBars(false);
        WindowCompat.getInsetsController(getWindow(), binding.getRoot()).setAppearanceLightNavigationBars(true);
        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets barras = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(barras.left, barras.top, barras.right, 0);
            return insets;
        });

        sesion = SessionManager.getInstance(this);
        if (!sesion.haySesion()) {
            irAlLogin();
            return;
        }

        setSupportActionBar(binding.toolbar);
        NavHostFragment navHost = (NavHostFragment) getSupportFragmentManager().findFragmentById(R.id.navHostCiudadano);
        navController = navHost.getNavController();

        AppBarConfiguration appBar = new AppBarConfiguration.Builder(DESTINOS_PRINCIPALES).build();
        NavigationUI.setupActionBarWithNavController(this, navController, appBar);
        NavigationUI.setupWithNavController(binding.bottomNav, navController);

        // La barra inferior solo aparece en las tres pantallas principales
        navController.addOnDestinationChangedListener((controller, destino, argumentos) ->
                binding.bottomNav.setVisibility(DESTINOS_PRINCIPALES.contains(destino.getId()) ? View.VISIBLE : View.GONE));

        sesion.getSesionExpirada().observe(this, expirada -> {
            if (Boolean.TRUE.equals(expirada)) {
                irAlLogin(getString(R.string.sesion_expirada));
            }
        });

        // P. ej. "¡Bienvenido! Tu cuenta fue creada" que deja el registro
        Aviso.mostrarPendiente(this);
    }

    // Título de la barra según el contenido (p. ej. "Detalle de Programación" o "Detalle del Recorrido")
    public void cambiarTitulo(CharSequence titulo) {
        if (getSupportActionBar() != null) getSupportActionBar().setTitle(titulo);
    }

    public void confirmarCierreDeSesion() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.cerrar_sesion_titulo)
                .setMessage(R.string.cerrar_sesion_mensaje)
                .setNegativeButton(R.string.btn_cancelar, null)
                .setPositiveButton(R.string.menu_cerrar_sesion, (d, w) -> cerrarSesion())
                .show();
    }

    private void cerrarSesion() {
        // Se revoca el token en el servidor; la sesión local se borra aunque no haya conexión
        new CiudadanoRepository().logout(new RepositoryCallback<CiudadanoResponses.Mensaje>() {
            @Override public void onSuccess(CiudadanoResponses.Mensaje data) { }
            @Override public void onError(String mensaje) { }
        });
        sesion.cerrarSesion();
        irAlLogin();
    }

    private void irAlLogin() {
        irAlLogin(null);
    }

    // El aviso (p. ej. "Tu sesión expiró") se muestra ya en la pantalla de inicio de sesión
    private void irAlLogin(@Nullable String aviso) {
        Intent intent = new Intent(this, AuthActivity.class);
        if (aviso != null) Aviso.paraLaSiguiente(intent, aviso, Aviso.Tipo.ERROR);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    public boolean onSupportNavigateUp() {
        return (navController != null && navController.navigateUp()) || super.onSupportNavigateUp();
    }
}
