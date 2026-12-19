package com.sursalud.citas.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalTime;

/**
 * Representacion de un medico expuesta por la API.
 */
@Schema(description = "Medico registrado con su disponibilidad")
public record MedicoResponse(
        Long id,
        String nombre,
        String especialidad,
        String consultorio,
        boolean activo,
        @Schema(type = "string", example = "07:00")
        @JsonFormat(pattern = "HH:mm")
        LocalTime horaInicioAtencion,
        @Schema(type = "string", example = "13:00")
        @JsonFormat(pattern = "HH:mm")
        LocalTime horaFinAtencion
) {
}
