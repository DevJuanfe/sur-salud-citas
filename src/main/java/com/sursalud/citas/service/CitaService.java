package com.sursalud.citas.service;

import com.sursalud.citas.dto.CambioEstadoRequest;
import com.sursalud.citas.dto.CitaRequest;
import com.sursalud.citas.dto.CitaResponse;
import com.sursalud.citas.exception.ConflictoException;
import com.sursalud.citas.exception.RecursoNoEncontradoException;
import com.sursalud.citas.exception.ReglaNegocioException;
import com.sursalud.citas.mapper.EntidadMapper;
import com.sursalud.citas.model.Cita;
import com.sursalud.citas.model.EstadoCita;
import com.sursalud.citas.model.Medico;
import com.sursalud.citas.model.Paciente;
import com.sursalud.citas.repository.CitaRepository;
import com.sursalud.citas.repository.MedicoRepository;
import com.sursalud.citas.repository.PacienteRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Nucleo del negocio: solicitud, reprogramacion, cambio de estado y cancelacion de citas.
 * Concentra las reglas que resuelven los problemas de la clinica:
 * duplicidad de citas, citas fuera de horario y perdida de historial.
 */
@Service
@Transactional(readOnly = true)
public class CitaService {

    private static final Set<EstadoCita> ESTADOS_ACTIVOS = Set.of(EstadoCita.PROGRAMADA, EstadoCita.CONFIRMADA);

    private final CitaRepository citaRepository;
    private final PacienteRepository pacienteRepository;
    private final MedicoRepository medicoRepository;
    private final Clock clock;
    private final int duracionMinutos;

    public CitaService(CitaRepository citaRepository,
                       PacienteRepository pacienteRepository,
                       MedicoRepository medicoRepository,
                       Clock clock,
                       @Value("${sursalud.citas.duracion-minutos:30}") int duracionMinutos) {
        this.citaRepository = citaRepository;
        this.pacienteRepository = pacienteRepository;
        this.medicoRepository = medicoRepository;
        if (duracionMinutos <= 0 || duracionMinutos > 240) {
            throw new IllegalArgumentException("sursalud.citas.duracion-minutos debe estar entre 1 y 240");
        }
        this.clock = clock;
        this.duracionMinutos = duracionMinutos;
    }

    // ---------- Consultas ----------

    /** Lista citas aplicando filtros opcionales combinables. */
    public List<CitaResponse> listar(Long pacienteId, Long medicoId, LocalDate fecha, EstadoCita estado) {
        Specification<Cita> filtros = (root, query, cb) -> {
            List<Predicate> condiciones = new ArrayList<>();
            if (pacienteId != null) {
                condiciones.add(cb.equal(root.get("paciente").get("id"), pacienteId));
            }
            if (medicoId != null) {
                condiciones.add(cb.equal(root.get("medico").get("id"), medicoId));
            }
            if (fecha != null) {
                condiciones.add(cb.equal(root.get("fecha"), fecha));
            }
            if (estado != null) {
                condiciones.add(cb.equal(root.get("estado"), estado));
            }
            return cb.and(condiciones.toArray(new Predicate[0]));
        };
        return citaRepository.findAll(filtros, Sort.by("fecha", "hora")).stream()
                .map(EntidadMapper::aResponse)
                .toList();
    }

    public CitaResponse obtener(Long id) {
        return EntidadMapper.aResponse(buscarEntidad(id));
    }

    // ---------- Comandos ----------

    @Transactional
    public CitaResponse crear(CitaRequest request) {
        Paciente paciente = buscarPaciente(request.pacienteId());
        Medico medico = buscarMedico(request.medicoId());
        validarReglasAgenda(medico, request.fecha(), request.hora());

        if (citaRepository.existsByMedicoIdAndFechaAndHoraAndEstadoIn(
                medico.getId(), request.fecha(), request.hora(), ESTADOS_ACTIVOS)) {
            throw new ConflictoException(mensajeMedicoOcupado(medico, request.fecha(), request.hora()));
        }
        if (citaRepository.existsByPacienteIdAndFechaAndHoraAndEstadoIn(
                paciente.getId(), request.fecha(), request.hora(), ESTADOS_ACTIVOS)) {
            throw new ConflictoException("El paciente ya tiene otra cita el " + request.fecha()
                    + " a las " + request.hora());
        }

        Cita cita = new Cita(request.fecha(), request.hora(), limpiar(request.motivo()), paciente, medico);
        return EntidadMapper.aResponse(citaRepository.save(cita));
    }

    /** Reprograma una cita (fecha, hora, medico, motivo). La cita vuelve a estado PROGRAMADA. */
    @Transactional
    public CitaResponse reprogramar(Long id, CitaRequest request) {
        Cita cita = buscarEntidad(id);
        if (cita.getEstado().esFinal()) {
            throw new ConflictoException("La cita esta en estado " + cita.getEstado() + " y no puede modificarse");
        }
        Paciente paciente = buscarPaciente(request.pacienteId());
        Medico medico = buscarMedico(request.medicoId());
        validarReglasAgenda(medico, request.fecha(), request.hora());

        if (citaRepository.existsByMedicoIdAndFechaAndHoraAndEstadoInAndIdNot(
                medico.getId(), request.fecha(), request.hora(), ESTADOS_ACTIVOS, id)) {
            throw new ConflictoException(mensajeMedicoOcupado(medico, request.fecha(), request.hora()));
        }
        if (citaRepository.existsByPacienteIdAndFechaAndHoraAndEstadoInAndIdNot(
                paciente.getId(), request.fecha(), request.hora(), ESTADOS_ACTIVOS, id)) {
            throw new ConflictoException("El paciente ya tiene otra cita el " + request.fecha()
                    + " a las " + request.hora());
        }

        cita.setFecha(request.fecha());
        cita.setHora(request.hora());
        cita.setMotivo(limpiar(request.motivo()));
        cita.setPaciente(paciente);
        cita.setMedico(medico);
        cita.setEstado(EstadoCita.PROGRAMADA);
        return EntidadMapper.aResponse(cita);
    }

    /** Cambia el estado respetando el ciclo de vida de la cita. */
    @Transactional
    public CitaResponse cambiarEstado(Long id, CambioEstadoRequest request) {
        Cita cita = buscarEntidad(id);
        EstadoCita actual = cita.getEstado();
        EstadoCita nuevo = request.estado();

        if (actual.esFinal()) {
            throw new ConflictoException("La cita ya esta en estado final " + actual);
        }
        if (nuevo == EstadoCita.PROGRAMADA) {
            throw new ReglaNegocioException("Para volver a PROGRAMADA use PUT /citas/" + id + " (reprogramar)");
        }
        if (nuevo == actual) {
            throw new ReglaNegocioException("La cita ya se encuentra en estado " + actual);
        }
        boolean cierreDeAtencion = nuevo == EstadoCita.ATENDIDA || nuevo == EstadoCita.NO_ASISTIO;
        if (cierreDeAtencion && LocalDateTime.of(cita.getFecha(), cita.getHora()).isAfter(LocalDateTime.now(clock))) {
            throw new ReglaNegocioException("No se puede marcar como " + nuevo + " una cita que aun no ha ocurrido");
        }
        cita.setEstado(nuevo);
        return EntidadMapper.aResponse(cita);
    }

    /**
     * Cancelacion (borrado logico): la cita pasa a CANCELADA, libera el horario del medico
     * y se conserva en el historial del paciente.
     */
    @Transactional
    public CitaResponse cancelar(Long id) {
        Cita cita = buscarEntidad(id);
        if (cita.getEstado().esFinal()) {
            throw new ConflictoException("La cita esta en estado " + cita.getEstado() + " y no puede cancelarse");
        }
        cita.setEstado(EstadoCita.CANCELADA);
        return EntidadMapper.aResponse(cita);
    }

    /** Borrado fisico reservado a la administracion; solo aplica a citas ya canceladas. */
    @Transactional
    public void eliminarDefinitivo(Long id) {
        Cita cita = buscarEntidad(id);
        if (cita.getEstado() != EstadoCita.CANCELADA) {
            throw new ConflictoException("Solo se eliminan definitivamente citas CANCELADAS; cancele primero la cita");
        }
        citaRepository.delete(cita);
    }

    // ---------- Reglas de negocio ----------

    private void validarReglasAgenda(Medico medico, LocalDate fecha, LocalTime hora) {
        if (!medico.isActivo()) {
            throw new ReglaNegocioException("El medico " + medico.getNombre() + " no esta disponible para nuevas citas");
        }
        if (hora.getSecond() != 0 || hora.getNano() != 0) {
            throw new ReglaNegocioException("La hora debe indicarse en formato HH:mm");
        }
        if (!LocalDateTime.of(fecha, hora).isAfter(LocalDateTime.now(clock))) {
            throw new ReglaNegocioException("La cita debe programarse en una fecha y hora futuras");
        }
        int minutoCita = hora.toSecondOfDay() / 60;
        int inicio = medico.getHoraInicioAtencion().toSecondOfDay() / 60;
        int fin = medico.getHoraFinAtencion().toSecondOfDay() / 60;
        if (minutoCita < inicio || minutoCita + duracionMinutos > fin) {
            throw new ReglaNegocioException("La hora " + hora + " esta fuera de la franja de atencion del medico ("
                    + medico.getHoraInicioAtencion() + " a " + medico.getHoraFinAtencion() + ")");
        }
        if ((minutoCita - inicio) % duracionMinutos != 0) {
            throw new ReglaNegocioException("La hora debe coincidir con un bloque de " + duracionMinutos
                    + " minutos desde " + medico.getHoraInicioAtencion()
                    + ". Consulte GET /medicos/" + medico.getId() + "/horarios-disponibles");
        }
    }

    private String mensajeMedicoOcupado(Medico medico, LocalDate fecha, LocalTime hora) {
        return "El medico " + medico.getNombre() + " ya tiene una cita asignada el " + fecha + " a las " + hora;
    }

    private String limpiar(String texto) {
        return texto == null || texto.isBlank() ? null : texto.trim();
    }

    private Cita buscarEntidad(Long id) {
        return citaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Cita", id));
    }

    private Paciente buscarPaciente(Long id) {
        return pacienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Paciente", id));
    }

    private Medico buscarMedico(Long id) {
        return medicoRepository.buscarParaAgendar(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Medico", id));
    }
}
