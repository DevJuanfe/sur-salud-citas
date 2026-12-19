package com.sursalud.citas.dto;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;
import java.util.List;

/**
 * Bloques libres de un medico en una fecha determinada (horas en formato HH:mm).
 */
@Schema(description = "Horarios libres de un medico para una fecha")
public record HorariosDisponiblesResponse(
        Long medicoId,
        String medico,
        String especialidad,
        LocalDate fecha,
        int duracionMinutos,
        @ArraySchema(schema = @Schema(type = "string", example = "08:30"))
        List<String> horarios
) {
}
