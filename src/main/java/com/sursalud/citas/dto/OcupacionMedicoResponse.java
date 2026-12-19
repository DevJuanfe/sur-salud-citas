package com.sursalud.citas.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Indicador de ocupacion de la agenda de un medico en una fecha.
 */
@Schema(description = "Ocupacion de la agenda de un medico")
public record OcupacionMedicoResponse(
        Long medicoId,
        String medico,
        String especialidad,
        boolean activo,
        int cuposTotales,
        int cuposOcupados,
        int cuposLibres,
        double porcentajeOcupacion
) {
}
