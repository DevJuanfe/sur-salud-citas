package com.sursalud.citas.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Representacion de un paciente expuesta por la API.
 */
@Schema(description = "Paciente registrado")
public record PacienteResponse(
        Long id,
        String nombre,
        String documento,
        String telefono,
        String correo
) {
}
