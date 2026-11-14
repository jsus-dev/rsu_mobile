package com.example.rsu_moviles.ui.ciudadano;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.example.rsu_moviles.R;
import com.example.rsu_moviles.data.local.SessionManager;
import com.example.rsu_moviles.data.network.response.CiudadanoResponses;
import com.example.rsu_moviles.databinding.FragmentPerfilCiudadanoBinding;
import com.example.rsu_moviles.ui.components.FilaDato;

// Perfil del ciudadano: sus datos, su zona (se puede cambiar) y cerrar sesión
public class PerfilCiudadanoFragment extends Fragment {

    private FragmentPerfilCiudadanoBinding binding;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentPerfilCiudadanoBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.btnCambiarZona.setOnClickListener(v ->
                NavHostFragment.findNavController(this).navigate(R.id.action_perfil_a_seleccionarZona));

        binding.btnCerrarSesion.setOnClickListener(v -> {
            if (getActivity() instanceof CiudadanoActivity) {
                ((CiudadanoActivity) getActivity()).confirmarCierreDeSesion();
            }
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        // Se lee cada vez: la zona pudo cambiar en "Seleccionar zona"
        mostrar(SessionManager.getInstance(requireContext()).getCiudadano());
    }

    private void mostrar(@Nullable CiudadanoResponses.Ciudadano ciudadano) {
        String nombre = ciudadano != null && ciudadano.getNombre() != null ? ciudadano.getNombre() : "—";
        String zona = ciudadano != null && ciudadano.getZona() != null ? ciudadano.getZona().getNombre() : getString(R.string.sin_zona);

        binding.tvIniciales.setText(iniciales(nombre));
        binding.tvNombre.setText(nombre);
        binding.tvSubtitulo.setText(getString(R.string.subtitulo_ciudadano, zona));

        FilaDato.llenar(binding.filaEmail, R.drawable.ic_email, R.string.label_email,
                ciudadano != null && ciudadano.getEmail() != null ? ciudadano.getEmail() : "—");
        FilaDato.llenar(binding.filaDni, R.drawable.ic_carnet, R.string.label_dni,
                ciudadano != null && ciudadano.getDni() != null ? ciudadano.getDni() : "—");
        FilaDato.llenar(binding.filaZona, R.drawable.ic_ubicacion, R.string.label_mi_zona, zona);
    }

    private String iniciales(String nombre) {
        String[] partes = nombre.trim().split("\\s+");
        if (partes.length == 0 || partes[0].isEmpty() || "—".equals(nombre)) return "?";
        if (partes.length == 1) return partes[0].substring(0, Math.min(2, partes[0].length())).toUpperCase();
        return (partes[0].substring(0, 1) + partes[1].substring(0, 1)).toUpperCase();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
