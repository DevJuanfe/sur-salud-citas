package com.sursalud.citas.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.time.LocalTime;

/**
 * Permite al medico o a la administracion activar, inactivar o cambiar la franja de atencion.
 * Las horas son opcionales: si se omiten se conserva la franja actual.
 */
@Schema(description = "Actualizacion de la disponibilidad de un medico")
public record DisponibilidadRequest(

        @Schema(example = "true")
        @NotNull(message = "Debe indicar si el medico esta activo")
        Boolean activo,

        @Schema(type = "string", example = "08:00", nullable = true)
        @JsonFormat(pattern = "HH:mm")
        LocalTime horaInicioAtencion,

        @Schema(type = "string", example = "16:00", nullable = true)
        @JsonFormat(pattern = "HH:mm")
        LocalTime horaFinAtencion
) {
}
