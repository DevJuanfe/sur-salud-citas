package com.sursalud.citas.service;

import com.sursalud.citas.dto.CitaResponse;
import com.sursalud.citas.dto.PacienteRequest;
import com.sursalud.citas.dto.PacienteResponse;
import com.sursalud.citas.exception.ConflictoException;
import com.sursalud.citas.exception.RecursoNoEncontradoException;
import com.sursalud.citas.mapper.EntidadMapper;
import com.sursalud.citas.model.Paciente;
import com.sursalud.citas.repository.CitaRepository;
import com.sursalud.citas.repository.PacienteRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Logica de negocio de pacientes: registro sin duplicados, consulta e historial de citas.
 */
@Service
@Transactional(readOnly = true)
public class PacienteService {

    private final PacienteRepository pacienteRepository;
    private final CitaRepository citaRepository;

    public PacienteService(PacienteRepository pacienteRepository, CitaRepository citaRepository) {
        this.pacienteRepository = pacienteRepository;
        this.citaRepository = citaRepository;
    }

    public List<PacienteResponse> listar(String documento) {
        if (documento != null && !documento.isBlank()) {
            return pacienteRepository.findByDocumento(documento.trim())
                    .map(paciente -> List.of(EntidadMapper.aResponse(paciente)))
                    .orElseGet(List::of);
        }
        return pacienteRepository.findAll(Sort.by("nombre")).stream()
                .map(EntidadMapper::aResponse)
                .toList();
    }

    public PacienteResponse obtener(Long id) {
        return EntidadMapper.aResponse(buscarEntidad(id));
    }

    public List<CitaResponse> historialCitas(Long pacienteId) {
        buscarEntidad(pacienteId);
        return citaRepository.findByPacienteIdOrderByFechaDescHoraDesc(pacienteId).stream()
                .map(EntidadMapper::aResponse)
                .toList();
    }

    @Transactional
    public PacienteResponse crear(PacienteRequest request) {
        String documento = request.documento().trim();
        String correo = request.correo().trim().toLowerCase();
        if (pacienteRepository.existsByDocumento(documento)) {
            throw new ConflictoException("Ya existe un paciente con el documento " + documento);
        }
        if (pacienteRepository.existsByCorreoIgnoreCase(correo)) {
            throw new ConflictoException("Ya existe un paciente con el correo " + correo);
        }
        Paciente paciente = new Paciente(request.nombre().trim(), documento, request.telefono().trim(), correo);
        return EntidadMapper.aResponse(pacienteRepository.save(paciente));
    }

    @Transactional
    public PacienteResponse actualizar(Long id, PacienteRequest request) {
        Paciente paciente = buscarEntidad(id);
        String documento = request.documento().trim();
        String correo = request.correo().trim().toLowerCase();
        if (pacienteRepository.existsByDocumentoAndIdNot(documento, id)) {
            throw new ConflictoException("Ya existe otro paciente con el documento " + documento);
        }
        if (pacienteRepository.existsByCorreoIgnoreCaseAndIdNot(correo, id)) {
            throw new ConflictoException("Ya existe otro paciente con el correo " + correo);
        }
        paciente.setNombre(request.nombre().trim());
        paciente.setDocumento(documento);
        paciente.setTelefono(request.telefono().trim());
        paciente.setCorreo(correo);
        return EntidadMapper.aResponse(paciente);
    }

    @Transactional
    public void eliminar(Long id) {
        Paciente paciente = buscarEntidad(id);
        if (citaRepository.existsByPacienteId(id)) {
            throw new ConflictoException(
                    "El paciente tiene citas registradas; no se elimina para conservar su historial");
        }
        pacienteRepository.delete(paciente);
    }

    private Paciente buscarEntidad(Long id) {
        return pacienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Paciente", id));
    }
}
