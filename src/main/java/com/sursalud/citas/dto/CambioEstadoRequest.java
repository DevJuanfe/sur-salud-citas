package com.sursalud.citas.dto;

import com.sursalud.citas.model.EstadoCita;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

/**
 * Cambio de estado de una cita (confirmar, marcar atendida, no asistio o cancelar).
 */
@Schema(description = "Nuevo estado de la cita")
public record CambioEstadoRequest(
        @Schema(example = "CONFIRMADA")
        @NotNull(message = "El estado es obligatorio")
        EstadoCita estado
) {
}
