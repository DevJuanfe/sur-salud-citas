package com.sursalud.citas.controller;

import com.sursalud.citas.dto.OcupacionMedicoResponse;
import com.sursalud.citas.dto.ReporteResumenResponse;
import com.sursalud.citas.service.ReporteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

/**
 * Endpoints de reportes para la administracion de la clinica.
 */
@RestController
@RequestMapping("/reportes")
@Tag(name = "Reportes", description = "Control centralizado para la administracion")
public class ReporteController {

    private final ReporteService reporteService;

    public ReporteController(ReporteService reporteService) {
        this.reporteService = reporteService;
    }

    @GetMapping("/resumen")
    @Operation(summary = "Reporte consolidado de citas",
            description = "Totales, citas por estado, especialidad y medico, y tasa de cancelacion. Por defecto, el mes en curso")
    public ReporteResumenResponse resumen(
            @Parameter(description = "Fecha inicial yyyy-MM-dd")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @Parameter(description = "Fecha final yyyy-MM-dd")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return reporteService.resumen(desde, hasta);
    }

    @GetMapping("/ocupacion")
    @Operation(summary = "Ocupacion de agendas", description = "Cupos totales, ocupados y libres por medico en una fecha (por defecto, hoy)")
    public List<OcupacionMedicoResponse> ocupacion(
            @Parameter(description = "Fecha yyyy-MM-dd")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return reporteService.ocupacion(fecha);
    }
}
