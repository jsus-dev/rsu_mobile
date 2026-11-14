package com.example.rsu_moviles.ui.ciudadano;

import android.Manifest;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.example.rsu_moviles.ui.components.Aviso;
import com.example.rsu_moviles.R;
import com.example.rsu_moviles.data.local.SessionManager;
import com.example.rsu_moviles.data.network.response.CiudadanoResponses;
import com.example.rsu_moviles.databinding.FragmentSeleccionarZonaBinding;
import com.example.rsu_moviles.utils.Constantes;
import com.example.rsu_moviles.utils.MapaUtils;
import com.example.rsu_moviles.utils.UbicacionUtils;

import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.Polygon;

import java.util.ArrayList;
import java.util.List;

// Avance 09 · 2. Encontrar la zona según la ubicación del celular (o tocándola en el mapa).
// Se usa al registrarse (devuelve la zona al formulario) y desde el perfil (cambia la zona).
public class SeleccionarZonaFragment extends Fragment {

    private FragmentSeleccionarZonaBinding binding;
    private SeleccionarZonaViewModel viewModel;
    private boolean modoRegistro;
    private Marker yo;
    private final List<GeoPoint> todasLasZonas = new ArrayList<>();

    private final ActivityResultLauncher<String[]> pedirPermiso = registerForActivityResult(
            new ActivityResultContracts.RequestMultiplePermissions(), resultado -> {
                if (UbicacionUtils.tienePermiso(requireContext())) {
                    buscarMiUbicacion();
                } else {
                    Aviso.permisoDenegado(requireActivity(), R.string.permiso_ubicacion_ciudadano);
                }
            });

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        MapaUtils.configurar(requireContext());
        binding = FragmentSeleccionarZonaBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(SeleccionarZonaViewModel.class);
        modoRegistro = Constantes.MODO_ZONA_REGISTRO.equals(
                getArguments() != null ? getArguments().getString("modo") : null);

        // En el registro no hay barra superior de actividad: se muestra la propia
        binding.toolbarZona.getRoot().setVisibility(modoRegistro ? View.VISIBLE : View.GONE);
        binding.toolbarZona.toolbar.setTitle(R.string.titulo_seleccionar_zona);
        binding.toolbarZona.toolbar.setNavigationOnClickListener(v -> NavHostFragment.findNavController(this).navigateUp());

        MapaUtils.prepararMapa(binding.mapa);
        yo = new Marker(binding.mapa);
        yo.setIcon(ContextCompat.getDrawable(requireContext(), R.drawable.ic_punto_actual));
        yo.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER);
        yo.setTitle(getString(R.string.tu_ubicacion));

        binding.btnMiUbicacion.setOnClickListener(v -> {
            if (UbicacionUtils.tienePermiso(requireContext())) {
                buscarMiUbicacion();
            } else {
                pedirPermiso.launch(new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION});
            }
        });
        binding.btnCentrar.setOnClickListener(v -> encuadrarSeleccion());
        binding.btnSeleccionar.setOnClickListener(v -> confirmar());

        viewModel.getZonas().observe(getViewLifecycleOwner(), zonas -> dibujarZonas());
        viewModel.getSeleccionada().observe(getViewLifecycleOwner(), zona -> {
            mostrarSeleccion();
            dibujarZonas();
            encuadrarSeleccion();
        });
        // Fuera de toda zona: la tarjeta lo explica y el mapa muestra las zonas junto con el punto
        viewModel.getFueraDeZona().observe(getViewLifecycleOwner(), fuera -> {
            mostrarSeleccion();
            if (Boolean.TRUE.equals(fuera)) encuadrarSeleccion();
        });
        viewModel.getOcupado().observe(getViewLifecycleOwner(), ocupado -> {
            binding.progreso.setVisibility(ocupado ? View.VISIBLE : View.GONE);
            binding.btnMiUbicacion.setEnabled(!ocupado);
            binding.btnMiUbicacion.setText(ocupado ? R.string.buscando_ubicacion : R.string.btn_encontrar_ubicacion);
            mostrarSeleccion();
        });
        viewModel.getError().observe(getViewLifecycleOwner(), mensaje -> {
            if (mensaje == null) return;
            Aviso.error(requireActivity(), mensaje);
            viewModel.errorMostrado();
        });
        viewModel.getZonaGuardada().observe(getViewLifecycleOwner(), ciudadano -> {
            if (ciudadano == null) return;
            SessionManager.getInstance(requireContext()).guardarCiudadano(ciudadano);
            String nombre = ciudadano.getZona() != null ? ciudadano.getZona().getNombre() : "";
            Aviso.exito(requireActivity(), getString(R.string.zona_actualizada, nombre));
            NavHostFragment.findNavController(this).navigateUp();
        });

        viewModel.cargarZonas(zonaInicial());
    }

    // La zona que ya tiene (perfil) o la que eligió en el formulario (registro)
    private int zonaInicial() {
        if (getArguments() != null && getArguments().getInt(Constantes.ARG_ZONA_ID, 0) != 0) {
            return getArguments().getInt(Constantes.ARG_ZONA_ID);
        }
        CiudadanoResponses.Ciudadano ciudadano = SessionManager.getInstance(requireContext()).getCiudadano();
        return !modoRegistro && ciudadano != null && ciudadano.getZona() != null ? ciudadano.getZona().getId() : 0;
    }

    private void dibujarZonas() {
        List<CiudadanoResponses.Zona> zonas = viewModel.getZonas().getValue();
        if (zonas == null) return;
        CiudadanoResponses.Zona elegida = viewModel.getSeleccionada().getValue();

        binding.mapa.getOverlays().clear();
        todasLasZonas.clear();
        for (CiudadanoResponses.Zona zona : zonas) {
            List<GeoPoint> perimetro = MapaUtils.perimetroAGeoPoints(zona.getPerimetro());
            if (perimetro.size() < 3) continue;
            todasLasZonas.addAll(perimetro);

            Polygon poligono = MapaUtils.crearZona(requireContext(), perimetro, elegida != null && elegida.getId() == zona.getId());
            poligono.setTitle(zona.getNombre());
            // Tocar una zona la elige
            poligono.setOnClickListener((p, mapa, punto) -> {
                viewModel.seleccionar(zona);
                return true;
            });
            binding.mapa.getOverlays().add(poligono);
        }
        if (yo.getPosition() != null && yo.getPosition().getLatitude() != 0) {
            binding.mapa.getOverlays().add(yo);
        }
        if (elegida == null && !todasLasZonas.isEmpty()) {
            MapaUtils.encuadrar(binding.mapa, todasLasZonas);
        }
        binding.mapa.invalidate();
    }

    // Tres estados: sin elegir, fuera de toda zona (no se puede seleccionar) o zona elegida
    private void mostrarSeleccion() {
        CiudadanoResponses.Zona zona = viewModel.getSeleccionada().getValue();
        boolean fuera = Boolean.TRUE.equals(viewModel.getFueraDeZona().getValue());
        boolean ocupado = Boolean.TRUE.equals(viewModel.getOcupado().getValue());
        int color = ContextCompat.getColor(requireContext(), fuera ? R.color.danger : R.color.ruta);

        binding.btnSeleccionar.setEnabled(zona != null && !ocupado);
        binding.ivIconoZona.setColorFilter(color);
        binding.tvEtiquetaZona.setTextColor(color);
        binding.tvEtiquetaZona.setVisibility(zona != null || fuera ? View.VISIBLE : View.GONE);

        if (fuera) {
            binding.tvEtiquetaZona.setText(R.string.etiqueta_fuera_zona);
            binding.tvNombreZona.setText(R.string.titulo_fuera_zona);
            binding.tvDescripcionZona.setText(R.string.zona_fuera);
            binding.btnSeleccionar.setText(R.string.btn_sin_zona);
            return;
        }
        binding.btnSeleccionar.setText(R.string.btn_seleccionar_zona);
        if (zona == null) {
            binding.tvNombreZona.setText(R.string.titulo_seleccionar_zona);
            binding.tvDescripcionZona.setText(R.string.zona_ayuda);
            return;
        }
        binding.tvEtiquetaZona.setText(zona.getNombre());
        binding.tvNombreZona.setText(zona.getNombre());
        String descripcion = zona.getDescripcion();
        binding.tvDescripcionZona.setText(descripcion != null && !descripcion.trim().isEmpty()
                ? getString(R.string.zona_comprende, descripcion)
                : getString(R.string.zona_sin_descripcion));
    }

    private void encuadrarSeleccion() {
        CiudadanoResponses.Zona zona = viewModel.getSeleccionada().getValue();
        if (zona != null && zona.getPerimetro().size() >= 3) {
            MapaUtils.encuadrar(binding.mapa, MapaUtils.perimetroAGeoPoints(zona.getPerimetro()));
        } else if (!todasLasZonas.isEmpty()) {
            List<GeoPoint> puntos = new ArrayList<>(todasLasZonas);
            if (Boolean.TRUE.equals(viewModel.getFueraDeZona().getValue()) && yo.getPosition() != null) {
                puntos.add(yo.getPosition());
            }
            MapaUtils.encuadrar(binding.mapa, puntos);
        }
    }

    private void buscarMiUbicacion() {
        if (!UbicacionUtils.hayProveedorActivo(requireContext())) {
            viewModel.avisar(getString(R.string.sin_ubicacion));
            return;
        }
        viewModel.empezarBusqueda();
        UbicacionUtils.obtenerUna(requireContext(), ubicacion -> {
            if (binding == null) return;
            if (ubicacion == null) {
                viewModel.avisar(getString(R.string.sin_ubicacion));
                return;
            }
            GeoPoint punto = new GeoPoint(ubicacion.getLatitude(), ubicacion.getLongitude());
            yo.setPosition(punto);
            if (!binding.mapa.getOverlays().contains(yo)) binding.mapa.getOverlays().add(yo);
            viewModel.ubicar(ubicacion.getLatitude(), ubicacion.getLongitude());
        });
    }

    private void confirmar() {
        CiudadanoResponses.Zona zona = viewModel.getSeleccionada().getValue();
        if (zona == null) return;

        if (modoRegistro) {
            Bundle resultado = new Bundle();
            resultado.putInt(Constantes.ARG_ZONA_ID, zona.getId());
            getParentFragmentManager().setFragmentResult(Constantes.RESULTADO_ZONA, resultado);
            NavHostFragment.findNavController(this).navigateUp();
        } else {
            viewModel.guardarZona();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        binding.mapa.onResume();
    }

    @Override
    public void onPause() {
        binding.mapa.onPause();
        super.onPause();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding.mapa.onDetach();
        binding = null;
    }
}
