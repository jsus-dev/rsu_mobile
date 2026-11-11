package com.example.rsu_moviles.ui.conductor;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.rsu_moviles.R;
import com.example.rsu_moviles.data.local.SessionManager;
import com.example.rsu_moviles.data.model.Conductor;
import com.example.rsu_moviles.databinding.FragmentPerfilBinding;

// 10. Perfil del conductor / usuario
public class PerfilFragment extends Fragment {

    private FragmentPerfilBinding binding;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentPerfilBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        Conductor conductor = SessionManager.getInstance(requireContext()).getConductor();

        String nombre = (conductor != null && conductor.getNombre() != null) ? conductor.getNombre() : "Juan Pérez";
        String email = (conductor != null && conductor.getEmail() != null) ? conductor.getEmail() : "juan.perez@munijlo.gob.pe";
        String dni = (conductor != null && conductor.getDni() != null) ? conductor.getDni() : "12345678";
        String funcion = (conductor != null && conductor.getFuncion() != null) ? conductor.getFuncion() : "Conductor";

        binding.tvIniciales.setText(obtenerIniciales(nombre));
        binding.tvNombre.setText(nombre);
        binding.tvSubtitulo.setText(getString(R.string.subtitulo_conductor_entidad, funcion));

        binding.tvEmail.setText(email);
        binding.tvDni.setText(dni);
        binding.tvFuncion.setText(funcion);

        binding.btnCambiarPassword.setOnClickListener(v ->
                Toast.makeText(requireContext(), R.string.aviso_gestion_datos, Toast.LENGTH_LONG).show()
        );

        binding.btnCerrarSesion.setOnClickListener(v -> {
            if (getActivity() instanceof ConductorActivity) {
                ((ConductorActivity) getActivity()).confirmarCierreDeSesion();
            }
        });
    }

    private String obtenerIniciales(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) return "JP";
        String[] partes = nombre.trim().split("\\s+");
        if (partes.length == 1) {
            return partes[0].substring(0, Math.min(2, partes[0].length())).toUpperCase();
        }
        return (partes[0].substring(0, 1) + partes[partes.length - 1].substring(0, 1)).toUpperCase();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
