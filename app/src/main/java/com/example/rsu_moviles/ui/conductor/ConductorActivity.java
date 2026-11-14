package com.example.rsu_moviles.ui.conductor;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import androidx.annotation.Nullable;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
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
import com.example.rsu_moviles.data.network.response.ConductorResponses;
import com.example.rsu_moviles.data.repository.ConductorRepository;
import com.example.rsu_moviles.data.repository.RepositoryCallback;
import com.example.rsu_moviles.databinding.ActivityConductorBinding;
import com.example.rsu_moviles.service.RastreoEstado;
import com.example.rsu_moviles.service.RastreoRecorridoService;
import com.example.rsu_moviles.ui.auth.AuthActivity;
import com.example.rsu_moviles.ui.components.Aviso;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

// Contenedor del módulo del conductor: toolbar, navegación inferior y control de sesión
public class ConductorActivity extends AppCompatActivity {

    private static final Set<Integer> DESTINOS_PRINCIPALES = new HashSet<>(Arrays.asList(
            R.id.programacionesFragment, R.id.historialFragment, R.id.perfilFragment));

    private ActivityConductorBinding binding;
    private NavController navController;
    private SessionManager sesion;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityConductorBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Íconos claros en la barra de estado (arriba verde) e íconos oscuros en la de navegación (abajo blanco)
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
        NavHostFragment navHost = (NavHostFragment) getSupportFragmentManager().findFragmentById(R.id.navHostConductor);
        navController = navHost.getNavController();

        AppBarConfiguration appBar = new AppBarConfiguration.Builder(DESTINOS_PRINCIPALES).build();
        NavigationUI.setupActionBarWithNavController(this, navController, appBar);
        NavigationUI.setupWithNavController(binding.bottomNav, navController);

        // La barra inferior solo aparece en las tres pantallas principales
        navController.addOnDestinationChangedListener((controller, destino, argumentos) ->
                binding.bottomNav.setVisibility(DESTINOS_PRINCIPALES.contains(destino.getId()) ? View.VISIBLE : View.GONE));

        sesion.getSesionExpirada().observe(this, expirada -> {
            if (Boolean.TRUE.equals(expirada)) {
                RastreoRecorridoService.detener(this);
                RastreoEstado.get().limpiar();
                irAlLogin(getString(R.string.sesion_expirada));
            }
        });

        Aviso.mostrarPendiente(this);

        // Si la app se cerró con un recorrido en curso, se retoma directamente
        if (savedInstanceState == null && sesion.getRecorridoEnCurso() != 0) {
            abrirRecorridoEnCurso(sesion.getRecorridoEnCurso());
        }
    }

    // Cambia de pestaña igual que si se tocara la barra inferior
    public void irAPestana(int destinoId) {
        binding.bottomNav.setSelectedItemId(destinoId);
    }

    private void abrirRecorridoEnCurso(int recorridoId) {
        Bundle args = new Bundle();
        args.putInt("recorridoId", recorridoId);
        irAPestana(R.id.programacionHoyFragment);
        navController.navigate(R.id.action_hoy_a_recorridoEnCurso, args);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.accionCerrarSesion) {
            confirmarCierreDeSesion();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    public void confirmarCierreDeSesion() {
        if (sesion.getRecorridoEnCurso() != 0) {
            new MaterialAlertDialogBuilder(this)
                    .setMessage(R.string.cerrar_sesion_en_curso)
                    .setPositiveButton(R.string.btn_aceptar, null)
                    .show();
            return;
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.cerrar_sesion_titulo)
                .setMessage(R.string.cerrar_sesion_mensaje)
                .setNegativeButton(R.string.btn_cancelar, null)
                .setPositiveButton(R.string.menu_cerrar_sesion, (d, w) -> cerrarSesion())
                .show();
    }

    private void cerrarSesion() {
        // Se revoca el token en el servidor; la sesión local se borra aunque no haya conexión
        new ConductorRepository().logout(new RepositoryCallback<ConductorResponses.Mensaje>() {
            @Override public void onSuccess(ConductorResponses.Mensaje data) { }
            @Override public void onError(String mensaje) { }
        });
        sesion.cerrarSesion();
        RastreoEstado.get().limpiar();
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
