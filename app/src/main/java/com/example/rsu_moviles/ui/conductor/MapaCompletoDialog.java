package com.example.rsu_moviles.ui.conductor;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.FragmentManager;

import com.example.rsu_moviles.R;
import com.example.rsu_moviles.databinding.DialogMapaCompletoBinding;
import com.example.rsu_moviles.utils.MapaUtils;

import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.overlay.Polyline;

import java.util.ArrayList;
import java.util.List;

// Mapa del recorrido a pantalla completa, para ver la ruta con más detalle
public class MapaCompletoDialog extends DialogFragment {

    private static final String TAG = "mapa_completo";
    private static final String ARG_LATITUDES = "latitudes";
    private static final String ARG_LONGITUDES = "longitudes";
    private static final String ARG_TITULO = "titulo";

    private DialogMapaCompletoBinding binding;
    private final List<GeoPoint> trayectoria = new ArrayList<>();

    public static void mostrar(FragmentManager fm, List<GeoPoint> puntos, String titulo) {
        if (fm.findFragmentByTag(TAG) != null) return;   // evita abrirlo dos veces con toques rápidos
        double[] latitudes = new double[puntos.size()];
        double[] longitudes = new double[puntos.size()];
        for (int i = 0; i < puntos.size(); i++) {
            latitudes[i] = puntos.get(i).getLatitude();
            longitudes[i] = puntos.get(i).getLongitude();
        }
        Bundle args = new Bundle();
        args.putDoubleArray(ARG_LATITUDES, latitudes);
        args.putDoubleArray(ARG_LONGITUDES, longitudes);
        args.putString(ARG_TITULO, titulo);

        MapaCompletoDialog dialogo = new MapaCompletoDialog();
        dialogo.setArguments(args);
        dialogo.show(fm, TAG);
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(STYLE_NO_TITLE, R.style.Theme_Recolecta_PantallaCompleta);
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        MapaUtils.configurar(requireContext());
        binding = DialogMapaCompletoBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Ajustar insets para respetar la barra de estado (status bar), notch/cámara y barra de navegación
        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets barrasSuperiores = insets.getInsets(
                    WindowInsetsCompat.Type.statusBars() | WindowInsetsCompat.Type.displayCutout());
            Insets barrasInferiores = insets.getInsets(
                    WindowInsetsCompat.Type.navigationBars());

            int paddingSuperior = Math.max(barrasSuperiores.top, 24);
            ViewGroup.MarginLayoutParams paramsBarra = (ViewGroup.MarginLayoutParams) binding.barraSuperior.getLayoutParams();
            if (paramsBarra != null) {
                paramsBarra.topMargin = paddingSuperior + 8;
                binding.barraSuperior.setLayoutParams(paramsBarra);
            }

            ViewGroup.MarginLayoutParams paramsControles = (ViewGroup.MarginLayoutParams) binding.contenedorControles.getLayoutParams();
            if (paramsControles != null) {
                paramsControles.bottomMargin = barrasInferiores.bottom + 16;
                binding.contenedorControles.setLayoutParams(paramsControles);
            }

            ViewGroup.MarginLayoutParams paramsLeyenda = (ViewGroup.MarginLayoutParams) binding.tvLeyenda.getLayoutParams();
            if (paramsLeyenda != null) {
                paramsLeyenda.bottomMargin = barrasInferiores.bottom + 16;
                binding.tvLeyenda.setLayoutParams(paramsLeyenda);
            }

            return insets;
        });

        Bundle args = requireArguments();
        double[] latitudes = args.getDoubleArray(ARG_LATITUDES);
        double[] longitudes = args.getDoubleArray(ARG_LONGITUDES);
        if (latitudes != null && longitudes != null) {
            for (int i = 0; i < latitudes.length; i++) trayectoria.add(new GeoPoint(latitudes[i], longitudes[i]));
        }

        binding.tvTituloMapa.setText(getString(R.string.titulo_mapa_completo, args.getString(ARG_TITULO, ""),
                getResources().getQuantityString(R.plurals.puntos_gps, trayectoria.size(), trayectoria.size())));

        MapaUtils.prepararMapa(binding.mapaCompleto);
        dibujar();

        binding.btnCerrarMapa.setOnClickListener(v -> dismiss());
        binding.btnAcercar.setOnClickListener(v -> binding.mapaCompleto.getController().zoomIn());
        binding.btnAlejar.setOnClickListener(v -> binding.mapaCompleto.getController().zoomOut());
        binding.btnCentrarCompleto.setOnClickListener(v -> MapaUtils.encuadrar(binding.mapaCompleto, trayectoria));
    }

    private void dibujar() {
        if (trayectoria.isEmpty()) return;
        Polyline linea = MapaUtils.crearLinea(requireContext());
        linea.setPoints(trayectoria);
        binding.mapaCompleto.getOverlays().add(linea);
        binding.mapaCompleto.getOverlays().add(MapaUtils.crearMarcador(binding.mapaCompleto, trayectoria.get(0),
                R.drawable.ic_pin_inicio, getString(R.string.label_inicio)));
        binding.mapaCompleto.getOverlays().add(MapaUtils.crearMarcador(binding.mapaCompleto, trayectoria.get(trayectoria.size() - 1),
                R.drawable.ic_pin_fin, getString(R.string.label_fin)));
        MapaUtils.encuadrar(binding.mapaCompleto, trayectoria);
    }

    @Override
    public void onResume() {
        super.onResume();
        binding.mapaCompleto.onResume();
    }

    @Override
    public void onPause() {
        binding.mapaCompleto.onPause();
        super.onPause();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding.mapaCompleto.onDetach();
        binding = null;
    }
}
