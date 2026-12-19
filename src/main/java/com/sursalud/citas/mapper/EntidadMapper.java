package com.sursalud.citas.mapper;

import com.sursalud.citas.dto.CitaResponse;
import com.sursalud.citas.dto.MedicoResponse;
import com.sursalud.citas.dto.PacienteResponse;
import com.sursalud.citas.model.Cita;
import com.sursalud.citas.model.Medico;
import com.sursalud.citas.model.Paciente;

/**
 * Convierte entidades JPA en DTO de respuesta. Evita exponer el modelo de persistencia
 * y los problemas de serializacion de relaciones perezosas o ciclicas.
 */
public final class EntidadMapper {

    private EntidadMapper() {
    }

    public static PacienteResponse aResponse(Paciente paciente) {
        return new PacienteResponse(
                paciente.getId(),
                paciente.getNombre(),
                paciente.getDocumento(),
                paciente.getTelefono(),
                paciente.getCorreo());
    }

    public static MedicoResponse aResponse(Medico medico) {
        return new MedicoResponse(
                medico.getId(),
                medico.getNombre(),
                medico.getEspecialidad(),
                medico.getConsultorio(),
                medico.isActivo(),
                medico.getHoraInicioAtencion(),
                medico.getHoraFinAtencion());
    }

    public static CitaResponse aResponse(Cita cita) {
        Paciente paciente = cita.getPaciente();
        Medico medico = cita.getMedico();
        return new CitaResponse(
                cita.getId(),
                cita.getFecha(),
                cita.getHora(),
                cita.getEstado(),
                cita.getMotivo(),
                cita.getFechaRegistro(),
                new CitaResponse.PacienteResumen(paciente.getId(), paciente.getNombre(), paciente.getDocumento()),
                new CitaResponse.MedicoResumen(medico.getId(), medico.getNombre(),
                        medico.getEspecialidad(), medico.getConsultorio()));
    }
}
