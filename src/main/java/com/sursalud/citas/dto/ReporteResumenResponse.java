package com.sursalud.citas.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;
import java.util.Map;

/**
 * Reporte administrativo consolidado para un rango de fechas.
 */
@Schema(description = "Reporte administrativo de citas")
public record ReporteResumenResponse(
        LocalDate desde,
        LocalDate hasta,
        long totalPacientes,
        long totalMedicos,
        long medicosActivos,
        long totalCitas,
        Map<String, Long> citasPorEstado,
        Map<String, Long> citasPorEspecialidad,
        Map<String, Long> citasPorMedico,
        double tasaCancelacion
) {
}
