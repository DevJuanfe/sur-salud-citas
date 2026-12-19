package com.sursalud.citas.service;

import com.sursalud.citas.dto.CitaResponse;
import com.sursalud.citas.dto.DisponibilidadRequest;
import com.sursalud.citas.dto.HorariosDisponiblesResponse;
import com.sursalud.citas.dto.MedicoRequest;
import com.sursalud.citas.dto.MedicoResponse;
import com.sursalud.citas.dto.PacienteResponse;
import com.sursalud.citas.exception.ConflictoException;
import com.sursalud.citas.exception.RecursoNoEncontradoException;
import com.sursalud.citas.exception.ReglaNegocioException;
import com.sursalud.citas.mapper.EntidadMapper;
import com.sursalud.citas.model.Cita;
import com.sursalud.citas.model.EstadoCita;
import com.sursalud.citas.model.Medico;
import com.sursalud.citas.repository.CitaRepository;
import com.sursalud.citas.repository.MedicoRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Logica de negocio de medicos: registro, disponibilidad, agenda diaria,
 * horarios libres y pacientes atendidos.
 */
@Service
@Transactional(readOnly = true)
public class MedicoService {

    static final Set<EstadoCita> ESTADOS_ACTIVOS = Set.of(EstadoCita.PROGRAMADA, EstadoCita.CONFIRMADA);
    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm");

    private final MedicoRepository medicoRepository;
    private final CitaRepository citaRepository;
    private final Clock clock;
    private final int duracionMinutos;

    public MedicoService(MedicoRepository medicoRepository,
                         CitaRepository citaRepository,
                         Clock clock,
                         @Value("${sursalud.citas.duracion-minutos:30}") int duracionMinutos) {
        this.medicoRepository = medicoRepository;
        this.citaRepository = citaRepository;
        if (duracionMinutos <= 0 || duracionMinutos > 240) {
            throw new IllegalArgumentException("sursalud.citas.duracion-minutos debe estar entre 1 y 240");
        }
        this.clock = clock;
        this.duracionMinutos = duracionMinutos;
    }

    public List<MedicoResponse> listar(String especialidad, Boolean soloActivos) {
        List<Medico> medicos;
        if (especialidad != null && !especialidad.isBlank()) {
            medicos = medicoRepository.findByEspecialidadContainingIgnoreCaseOrderByNombreAsc(especialidad.trim());
        } else if (Boolean.TRUE.equals(soloActivos)) {
            medicos = medicoRepository.findByActivoTrueOrderByNombreAsc();
        } else {
            medicos = medicoRepository.findAll(Sort.by("nombre"));
        }
        return medicos.stream()
                .filter(medico -> !Boolean.TRUE.equals(soloActivos) || medico.isActivo())
                .map(EntidadMapper::aResponse)
                .toList();
    }

    public MedicoResponse obtener(Long id) {
        return EntidadMapper.aResponse(buscarEntidad(id));
    }

    @Transactional
    public MedicoResponse crear(MedicoRequest request) {
        validarFranja(request.horaInicioAtencion(), request.horaFinAtencion());
        Medico medico = new Medico(
                request.nombre().trim(),
                request.especialidad().trim(),
                request.consultorio().trim(),
                request.horaInicioAtencion(),
                request.horaFinAtencion());
        if (request.activo() != null) {
            medico.setActivo(request.activo());
        }
        return EntidadMapper.aResponse(medicoRepository.save(medico));
    }

    @Transactional
    public MedicoResponse actualizar(Long id, MedicoRequest request) {
        Medico medico = buscarEntidad(id);
        validarFranja(request.horaInicioAtencion(), request.horaFinAtencion());
        medico.setNombre(request.nombre().trim());
        medico.setEspecialidad(request.especialidad().trim());
        medico.setConsultorio(request.consultorio().trim());
        medico.setHoraInicioAtencion(request.horaInicioAtencion());
        medico.setHoraFinAtencion(request.horaFinAtencion());
        if (request.activo() != null) {
            medico.setActivo(request.activo());
        }
        return EntidadMapper.aResponse(medico);
    }

    @Transactional
    public MedicoResponse actualizarDisponibilidad(Long id, DisponibilidadRequest request) {
        Medico medico = buscarEntidad(id);
        LocalTime inicio = request.horaInicioAtencion() != null
                ? request.horaInicioAtencion() : medico.getHoraInicioAtencion();
        LocalTime fin = request.horaFinAtencion() != null
                ? request.horaFinAtencion() : medico.getHoraFinAtencion();
        validarFranja(inicio, fin);
        medico.setActivo(request.activo());
        medico.setHoraInicioAtencion(inicio);
        medico.setHoraFinAtencion(fin);
        return EntidadMapper.aResponse(medico);
    }

    @Transactional
    public void eliminar(Long id) {
        Medico medico = buscarEntidad(id);
        if (citaRepository.existsByMedicoId(id)) {
            throw new ConflictoException("El medico tiene citas registradas; inactivelo con "
                    + "PATCH /medicos/" + id + "/disponibilidad en lugar de eliminarlo");
        }
        medicoRepository.delete(medico);
    }

    public List<CitaResponse> agenda(Long medicoId, LocalDate fecha) {
        buscarEntidad(medicoId);
        LocalDate dia = fecha != null ? fecha : LocalDate.now(clock);
        return citaRepository.findByMedicoIdAndFechaOrderByHoraAsc(medicoId, dia).stream()
                .map(EntidadMapper::aResponse)
                .toList();
    }

    public List<PacienteResponse> pacientesAtendidos(Long medicoId) {
        buscarEntidad(medicoId);
        return citaRepository.findPacientesAtendidosPorMedico(medicoId).stream()
                .map(EntidadMapper::aResponse)
                .toList();
    }

    public HorariosDisponiblesResponse horariosDisponibles(Long medicoId, LocalDate fecha) {
        Medico medico = buscarEntidad(medicoId);
        LocalDate dia = fecha != null ? fecha : LocalDate.now(clock);
        List<String> libres = new ArrayList<>();
        if (medico.isActivo() && !dia.isBefore(LocalDate.now(clock))) {
            Set<LocalTime> ocupadas = citaRepository
                    .findByMedicoIdAndFechaAndEstadoIn(medicoId, dia, ESTADOS_ACTIVOS).stream()
                    .map(Cita::getHora)
                    .collect(Collectors.toSet());
            LocalDateTime ahora = LocalDateTime.now(clock);
            for (LocalTime bloque : generarBloques(medico)) {
                boolean futuro = LocalDateTime.of(dia, bloque).isAfter(ahora);
                if (futuro && !ocupadas.contains(bloque)) {
                    libres.add(bloque.format(FORMATO_HORA));
                }
            }
        }
        return new HorariosDisponiblesResponse(medico.getId(), medico.getNombre(), medico.getEspecialidad(),
                dia, duracionMinutos, libres);
    }

    /** Genera los bloques de atencion del medico segun la duracion configurada. */
    public List<LocalTime> generarBloques(Medico medico) {
        List<LocalTime> bloques = new ArrayList<>();
        int inicio = medico.getHoraInicioAtencion().toSecondOfDay() / 60;
        int fin = medico.getHoraFinAtencion().toSecondOfDay() / 60;
        for (int minuto = inicio; minuto + duracionMinutos <= fin; minuto += duracionMinutos) {
            bloques.add(LocalTime.of(minuto / 60, minuto % 60));
        }
        return bloques;
    }

    private Medico buscarEntidad(Long id) {
        return medicoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Medico", id));
    }

    private void validarFranja(LocalTime inicio, LocalTime fin) {
        if (!fin.isAfter(inicio)) {
            throw new ReglaNegocioException("La hora de fin de atencion debe ser posterior a la hora de inicio");
        }
        long minutos = Duration.between(inicio, fin).toMinutes();
        if (minutos < duracionMinutos) {
            throw new ReglaNegocioException("La franja de atencion debe permitir al menos una cita de "
                    + duracionMinutos + " minutos");
        }
    }
}
