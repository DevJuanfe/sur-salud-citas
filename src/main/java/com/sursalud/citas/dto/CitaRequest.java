package com.sursalud.citas.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Datos de entrada para solicitar o reprogramar una cita.
 */
@Schema(description = "Datos para solicitar o reprogramar una cita")
public record CitaRequest(

        @Schema(type = "string", example = "2027-02-15", description = "Fecha de la cita (yyyy-MM-dd)")
        @NotNull(message = "La fecha es obligatoria")
        @FutureOrPresent(message = "La fecha no puede estar en el pasado")
        LocalDate fecha,

        @Schema(type = "string", example = "09:30", description = "Hora de la cita (HH:mm), alineada a bloques de 30 minutos")
        @JsonFormat(pattern = "HH:mm")
        @NotNull(message = "La hora es obligatoria")
        LocalTime hora,

        @Schema(example = "Control de presion arterial")
        @Size(max = 255, message = "El motivo admite maximo 255 caracteres")
        String motivo,

        @Schema(example = "1")
        @NotNull(message = "El paciente es obligatorio")
        @Positive(message = "El id del paciente debe ser positivo")
        Long pacienteId,

        @Schema(example = "1")
        @NotNull(message = "El medico es obligatorio")
        @Positive(message = "El id del medico debe ser positivo")
        Long medicoId
) {
}
