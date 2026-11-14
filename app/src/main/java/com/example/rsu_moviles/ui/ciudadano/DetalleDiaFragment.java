package com.example.rsu_moviles.ui.ciudadano;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.example.rsu_moviles.R;
import com.example.rsu_moviles.data.model.Programacion;
import com.example.rsu_moviles.data.network.response.CiudadanoResponses;
import com.example.rsu_moviles.databinding.FragmentDetalleDiaBinding;
import com.example.rsu_moviles.ui.components.FilaDato;
import com.example.rsu_moviles.ui.conductor.MapaCompletoDialog;
import com.example.rsu_moviles.utils.FechaUtils;
import com.example.rsu_moviles.utils.MapaUtils;

import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.overlay.Polyline;

import java.util.ArrayList;
import java.util.List;

// Avance 09 · 4. Detalle de la programación (día pendiente o en curso)
//           · 8. Detalle del recorrido (día finalizado: trayecto, calificación y comentario)
public class DetalleDiaFragment extends Fragment {

    private FragmentDetalleDiaBinding binding;
    private DetalleDiaViewModel viewModel;
    private int recorridoId;
    private List<GeoPoint> perimetro = new ArrayList<>();
    private List<GeoPoint> trayectoria = new ArrayList<>();

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        MapaUtils.configurar(requireContext());
        binding = FragmentDetalleDiaBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        recorridoId = requireArguments().getInt("recorridoId");
        viewModel = new ViewModelProvider(this).get(DetalleDiaViewModel.class);

        MapaUtils.prepararMapa(binding.mapa);
        // Arrastrar dentro del mapa mueve el mapa, no la pantalla
        binding.mapa.setOnTouchListener((v, evento) -> {
            v.getParent().requestDisallowInterceptTouchEvent(true);
            return false;
        });
        binding.btnCentrar.setOnClickListener(v -> encuadrar());

        viewModel.getCargando().observe(getViewLifecycleOwner(), cargando ->
                binding.progreso.setVisibility(cargando && viewModel.getDia().getValue() == null ? View.VISIBLE : View.GONE));
        viewModel.getError().observe(getViewLifecycleOwner(), mensaje -> {
            binding.alerta.getRoot().setVisibility(mensaje != null ? View.VISIBLE : View.GONE);
            if (mensaje != null) binding.alerta.tvMensaje.setText(mensaje);
        });
        viewModel.getDia().observe(getViewLifecycleOwner(), this::mostrar);
    }

    private void mostrar(CiudadanoResponses.Dia dia) {
        if (dia == null) return;
        binding.contenido.setVisibility(View.VISIBLE);

        boolean finalizado = dia.estaCompletado();
        if (getActivity() instanceof CiudadanoActivity) {
            ((CiudadanoActivity) getActivity()).cambiarTitulo(getString(finalizado
                    ? R.string.titulo_detalle_recorrido_ciudadano : R.string.titulo_detalle_programacion));
        }

        binding.tvDia.setText(FechaUtils.dia(dia.getFecha()));
        binding.tvMes.setText(FechaUtils.mesCorto(dia.getFecha()));
        binding.tvAnio.setText(FechaUtils.anio(dia.getFecha()));
        binding.tvFecha.setText(FechaUtils.diaSemana(dia.getFecha()) + ", " + FechaUtils.fechaCorta(dia.getFecha()));
        EstadoDia.pintar(binding.tvEstado, dia.getEstado(), dia.getFecha());

        FilaDato.llenar(binding.filaZona, R.drawable.ic_ubicacion, R.string.label_zona, EstadoDia.zona(dia.getZona()));
        FilaDato.llenar(binding.filaVehiculo, R.drawable.ic_camion, R.string.label_vehiculo, EstadoDia.vehiculo(requireContext(), dia.getVehiculo()));
        FilaDato.llenar(binding.filaConductor, R.drawable.ic_persona, R.string.label_conductor,
                dia.getConductor() != null ? dia.getConductor().getNombre() : "—");
        FilaDato.llenar(binding.filaAyudantes, R.drawable.ic_grupo, R.string.label_ayudantes, ayudantes(dia.getAyudantes()));
        FilaDato.llenar(binding.filaTurno, R.drawable.ic_reloj, R.string.label_turno, EstadoDia.turno(requireContext(), dia.getTurno()));

        boolean empezo = dia.getHoraInicio() != null;
        binding.filaHorario.getRoot().setVisibility(empezo ? View.VISIBLE : View.GONE);
        if (empezo) {
            String fin = dia.getHoraFin() != null ? FechaUtils.hora(dia.getHoraFin()) : "…";
            FilaDato.llenar(binding.filaHorario, R.drawable.ic_hoy, R.string.label_horario_real,
                    FechaUtils.hora(dia.getHoraInicio()) + " - " + fin);
        }

        mostrarCalificacion(dia);
        configurarBotones(dia);
        dibujarMapa(dia);
    }

    private String ayudantes(List<Programacion.Persona> ayudantes) {
        if (ayudantes.isEmpty()) return getString(R.string.sin_ayudantes);
        List<String> nombres = new ArrayList<>();
        for (Programacion.Persona p : ayudantes) nombres.add(p.getNombre());
        return String.join(", ", nombres);
    }

    private void mostrarCalificacion(CiudadanoResponses.Dia dia) {
        binding.cardCalificacion.setVisibility(dia.estaCompletado() ? View.VISIBLE : View.GONE);
        if (!dia.estaCompletado()) return;

        if (dia.getCalificacionPromedio() == null) {
            binding.tvCalificacion.setText(R.string.sin_calificaciones);
            binding.tvTotalCalificaciones.setVisibility(View.GONE);
        } else {
            binding.tvCalificacion.setText(getString(R.string.label_calificacion) + ": "
                    + getString(R.string.calificacion_promedio, EstadoDia.promedio(dia.getCalificacionPromedio())));
            binding.tvTotalCalificaciones.setVisibility(View.VISIBLE);
            binding.tvTotalCalificaciones.setText(dia.getTotalCalificaciones() == 1
                    ? getString(R.string.calificacion_una)
                    : getString(R.string.calificacion_total, dia.getTotalCalificaciones()));
        }

        CiudadanoResponses.Resena mia = dia.getMiResena();
        binding.tvMiCalificacion.setVisibility(mia != null ? View.VISIBLE : View.GONE);
        boolean hayComentario = mia != null && mia.getComentario() != null && !mia.getComentario().trim().isEmpty();
        binding.tvComentario.setVisibility(hayComentario ? View.VISIBLE : View.GONE);
        if (mia != null) binding.tvMiCalificacion.setText(getString(R.string.tu_calificacion, mia.getCalificacion()));
        if (hayComentario) binding.tvComentario.setText(getString(R.string.label_comentario, mia.getComentario()));

        String observacion = dia.getObservacion();
        boolean hayObservacion = observacion != null && !observacion.trim().isEmpty();
        binding.tvObservacion.setVisibility(hayObservacion ? View.VISIBLE : View.GONE);
        if (hayObservacion) binding.tvObservacion.setText(getString(R.string.label_observacion_detalle) + ": " + observacion);
    }

    private void configurarBotones(CiudadanoResponses.Dia dia) {
        binding.btnSecundario.setVisibility(View.GONE);
        binding.btnAccion.setVisibility(View.VISIBLE);
        binding.btnAccion.setEnabled(true);

        if (dia.estaEnCurso()) {
            binding.btnAccion.setText(R.string.btn_seguir_en_vivo);
            binding.btnAccion.setOnClickListener(v -> navegar(R.id.action_detalleDia_a_seguimiento));
        } else if (dia.estaCompletado()) {
            boolean hayTrayecto = !dia.getCoordenadas().isEmpty();
            binding.btnAccion.setVisibility(hayTrayecto ? View.VISIBLE : View.GONE);
            binding.btnAccion.setText(R.string.btn_ver_recorrido_mapa);
            binding.btnAccion.setOnClickListener(v -> MapaCompletoDialog.mostrar(getChildFragmentManager(), trayectoria,
                    getString(R.string.horas_rango, FechaUtils.fechaCorta(dia.getFecha()), FechaUtils.hora(dia.getHoraInicio()))));

            binding.btnSecundario.setVisibility(dia.puedeCalificar() ? View.VISIBLE : View.GONE);
            binding.btnSecundario.setText(R.string.btn_calificar_servicio);
            binding.btnSecundario.setOnClickListener(v -> navegar(R.id.action_detalleDia_a_calificar));
        } else if (CiudadanoResponses.Dia.ESTADO_PENDIENTE.equals(dia.getEstado()) && dia.getFecha().compareTo(FechaUtils.hoy()) >= 0) {
            binding.btnAccion.setText(R.string.recorrido_aun_no_inicia);
            binding.btnAccion.setEnabled(false);
        } else {
            binding.btnAccion.setVisibility(View.GONE);
        }
    }

    private void dibujarMapa(CiudadanoResponses.Dia dia) {
        binding.mapa.getOverlays().clear();

        perimetro = dia.getZona() != null ? MapaUtils.perimetroAGeoPoints(dia.getZona().getPerimetro()) : new ArrayList<>();
        if (perimetro.size() >= 3) {
            binding.mapa.getOverlays().add(MapaUtils.crearZona(requireContext(), perimetro, true));
        }

        trayectoria = MapaUtils.gpsAGeoPoints(dia.getCoordenadas());
        binding.tvTituloMapa.setText(trayectoria.isEmpty() ? R.string.mapa_de_la_zona : R.string.recorrido_realizado);
        if (!trayectoria.isEmpty()) {
            Polyline linea = MapaUtils.crearLinea(requireContext());
            linea.setPoints(trayectoria);
            binding.mapa.getOverlays().add(linea);
            binding.mapa.getOverlays().add(MapaUtils.crearMarcador(binding.mapa, trayectoria.get(0),
                    R.drawable.ic_pin_inicio, getString(R.string.label_inicio)));
            if (dia.estaCompletado()) {
                binding.mapa.getOverlays().add(MapaUtils.crearMarcador(binding.mapa, trayectoria.get(trayectoria.size() - 1),
                        R.drawable.ic_pin_fin, getString(R.string.label_fin)));
            }
        }

        encuadrar();
        binding.mapa.invalidate();
    }

    // El trayecto si lo hay; si no, la zona completa
    private void encuadrar() {
        if (!trayectoria.isEmpty()) {
            MapaUtils.encuadrar(binding.mapa, trayectoria);
        } else if (!perimetro.isEmpty()) {
            MapaUtils.encuadrar(binding.mapa, perimetro);
        }
    }

    private void navegar(int accion) {
        Bundle args = new Bundle();
        args.putInt("recorridoId", recorridoId);
        NavHostFragment.findNavController(this).navigate(accion, args);
    }

    @Override
    public void onResume() {
        super.onResume();
        binding.mapa.onResume();
        // Se recarga al volver de calificar o del seguimiento (el estado pudo cambiar)
        viewModel.cargar(recorridoId);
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
