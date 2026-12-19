package com.sursalud.citas.exception;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.OffsetDateTime;
import java.util.Map;

/**
 * Estructura uniforme de error devuelta por toda la API.
 */
@Schema(description = "Respuesta de error estandar")
public record ErrorResponse(
        OffsetDateTime timestamp,
        int status,
        String error,
        String mensaje,
        String ruta,
        Map<String, String> detalles
) {
}
