package com.sursalud.citas.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.sursalud.citas.model.EstadoCita;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Representacion de una cita con los datos resumidos de paciente y medico.
 */
@Schema(description = "Cita medica")
public record CitaResponse(
        Long id,
        LocalDate fecha,
        @Schema(type = "string", example = "09:30")
        @JsonFormat(pattern = "HH:mm")
        LocalTime hora,
        EstadoCita estado,
        String motivo,
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        LocalDateTime fechaRegistro,
        PacienteResumen paciente,
        MedicoResumen medico
) {

    @Schema(description = "Datos basicos del paciente")
    public record PacienteResumen(Long id, String nombre, String documento) {
    }

    @Schema(description = "Datos basicos del medico")
    public record MedicoResumen(Long id, String nombre, String especialidad, String consultorio) {
    }
}
