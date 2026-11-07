package com.example.rsu_moviles.ui.conductor;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.rsu_moviles.R;
import com.example.rsu_moviles.data.model.Programacion;
import com.example.rsu_moviles.data.model.Recorrido;
import com.example.rsu_moviles.databinding.FragmentDetalleRecorridoBinding;
import com.example.rsu_moviles.ui.adapter.RecorridoAdapter;
import com.example.rsu_moviles.utils.FechaUtils;
import com.example.rsu_moviles.utils.MapaUtils;

import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.overlay.Polyline;

import java.util.ArrayList;
import java.util.List;

// 9. Detalle del recorrido: trayectoria real en el mapa, datos del servicio y observación
public class DetalleRecorridoFragment extends Fragment {

    private FragmentDetalleRecorridoBinding binding;
    private RecorridoViewModel viewModel;
    private List<GeoPoint> trayectoria = new ArrayList<>();

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        MapaUtils.configurar(requireContext());
        binding = FragmentDetalleRecorridoBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        int recorridoId = requireArguments().getInt("recorridoId");
        viewModel = new ViewModelProvider(this).get(RecorridoViewModel.class);

        binding.alerta.getRoot().setVisibility(View.GONE);
        MapaUtils.prepararMapa(binding.mapa);

        // Encuadrar la ruta completa y bajar hasta el mapa
        binding.btnCentrar.setOnClickListener(v -> MapaUtils.encuadrar(binding.mapa, trayectoria));
        // Ampliar: el recorrido en un mapa a pantalla completa
        binding.btnAmpliar.setOnClickListener(v -> abrirMapaCompleto());
        binding.btnVerMapa.setOnClickListener(v -> abrirMapaCompleto());
        // Arrastrar dentro del mapa mueve el mapa, no la pantalla
        binding.mapa.setOnTouchListener((v, evento) -> {
            v.getParent().requestDisallowInterceptTouchEvent(true);
            return false;
        });

        viewModel.getRecorrido().observe(getViewLifecycleOwner(), this::mostrar);
        viewModel.getError().observe(getViewLifecycleOwner(), mensaje -> {
            binding.alerta.getRoot().setVisibility(mensaje != null ? View.VISIBLE : View.GONE);
            if (mensaje != null) binding.alerta.tvMensaje.setText(mensaje);
        });

        viewModel.cargarSiHaceFalta(recorridoId);
    }

    private void mostrar(Recorrido r) {
        if (r == null) return;

        binding.tvFechaHoras.setText(getString(R.string.fecha_horas, FechaUtils.fechaCorta(r.getFecha()),
                getString(R.string.horas_rango, FechaUtils.hora(r.getHoraInicio()), FechaUtils.hora(r.getHoraFin()))));
        binding.tvZonaVehiculo.setText(getString(R.string.zona_vehiculo,
                r.getZona() != null ? r.getZona().getNombre() : "—",
                r.getVehiculo() != null ? r.getVehiculo().getNombre() : "—"));

        List<String> nombres = new ArrayList<>();
        for (Programacion.Persona p : r.getAyudantes()) nombres.add(p.getNombre());
        binding.tvAyudantes.setText(nombres.isEmpty() ? getString(R.string.sin_ayudantes) : String.join(", ", nombres));
        RecorridoAdapter.pintarEstado(binding.tvEstado, r.getEstado());

        binding.tvHoraInicio.setText(FechaUtils.hora(r.getHoraInicio()));
        binding.tvHoraFin.setText(FechaUtils.hora(r.getHoraFin()));
        String observacion = r.getObservacion();
        binding.tvObservacion.setText(observacion == null || observacion.isEmpty()
                ? getString(R.string.sin_observacion) : observacion);

        dibujarTrayectoria(r);
    }

    private void dibujarTrayectoria(Recorrido r) {
        trayectoria = MapaUtils.aGeoPoints(r.getCoordenadas());
        binding.mapa.getOverlays().clear();
        boolean hayPuntos = !trayectoria.isEmpty();
        binding.tvSinTrayectoria.setVisibility(hayPuntos ? View.GONE : View.VISIBLE);
        binding.btnCentrar.setVisibility(hayPuntos ? View.VISIBLE : View.GONE);
        binding.btnAmpliar.setVisibility(hayPuntos ? View.VISIBLE : View.GONE);
        binding.btnVerMapa.setEnabled(hayPuntos);
        if (!hayPuntos) return;

        Polyline linea = MapaUtils.crearLinea(requireContext());
        linea.setPoints(trayectoria);
        binding.mapa.getOverlays().add(linea);
        binding.mapa.getOverlays().add(MapaUtils.crearMarcador(binding.mapa, trayectoria.get(0),
                R.drawable.ic_pin_inicio, getString(R.string.label_inicio)));
        binding.mapa.getOverlays().add(MapaUtils.crearMarcador(binding.mapa, trayectoria.get(trayectoria.size() - 1),
                R.drawable.ic_pin_fin, getString(R.string.label_fin)));
        MapaUtils.encuadrar(binding.mapa, trayectoria);
        binding.mapa.invalidate();
    }

    private void abrirMapaCompleto() {
        if (trayectoria.isEmpty()) return;
        Recorrido r = viewModel.getRecorrido().getValue();
        String titulo = r != null
                ? getString(R.string.horas_rango, FechaUtils.fechaCorta(r.getFecha()), FechaUtils.hora(r.getHoraInicio()))
                : getString(R.string.titulo_detalle_recorrido);
        MapaCompletoDialog.mostrar(getChildFragmentManager(), trayectoria, titulo);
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
