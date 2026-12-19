package com.sursalud.citas.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalTime;

/**
 * Datos de entrada para registrar o actualizar un medico.
 */
@Schema(description = "Datos para registrar o actualizar un medico")
public record MedicoRequest(

        @Schema(example = "Andres Felipe Gomez")
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 120, message = "El nombre admite maximo 120 caracteres")
        String nombre,

        @Schema(example = "Medicina General")
        @NotBlank(message = "La especialidad es obligatoria")
        @Size(max = 80, message = "La especialidad admite maximo 80 caracteres")
        String especialidad,

        @Schema(example = "C-101")
        @NotBlank(message = "El consultorio es obligatorio")
        @Size(max = 20, message = "El consultorio admite maximo 20 caracteres")
        String consultorio,

        @Schema(type = "string", example = "07:00", description = "Inicio de la franja de atencion (HH:mm)")
        @JsonFormat(pattern = "HH:mm")
        @NotNull(message = "La hora de inicio de atencion es obligatoria")
        LocalTime horaInicioAtencion,

        @Schema(type = "string", example = "13:00", description = "Fin de la franja de atencion (HH:mm)")
        @JsonFormat(pattern = "HH:mm")
        @NotNull(message = "La hora de fin de atencion es obligatoria")
        LocalTime horaFinAtencion,

        @Schema(example = "true", description = "Opcional. Si se omite el medico queda activo")
        Boolean activo
) {
}
