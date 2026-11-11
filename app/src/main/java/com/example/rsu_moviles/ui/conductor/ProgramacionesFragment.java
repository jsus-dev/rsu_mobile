package com.example.rsu_moviles.ui.conductor;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.rsu_moviles.R;
import com.example.rsu_moviles.data.local.SessionManager;
import com.example.rsu_moviles.data.model.Conductor;
import com.example.rsu_moviles.data.model.Programacion;
import com.example.rsu_moviles.data.model.Recorrido;
import com.example.rsu_moviles.data.network.response.ConductorResponses;
import com.example.rsu_moviles.databinding.FragmentProgramacionesBinding;
import com.example.rsu_moviles.ui.adapter.ProgramacionAdapter;
import com.example.rsu_moviles.ui.components.FilaDato;
import com.example.rsu_moviles.utils.FechaUtils;

import java.util.ArrayList;
import java.util.List;

// 2. Pantalla principal del conductor: saludo, tarjeta destacada de hoy y próximas programaciones
public class ProgramacionesFragment extends Fragment {

    private FragmentProgramacionesBinding binding;
    private ProgramacionesViewModel viewModel;
    private ProgramacionAdapter adapter;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentProgramacionesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(ProgramacionesViewModel.class);

        // 1. Configurar Saludo
        Conductor conductor = SessionManager.getInstance(requireContext()).getConductor();
        String nombreCompleto = conductor != null && conductor.getNombre() != null ? conductor.getNombre() : "Usuario";
        String primerNombre = nombreCompleto.trim().split("\\s+")[0];
        binding.tvSaludo.setText(getString(R.string.saludo_conductor, primerNombre));

        String funcion = conductor != null && conductor.getFuncion() != null ? conductor.getFuncion() : "Conductor";
        String fechaHoyLarga = FechaUtils.fechaLarga(FechaUtils.hoy());
        binding.tvSubtituloSaludo.setText(getString(R.string.subtitulo_saludo, funcion, fechaHoyLarga));

        // 2. Configurar RecyclerView de próximas programaciones
        adapter = new ProgramacionAdapter(p -> {
            if (p.esHoy()) {
                NavHostFragment.findNavController(this).navigate(R.id.action_programaciones_a_hoy);
            } else {
                Toast.makeText(requireContext(),
                        getString(R.string.programacion_otro_dia, FechaUtils.fechaLarga(p.getFecha())),
                        Toast.LENGTH_SHORT).show();
            }
        });
        binding.rvProgramaciones.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvProgramaciones.setAdapter(adapter);

        binding.alerta.getRoot().setVisibility(View.GONE);
        binding.swipe.setColorSchemeResources(R.color.primary);
        binding.swipe.setOnRefreshListener(viewModel::cargar);
        binding.vacio.btnReintentar.setOnClickListener(v -> viewModel.cargar());

        viewModel.getCargando().observe(getViewLifecycleOwner(), cargando -> binding.swipe.setRefreshing(cargando));

        viewModel.getDatosHoy().observe(getViewLifecycleOwner(), this::mostrarHoy);
        viewModel.getProgramaciones().observe(getViewLifecycleOwner(), this::mostrarListaGeneral);

        viewModel.getError().observe(getViewLifecycleOwner(), mensaje -> {
            boolean hayError = mensaje != null;
            binding.alerta.getRoot().setVisibility(hayError ? View.VISIBLE : View.GONE);
            if (hayError) {
                binding.alerta.tvMensaje.setText(mensaje);
            }
        });
    }

    private void mostrarHoy(ConductorResponses.ProgramacionHoy datosHoy) {
        if (datosHoy != null && datosHoy.isHayProgramacion() && datosHoy.getProgramacion() != null) {
            binding.cardSinProgramacionHoy.setVisibility(View.GONE);
            binding.cardHoyProgramada.setVisibility(View.VISIBLE);

            Programacion p = datosHoy.getProgramacion();
            Recorrido r = datosHoy.getRecorrido();

            binding.tvZonaHoy.setText(FilaDato.zona(p.getZona()));

            if (r != null && r.estaEnCurso()) {
                // ESTADO 2: EN CURSO
                binding.tvChipEstadoHoy.setText("● En curso");
                binding.tvChipEstadoHoy.setBackgroundResource(R.drawable.bg_chip_alerta);
                binding.tvChipEstadoHoy.setTextColor(ContextCompat.getColor(requireContext(), R.color.warning));

                binding.contenedorTurnoHoy.setVisibility(View.GONE);
                binding.contenedorVehiculoHoy.setVisibility(View.GONE);
                binding.contenedorAyudantesHoy.setVisibility(View.GONE);

                binding.tvDetalleSecundarioHoy.setVisibility(View.VISIBLE);
                String horaInicio = FechaUtils.hora(r.getHoraInicio());
                binding.tvDetalleSecundarioHoy.setText(getString(R.string.iniciado_a_las, horaInicio));

                binding.btnAccionHoy.setVisibility(View.VISIBLE);
                binding.btnAccionHoy.setText(R.string.btn_continuar_recorrido);
                binding.btnAccionHoy.setOnClickListener(v ->
                        NavHostFragment.findNavController(this).navigate(R.id.action_programaciones_a_hoy));
                binding.btnVerRecorridoFinalizado.setVisibility(View.GONE);

            } else if (r != null && Recorrido.ESTADO_COMPLETADO.equals(r.getEstado())) {
                // ESTADO 3: FINALIZADO
                binding.tvChipEstadoHoy.setText("✓ Finalizado");
                binding.tvChipEstadoHoy.setBackgroundResource(R.drawable.bg_chip_exito);
                binding.tvChipEstadoHoy.setTextColor(ContextCompat.getColor(requireContext(), R.color.primary));

                binding.contenedorTurnoHoy.setVisibility(View.GONE);
                binding.contenedorVehiculoHoy.setVisibility(View.GONE);
                binding.contenedorAyudantesHoy.setVisibility(View.GONE);

                binding.tvDetalleSecundarioHoy.setVisibility(View.VISIBLE);
                String hInicio = FechaUtils.hora(r.getHoraInicio());
                String hFin = FechaUtils.hora(r.getHoraFin());
                String dur = FechaUtils.duracionHorasMin(r.getHoraInicio(), r.getHoraFin());
                binding.tvDetalleSecundarioHoy.setText(String.format("%s – %s · %s", hInicio, hFin, dur));

                binding.btnAccionHoy.setVisibility(View.GONE);
                binding.btnVerRecorridoFinalizado.setVisibility(View.VISIBLE);
                binding.btnVerRecorridoFinalizado.setOnClickListener(v -> {
                    Bundle args = new Bundle();
                    args.putInt("recorridoId", r.getId());
                    NavHostFragment.findNavController(this).navigate(R.id.action_programaciones_a_detalle, args);
                });

            } else {
                // ESTADO 1: PENDIENTE
                binding.tvChipEstadoHoy.setText("● Pendiente");
                binding.tvChipEstadoHoy.setBackgroundResource(R.drawable.bg_chip_neutro);
                binding.tvChipEstadoHoy.setTextColor(ContextCompat.getColor(requireContext(), R.color.muted));

                binding.contenedorTurnoHoy.setVisibility(View.VISIBLE);
                binding.contenedorVehiculoHoy.setVisibility(View.VISIBLE);
                binding.contenedorAyudantesHoy.setVisibility(View.VISIBLE);
                binding.tvDetalleSecundarioHoy.setVisibility(View.GONE);

                Programacion.Turno t = p.getTurno();
                binding.tvTurnoHoy.setText(t != null
                        ? String.format("Turno %s · %s – %s", t.getNombre(), t.getHoraInicio(), t.getHoraFin())
                        : "—");

                Programacion.Vehiculo vehiculo = p.getVehiculo();
                binding.tvVehiculoHoy.setText(vehiculo != null
                        ? String.format("%s · %s", vehiculo.getNombre(), vehiculo.getPlaca())
                        : "—");

                List<Programacion.Persona> ayudantes = ayudantesDesdePersonal(datosHoy);
                List<String> nombres = new ArrayList<>();
                for (Programacion.Persona persona : ayudantes) nombres.add(persona.getNombre());
                binding.tvAyudantesHoy.setText(nombres.isEmpty() ? getString(R.string.sin_ayudantes) : String.join(", ", nombres));

                binding.btnAccionHoy.setVisibility(View.VISIBLE);
                binding.btnAccionHoy.setText(R.string.btn_ver_detalle);
                binding.btnAccionHoy.setOnClickListener(btnView ->
                        NavHostFragment.findNavController(this).navigate(R.id.action_programaciones_a_hoy));
                binding.btnVerRecorridoFinalizado.setVisibility(View.GONE);
            }
        } else {
            // ESTADO 4: SIN PROGRAMACIÓN HOY
            binding.cardHoyProgramada.setVisibility(View.GONE);
            binding.cardSinProgramacionHoy.setVisibility(View.VISIBLE);
            actualizarProximaProgramacion();
        }
    }

    private List<Programacion.Persona> ayudantesDesdePersonal(ConductorResponses.ProgramacionHoy datosHoy) {
        if (datosHoy.getProgramacion() != null) return datosHoy.getProgramacion().getAyudantes();
        return new ArrayList<>();
    }

    private void mostrarListaGeneral(List<Programacion> lista) {
        if (lista == null) return;

        // Filtrar programaciones futuras (excluyendo hoy)
        List<Programacion> proximas = new ArrayList<>();
        for (Programacion p : lista) {
            if (!p.esHoy()) {
                proximas.add(p);
            }
        }

        adapter.setItems(proximas);

        boolean hayProximas = !proximas.isEmpty();
        binding.tvTituloProximas.setVisibility(hayProximas ? View.VISIBLE : View.GONE);
        binding.rvProgramaciones.setVisibility(hayProximas ? View.VISIBLE : View.GONE);

        // Si no hay hoy, mostramos la primera próxima programación en la tarjeta punteada
        if (binding.cardSinProgramacionHoy.getVisibility() == View.VISIBLE) {
            actualizarProximaProgramacion();
        }
    }

    private void actualizarProximaProgramacion() {
        List<Programacion> lista = viewModel.getProgramaciones().getValue();
        if (lista != null) {
            for (Programacion p : lista) {
                if (!p.esHoy()) {
                    String fechaLarga = FechaUtils.fechaLarga(p.getFecha()).toLowerCase();
                    String zona = p.getZona() != null ? p.getZona().getNombre() : "—";
                    binding.tvProximaProgramacion.setText(getString(R.string.tu_proxima_programacion, fechaLarga, zona));
                    return;
                }
            }
        }
        binding.tvProximaProgramacion.setText(getString(R.string.sin_proxima_programacion));
    }

    @Override
    public void onResume() {
        super.onResume();
        viewModel.cargar();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
