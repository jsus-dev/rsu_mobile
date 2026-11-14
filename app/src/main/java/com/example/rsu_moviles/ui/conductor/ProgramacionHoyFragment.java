package com.example.rsu_moviles.ui.conductor;

import android.Manifest;
import android.os.Build;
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
import com.example.rsu_moviles.data.model.PersonalAsistencia;
import com.example.rsu_moviles.data.model.Programacion;
import com.example.rsu_moviles.data.model.Recorrido;
import com.example.rsu_moviles.data.network.response.ConductorResponses;
import com.example.rsu_moviles.databinding.FragmentProgramacionHoyBinding;
import com.example.rsu_moviles.databinding.ItemAsistenciaBinding;
import com.example.rsu_moviles.service.RastreoRecorridoService;
import com.example.rsu_moviles.ui.components.DialogoConfirmacion;
import com.example.rsu_moviles.ui.components.FilaDato;
import com.example.rsu_moviles.utils.FechaUtils;

import java.util.ArrayList;
import java.util.List;

// 3 y 4. Programación de hoy: el botón solo se habilita si todo el personal marcó asistencia
public class ProgramacionHoyFragment extends Fragment {

    private FragmentProgramacionHoyBinding binding;
    private ProgramacionHoyViewModel viewModel;
    private Integer programacionPorIniciar;

    // Permisos de ubicación (y notificación en Android 13+) antes de iniciar el rastreo
    private final ActivityResultLauncher<String[]> pedirPermisos = registerForActivityResult(
            new ActivityResultContracts.RequestMultiplePermissions(), resultado -> {
                if (RastreoRecorridoService.tienePermisoUbicacion(requireContext()) && programacionPorIniciar != null) {
                    viewModel.iniciar(programacionPorIniciar);
                } else {
                    Aviso.permisoDenegado(requireActivity(), R.string.permiso_ubicacion_requerido);
                }
            });

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentProgramacionHoyBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(ProgramacionHoyViewModel.class);

        binding.alerta.getRoot().setVisibility(View.GONE);
        binding.swipe.setColorSchemeResources(R.color.primary);
        binding.swipe.setOnRefreshListener(viewModel::cargar);
        binding.vacio.btnReintentar.setOnClickListener(v -> viewModel.cargar());
        BotonRecargar.agregar(this, viewModel::cargar);

        viewModel.getCargando().observe(getViewLifecycleOwner(), c -> binding.swipe.setRefreshing(c));
        viewModel.getDatos().observe(getViewLifecycleOwner(), this::mostrar);

        viewModel.getError().observe(getViewLifecycleOwner(), mensaje -> {
            binding.alerta.getRoot().setVisibility(mensaje != null ? View.VISIBLE : View.GONE);
            if (mensaje != null) {
                binding.alerta.tvMensaje.setText(mensaje);
                if (viewModel.getDatos().getValue() == null) {
                    binding.vacio.getRoot().setVisibility(View.VISIBLE);
                    binding.vacio.tvMensajeVacio.setText("");
                    binding.vacio.btnReintentar.setVisibility(View.VISIBLE);
                }
            }
        });

        viewModel.getIniciando().observe(getViewLifecycleOwner(), iniciando -> {
            if (Boolean.TRUE.equals(iniciando)) {
                binding.btnIniciar.setEnabled(false);
                binding.btnIniciar.setText(R.string.iniciando_recorrido);
            }
        });

        viewModel.getRecorridoIniciado().observe(getViewLifecycleOwner(), recorrido -> {
            if (recorrido == null) return;
            viewModel.recorridoIniciadoConsumido();
            empezarRastreo(recorrido.getId());
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        // La asistencia se marca en la web: al volver a la pantalla se refresca
        viewModel.cargar();
    }

    private void mostrar(ConductorResponses.ProgramacionHoy datos) {
        if (datos == null) return;
        binding.tvFecha.setText(FechaUtils.fechaLarga(datos.getFecha()));

        boolean hay = datos.isHayProgramacion() && datos.getProgramacion() != null;
        binding.cardDetalle.setVisibility(hay ? View.VISIBLE : View.GONE);
        binding.tvTituloAsistencia.setVisibility(hay ? View.VISIBLE : View.GONE);
        binding.cardAsistencia.setVisibility(hay ? View.VISIBLE : View.GONE);
        binding.tvEstado.setVisibility(hay ? View.VISIBLE : View.GONE);
        binding.vacio.getRoot().setVisibility(hay ? View.GONE : View.VISIBLE);
        binding.vacio.btnReintentar.setVisibility(View.GONE);

        if (!hay) {
            binding.vacio.tvMensajeVacio.setText(datos.getMotivo());
            binding.btnIniciar.setVisibility(View.GONE);
            return;
        }

        Programacion p = datos.getProgramacion();
        FilaDato.llenar(binding.filaZona, R.drawable.ic_ubicacion, R.string.label_zona, FilaDato.zona(p.getZona()));
        FilaDato.llenar(binding.filaVehiculo, R.drawable.ic_camion, R.string.label_vehiculo,
                p.getVehiculo() != null ? p.getVehiculo().getNombre() : "—");
        FilaDato.llenar(binding.filaAyudantes, R.drawable.ic_grupo, R.string.label_ayudantes,
                FilaDato.ayudantes(requireContext(), ayudantesDelDia(datos)));
        FilaDato.llenar(binding.filaTurno, R.drawable.ic_reloj, R.string.label_turno, FilaDato.turno(requireContext(), p.getTurno()));

        mostrarEstado(datos);
        mostrarAsistencia(datos.getPersonal());
        configurarBoton(datos);
    }

    // Los ayudantes del día salen de la lista de asistencia (respeta los cambios hechos en la web)
    private List<Programacion.Persona> ayudantesDelDia(ConductorResponses.ProgramacionHoy datos) {
        if (datos.getRecorrido() != null) return datos.getRecorrido().getAyudantes();
        return datos.getProgramacion().getAyudantes();
    }

    private void mostrarEstado(ConductorResponses.ProgramacionHoy datos) {
        boolean ok = datos.isPuedeIniciar() || (datos.getRecorrido() != null);
        binding.tvEstado.setText(datos.isPuedeIniciar() ? getString(R.string.hay_programacion_hoy) : datos.getMotivo());
        binding.tvEstado.setBackgroundResource(ok ? R.drawable.bg_estado_exito : R.drawable.bg_estado_alerta);
        binding.tvEstado.setCompoundDrawablesRelativeWithIntrinsicBounds(
                ok ? R.drawable.ic_check_circulo : R.drawable.ic_alerta, 0, 0, 0);
        binding.tvEstado.setCompoundDrawableTintList(ContextCompat.getColorStateList(requireContext(),
                ok ? R.color.primary : R.color.warning));
    }

    private void mostrarAsistencia(List<PersonalAsistencia> personal) {
        binding.contenedorAsistencia.removeAllViews();
        for (PersonalAsistencia persona : personal) {
            ItemAsistenciaBinding fila = ItemAsistenciaBinding.inflate(getLayoutInflater(), binding.contenedorAsistencia, false);
            boolean esConductor = "conductor".equals(persona.getRol());
            fila.ivRol.setImageResource(esConductor ? R.drawable.ic_camion : R.drawable.ic_persona);
            fila.tvNombre.setText(persona.isEsUsuarioActual() ? getString(R.string.conductor_tu) : persona.getNombre());

            fila.tvEstadoAsistencia.setText(persona.isAsistio() ? R.string.asistencia_presente : R.string.asistencia_falta);
            int color = ContextCompat.getColor(requireContext(), persona.isAsistio() ? R.color.primary : R.color.danger);
            fila.tvEstadoAsistencia.setTextColor(color);
            fila.tvEstadoAsistencia.setCompoundDrawablesRelativeWithIntrinsicBounds(
                    persona.isAsistio() ? R.drawable.ic_check_circulo : R.drawable.ic_cancelar_circulo, 0, 0, 0);
            fila.tvEstadoAsistencia.setCompoundDrawableTintList(android.content.res.ColorStateList.valueOf(color));
            binding.contenedorAsistencia.addView(fila.getRoot());
        }
    }

    private void configurarBoton(ConductorResponses.ProgramacionHoy datos) {
        Recorrido recorrido = datos.getRecorrido();
        binding.btnIniciar.setVisibility(View.VISIBLE);

        if (recorrido != null && recorrido.estaEnCurso()) {
            binding.btnIniciar.setEnabled(true);
            binding.btnIniciar.setText(R.string.btn_ver_recorrido);
            binding.btnIniciar.setOnClickListener(v -> abrirRecorrido(recorrido.getId()));
            return;
        }
        if (recorrido != null) {   // ya completado hoy
            binding.btnIniciar.setVisibility(View.GONE);
            return;
        }

        binding.btnIniciar.setText(R.string.btn_iniciar_recorrido);
        binding.btnIniciar.setEnabled(datos.isPuedeIniciar());
        int programacionId = datos.getProgramacion().getId();
        binding.btnIniciar.setOnClickListener(v -> DialogoConfirmacion.mostrar(requireContext(),
                R.string.todos_asistieron_titulo, R.string.todos_asistieron_mensaje, false,
                () -> confirmarInicio(programacionId), null));
    }

    private void confirmarInicio(int programacionId) {
        programacionPorIniciar = programacionId;
        List<String> permisos = new ArrayList<>();
        permisos.add(Manifest.permission.ACCESS_FINE_LOCATION);
        permisos.add(Manifest.permission.ACCESS_COARSE_LOCATION);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permisos.add(Manifest.permission.POST_NOTIFICATIONS);
        }
        if (RastreoRecorridoService.tienePermisoUbicacion(requireContext())) {
            viewModel.iniciar(programacionId);
        } else {
            pedirPermisos.launch(permisos.toArray(new String[0]));
        }
    }

    private void empezarRastreo(int recorridoId) {
        SessionManager.getInstance(requireContext()).guardarRecorridoEnCurso(recorridoId);
        RastreoRecorridoService.iniciar(requireContext(), recorridoId);
        abrirRecorrido(recorridoId);
    }

    private void abrirRecorrido(int recorridoId) {
        Bundle args = new Bundle();
        args.putInt("recorridoId", recorridoId);
        NavHostFragment.findNavController(this).navigate(R.id.action_hoy_a_recorridoEnCurso, args);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
