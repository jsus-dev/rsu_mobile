package com.example.rsu_moviles.ui.conductor;

import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.core.view.MenuProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Lifecycle;

import com.example.rsu_moviles.R;

// Agrega el botón "Recargar" a la barra superior mientras el fragment está visible
public final class BotonRecargar {

    private BotonRecargar() {}

    public static void agregar(Fragment fragment, Runnable alRecargar) {
        fragment.requireActivity().addMenuProvider(new MenuProvider() {
            @Override
            public void onCreateMenu(@NonNull Menu menu, @NonNull MenuInflater inflater) {
                inflater.inflate(R.menu.menu_recargar, menu);
            }

            @Override
            public boolean onMenuItemSelected(@NonNull MenuItem item) {
                if (item.getItemId() == R.id.accionRecargar) {
                    alRecargar.run();
                    return true;
                }
                return false;
            }
        }, fragment.getViewLifecycleOwner(), Lifecycle.State.RESUMED);
    }
}
