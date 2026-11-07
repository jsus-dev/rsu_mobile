package com.example.rsu_moviles.ui.conductor;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.view.MenuProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.example.rsu_moviles.R;
import com.example.rsu_moviles.data.local.SessionManager;
import com.example.rsu_moviles.data.model.Coordenada;
import com.example.rsu_moviles.data.model.Recorrido;
import com.example.rsu_moviles.databinding.FragmentRecorridoEnCursoBinding;
import com.example.rsu_moviles.service.RastreoEstado;
import com.example.rsu_moviles.service.RastreoRecorridoService;
import com.example.rsu_moviles.ui.components.FilaDato;
import com.example.rsu_moviles.utils.FechaUtils;
import com.example.rsu_moviles.utils.MapaUtils;

import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.Polyline;

import java.util.Date;
import java.util.List;

// 5. Recorrido en curso: se registra la ubicación cada 5 segundos y se dibuja en el mapa
public class RecorridoEnCursoFragment extends Fragment {

    private FragmentRecorridoEnCursoBinding binding;
    private RecorridoViewModel viewModel;
    private int recorridoId;
    private Polyline linea;
    private Marker marcadorActual;
    private boolean seguirUbicacion = true;
    private Date horaInicio;

    private final Handler reloj = new Handler(Looper.getMainLooper());
    private final Runnable actualizarReloj = new Runnable() {
        @Override
        public void run() {
            if (binding != null && horaInicio != null) {
                long segundos = (System.currentTimeMillis() - horaInicio.getTime()) / 1000;
                binding.tvTiempo.setText(FechaUtils.duracion(segundos));
            }
            reloj.postDelayed(this, 1000);
        }
    };

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        MapaUtils.configurar(requireContext());
        binding = FragmentRecorridoEnCursoBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        recorridoId = requireArguments().getInt("recorridoId");
        viewModel = new ViewModelProvider(this).get(RecorridoViewModel.class);

        prepararMapa();
        agregarMenu();

        binding.btnCentrar.setOnClickListener(v -> {
            seguirUbicacion = true;
            Coordenada ultima = RastreoEstado.get().getUltimaUbicacion().getValue();
            if (ultima != null) {
                MapaUtils.seguir(binding.mapa, new GeoPoint(ultima.getLatitud(), ultima.getLongitud()));
            }
        });
        // Si el conductor mueve el mapa con el dedo, se deja de seguir su posición hasta que toque "centrar"
        binding.mapa.setOnTouchListener((v, evento) -> {
            if (evento.getAction() == MotionEvent.ACTION_MOVE) seguirUbicacion = false;
            return false;
        });

        viewModel.getRecorrido().observe(getViewLifecycleOwner(), this::mostrarRecorrido);
        viewModel.getError().observe(getViewLifecycleOwner(), mensaje -> {
            if (mensaje != null) Toast.makeText(requireContext(), mensaje, Toast.LENGTH_LONG).show();
        });

        RastreoEstado estado = RastreoEstado.get();
        estado.getTrayectoria().observe(getViewLifecycleOwner(), this::dibujarTrayectoria);
        estado.getUltimaUbicacion().observe(getViewLifecycleOwner(), this::mostrarUbicacion);

        viewModel.cargarSiHaceFalta(recorridoId);
    }

    private void prepararMapa() {
        MapaUtils.prepararMapa(binding.mapa);
        linea = MapaUtils.crearLinea(requireContext());
        binding.mapa.getOverlays().add(linea);
        marcadorActual = MapaUtils.crearMarcador(binding.mapa, MapaUtils.CENTRO_JLO, R.drawable.ic_punto_actual, null);
        marcadorActual.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER);
        marcadorActual.setInfoWindow(null);
    }

    private void agregarMenu() {
        requireActivity().addMenuProvider(new MenuProvider() {
            @Override
            public void onCreateMenu(@NonNull Menu menu, @NonNull MenuInflater inflater) {
                inflater.inflate(R.menu.menu_recorrido_en_curso, menu);
            }

            @Override
            public boolean onMenuItemSelected(@NonNull MenuItem item) {
                if (item.getItemId() == R.id.accionFinalizar) {
                    Bundle args = new Bundle();
                    args.putInt("recorridoId", recorridoId);
                    NavHostFragment.findNavController(RecorridoEnCursoFragment.this)
                            .navigate(R.id.action_recorridoEnCurso_a_finalizar, args);
                    return true;
                }
                return false;
            }
        }, getViewLifecycleOwner(), Lifecycle.State.RESUMED);
    }

    private void mostrarRecorrido(Recorrido r) {
        if (r == null) return;

        // Si el recorrido ya no está en curso (p. ej. se cerró desde la web) se detiene el rastreo
        if (!r.estaEnCurso()) {
            RastreoRecorridoService.detener(requireContext());
            SessionManager.getInstance(requireContext()).limpiarRecorridoEnCurso();
            RastreoEstado.get().limpiar();
            NavHostFragment.findNavController(this).popBackStack(R.id.programacionHoyFragment, false);
            return;
        }

        FilaDato.llenar(binding.filaZona, R.drawable.ic_ubicacion, R.string.label_zona, FilaDato.zona(r.getZona()));
        FilaDato.llenar(binding.filaVehiculo, R.drawable.ic_camion, R.string.label_vehiculo,
                r.getVehiculo() != null ? r.getVehiculo().getNombre() : "—");
        FilaDato.llenar(binding.filaAyudantes, R.drawable.ic_grupo, R.string.label_ayudantes,
                FilaDato.ayudantes(requireContext(), r.getAyudantes()));

        horaInicio = FechaUtils.desdeIso(r.getHoraInicio());

        // Retoma la trayectoria que ya está en el servidor y asegura que el rastreo siga activo
        // (puntos del servidor + los que aún no se enviaron)
        RastreoEstado estado = RastreoEstado.get();
        estado.preparar(r.getId(), r.getCoordenadas());
        if (!Boolean.TRUE.equals(estado.getActivo().getValue()) && RastreoRecorridoService.tienePermisoUbicacion(requireContext())) {
            SessionManager.getInstance(requireContext()).guardarRecorridoEnCurso(r.getId());
            RastreoRecorridoService.iniciar(requireContext(), r.getId());
        }
    }

    private void dibujarTrayectoria(List<Coordenada> puntos) {
        if (binding == null) return;
        List<GeoPoint> geo = MapaUtils.aGeoPoints(puntos);
        linea.setPoints(geo);
        binding.mapa.invalidate();
    }

    private void mostrarUbicacion(Coordenada punto) {
        if (binding == null) return;
        int pendientes = RastreoEstado.get().cantidadPendientes();
        if (punto == null) {
            binding.tvCoordenadas.setText(R.string.sin_coordenadas);
            binding.tvRegistrando.setText(R.string.esperando_gps);
            return;
        }

        binding.tvCoordenadas.setText(getString(R.string.coordenadas_formato, punto.getLatitud(), punto.getLongitud()));
        binding.tvRegistrando.setText(pendientes > 1
                ? getString(R.string.puntos_pendientes, pendientes)
                : getString(R.string.registrando_ubicacion));

        GeoPoint geo = new GeoPoint(punto.getLatitud(), punto.getLongitud());
        marcadorActual.setPosition(geo);
        if (!binding.mapa.getOverlays().contains(marcadorActual)) {
            binding.mapa.getOverlays().add(marcadorActual);
        }
        if (seguirUbicacion) {
            MapaUtils.seguir(binding.mapa, geo);
        }
        binding.mapa.invalidate();
    }

    @Override
    public void onResume() {
        super.onResume();
        binding.mapa.onResume();
        reloj.post(actualizarReloj);
    }

    @Override
    public void onPause() {
        reloj.removeCallbacks(actualizarReloj);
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
