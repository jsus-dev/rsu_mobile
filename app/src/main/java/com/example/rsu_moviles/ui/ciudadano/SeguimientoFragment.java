package com.example.rsu_moviles.ui.ciudadano;

import android.Manifest;
import android.graphics.drawable.Drawable;
import android.location.Location;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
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

import com.example.rsu_moviles.R;
import com.example.rsu_moviles.data.network.response.CiudadanoResponses;
import com.example.rsu_moviles.databinding.FragmentSeguimientoBinding;
import com.example.rsu_moviles.utils.FechaUtils;
import com.example.rsu_moviles.utils.MapaUtils;
import com.example.rsu_moviles.utils.UbicacionUtils;

import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.Polygon;
import org.osmdroid.views.overlay.Polyline;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

// Avance 09 · 5. El ciudadano ve en el mapa por dónde va el camión, actualizado cada 5 segundos
public class SeguimientoFragment extends Fragment {
    private static final long INTERVALO_MS = 5_000;

    private FragmentSeguimientoBinding binding;
    private SeguimientoViewModel viewModel;
    private int recorridoId;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private Polygon zona;
    private Polyline linea;
    private Marker camion;
    private Marker yo;
    private List<GeoPoint> perimetro = new ArrayList<>();
    private boolean encuadreInicial = false;
    private boolean pasoACalificar = false;

    private final Runnable consultar = new Runnable() {
        @Override
        public void run() {
            viewModel.actualizar();
            handler.postDelayed(this, INTERVALO_MS);
        }
    };

    private final Runnable reloj = new Runnable() {
        @Override
        public void run() {
            actualizarTiempos();
            handler.postDelayed(this, 1000);
        }
    };

    private final ActivityResultLauncher<String[]> pedirPermiso = registerForActivityResult(
            new ActivityResultContracts.RequestMultiplePermissions(), resultado -> mostrarMiUbicacion());

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        MapaUtils.configurar(requireContext());
        binding = FragmentSeguimientoBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        recorridoId = requireArguments().getInt("recorridoId");
        viewModel = new ViewModelProvider(this).get(SeguimientoViewModel.class);

        MapaUtils.prepararMapa(binding.mapa);
        prepararCapas();
        binding.btnCentrar.setOnClickListener(v -> centrarEnCamion());

        viewModel.getDia().observe(getViewLifecycleOwner(), this::mostrarDatos);
        viewModel.getTrayectoria().observe(getViewLifecycleOwner(), this::dibujarTrayectoria);
        viewModel.getEstado().observe(getViewLifecycleOwner(), this::alCambiarEstado);
        viewModel.getError().observe(getViewLifecycleOwner(), mensaje -> {
            if (mensaje != null) mostrarAviso(mensaje);
        });

        viewModel.iniciar(recorridoId);

        if (UbicacionUtils.tienePermiso(requireContext())) {
            mostrarMiUbicacion();
        } else {
            pedirPermiso.launch(new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION});
        }
    }

    private void prepararCapas() {
        zona = new Polygon();
        linea = MapaUtils.crearLinea(requireContext());

        camion = new Marker(binding.mapa);
        Drawable icono = ContextCompat.getDrawable(requireContext(), R.drawable.ic_camion);
        if (icono != null) {
            icono = icono.mutate();
            icono.setTint(ContextCompat.getColor(requireContext(), R.color.ruta));
        }
        camion.setIcon(icono);
        camion.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER);
        camion.setTitle(getString(R.string.leyenda_camion));

        yo = new Marker(binding.mapa);
        yo.setIcon(ContextCompat.getDrawable(requireContext(), R.drawable.ic_punto_actual));
        yo.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER);
        yo.setTitle(getString(R.string.tu_ubicacion));
    }

    private void mostrarDatos(CiudadanoResponses.Dia dia) {
        if (dia == null) return;
        binding.tvZona.setText(getString(R.string.zona_valor, EstadoDia.zona(dia.getZona())));
        binding.tvVehiculo.setText(getString(R.string.vehiculo_valor, EstadoDia.vehiculo(requireContext(), dia.getVehiculo())));

        perimetro = dia.getZona() != null ? MapaUtils.perimetroAGeoPoints(dia.getZona().getPerimetro()) : new ArrayList<>();
        binding.mapa.getOverlays().remove(zona);
        if (perimetro.size() >= 3) {
            zona = MapaUtils.crearZona(requireContext(), perimetro, false);
            binding.mapa.getOverlays().add(0, zona);
        }
        binding.mapa.invalidate();
    }

    private void dibujarTrayectoria(List<GeoPoint> puntos) {
        binding.mapa.getOverlays().remove(linea);
        binding.mapa.getOverlays().remove(camion);

        if (!puntos.isEmpty()) {
            linea.setPoints(puntos);
            binding.mapa.getOverlays().add(linea);
            camion.setPosition(puntos.get(puntos.size() - 1));
            binding.mapa.getOverlays().add(camion);
        }

        if (!encuadreInicial && (!puntos.isEmpty() || !perimetro.isEmpty())) {
            encuadreInicial = true;
            List<GeoPoint> todo = new ArrayList<>(perimetro);
            todo.addAll(puntos);
            MapaUtils.encuadrar(binding.mapa, todo);
        }

        actualizarAviso();
        binding.mapa.invalidate();
    }

    private void alCambiarEstado(String estado) {
        if (estado == null) return;
        EstadoDia.pintar(binding.tvEstado, estado);
        actualizarAviso();

        // Terminó: se pasa a calificar el servicio
        if (CiudadanoResponses.Dia.ESTADO_COMPLETADO.equals(estado) && !pasoACalificar) {
            pasoACalificar = true;
            detener();
            Bundle args = new Bundle();
            args.putInt("recorridoId", recorridoId);
            NavHostFragment.findNavController(this).navigate(R.id.action_seguimiento_a_calificar, args);
        }
    }

    private void actualizarAviso() {
        String estado = viewModel.getEstado().getValue();
        List<GeoPoint> puntos = viewModel.getTrayectoria().getValue();
        if (CiudadanoResponses.Dia.ESTADO_PENDIENTE.equals(estado)) {
            mostrarAviso(getString(R.string.seguimiento_pendiente));
        } else if (CiudadanoResponses.Dia.ESTADO_EN_CURSO.equals(estado) && (puntos == null || puntos.isEmpty())) {
            mostrarAviso(getString(R.string.esperando_camion));
        } else {
            binding.tvAviso.setVisibility(View.GONE);
        }
    }

    private void mostrarAviso(String texto) {
        binding.tvAviso.setText(texto);
        binding.tvAviso.setVisibility(View.VISIBLE);
    }

    private void actualizarTiempos() {
        if (binding == null) return;
        Date inicio = FechaUtils.desdeIso(viewModel.getHoraInicio());
        binding.tvTiempo.setText(inicio == null
                ? getString(R.string.tiempo_cero)
                : FechaUtils.duracion((System.currentTimeMillis() - inicio.getTime()) / 1000));

        Long ultima = viewModel.getUltimaActualizacion().getValue();
        binding.tvActualizado.setText(ultima == null
                ? getString(R.string.recorrido_tiempo_real)
                : getString(R.string.recorrido_tiempo_real) + " · "
                + getString(R.string.actualizado_hace, (int) ((System.currentTimeMillis() - ultima) / 1000)));
    }

    private void centrarEnCamion() {
        List<GeoPoint> puntos = viewModel.getTrayectoria().getValue();
        if (puntos != null && !puntos.isEmpty()) {
            MapaUtils.seguir(binding.mapa, puntos.get(puntos.size() - 1));
        } else if (!perimetro.isEmpty()) {
            MapaUtils.encuadrar(binding.mapa, perimetro);
        }
    }

    private void mostrarMiUbicacion() {
        if (!UbicacionUtils.tienePermiso(requireContext())) return;
        UbicacionUtils.obtenerUna(requireContext(), (Location ubicacion) -> {
            if (binding == null || ubicacion == null) return;
            yo.setPosition(new GeoPoint(ubicacion.getLatitude(), ubicacion.getLongitude()));
            if (!binding.mapa.getOverlays().contains(yo)) binding.mapa.getOverlays().add(yo);
            binding.mapa.invalidate();
        });
    }

    private void detener() {
        handler.removeCallbacks(consultar);
        handler.removeCallbacks(reloj);
    }

    @Override
    public void onResume() {
        super.onResume();
        binding.mapa.onResume();
        if (!pasoACalificar) {
            handler.postDelayed(consultar, INTERVALO_MS);
            handler.post(reloj);
        }
    }

    @Override
    public void onPause() {
        detener();
        binding.mapa.onPause();
        super.onPause();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        detener();
        binding.mapa.onDetach();
        binding = null;
    }
}
