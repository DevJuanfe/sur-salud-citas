package com.sursalud.citas.controller;

import com.sursalud.citas.dto.CambioEstadoRequest;
import com.sursalud.citas.dto.CitaRequest;
import com.sursalud.citas.dto.CitaResponse;
import com.sursalud.citas.exception.ErrorResponse;
import com.sursalud.citas.model.EstadoCita;
import com.sursalud.citas.service.CitaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

/**
 * Endpoints REST de citas: solicitar, consultar, reprogramar, cambiar estado y cancelar.
 */
@RestController
@RequestMapping("/citas")
@Tag(name = "Citas", description = "Agendamiento de citas sin duplicidad")
public class CitaController {

    private final CitaService citaService;

    public CitaController(CitaService citaService) {
        this.citaService = citaService;
    }

    @GetMapping
    @Operation(summary = "Consultar citas", description = "Filtros opcionales combinables por paciente, medico, fecha y estado")
    public List<CitaResponse> listar(
            @Parameter(description = "Id del paciente") @RequestParam(required = false) Long pacienteId,
            @Parameter(description = "Id del medico") @RequestParam(required = false) Long medicoId,
            @Parameter(description = "Fecha yyyy-MM-dd")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
            @Parameter(description = "Estado de la cita") @RequestParam(required = false) EstadoCita estado) {
        return citaService.listar(pacienteId, medicoId, fecha, estado);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar una cita por id")
    @ApiResponse(responseCode = "200", description = "Cita encontrada")
    @ApiResponse(responseCode = "404", description = "Cita inexistente",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public CitaResponse obtener(@PathVariable Long id) {
        return citaService.obtener(id);
    }

    @PostMapping
    @Operation(summary = "Crear cita (solicitar)",
            description = "Valida que el medico este activo, que la hora este dentro de su franja y alineada a bloques, "
                    + "que sea futura y que ni el medico ni el paciente tengan otra cita en la misma fecha y hora")
    @ApiResponse(responseCode = "201", description = "Cita creada en estado PROGRAMADA")
    @ApiResponse(responseCode = "404", description = "Paciente o medico inexistente",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "409", description = "Horario ocupado (cita duplicada)",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "422", description = "Regla de agenda incumplida",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<CitaResponse> crear(@Valid @RequestBody CitaRequest request) {
        CitaResponse creada = citaService.crear(request);
        URI ubicacion = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(creada.id()).toUri();
        return ResponseEntity.created(ubicacion).body(creada);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar (reprogramar) cita", description = "Cambia fecha, hora, medico o motivo aplicando las mismas reglas de la creacion")
    public CitaResponse reprogramar(@PathVariable Long id, @Valid @RequestBody CitaRequest request) {
        return citaService.reprogramar(id, request);
    }

    @PatchMapping("/{id}/estado")
    @Operation(summary = "Cambiar estado de la cita", description = "CONFIRMADA, ATENDIDA, NO_ASISTIO o CANCELADA")
    public CitaResponse cambiarEstado(@PathVariable Long id, @Valid @RequestBody CambioEstadoRequest request) {
        return citaService.cambiarEstado(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Cancelar cita",
            description = "Borrado logico: la cita pasa a CANCELADA, libera el horario y se conserva en el historial")
    @ApiResponse(responseCode = "200", description = "Cita cancelada")
    @ApiResponse(responseCode = "409", description = "La cita ya estaba en un estado final",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public CitaResponse cancelar(@PathVariable Long id) {
        return citaService.cancelar(id);
    }

    @DeleteMapping("/{id}/definitivo")
    @Operation(summary = "Eliminar definitivamente una cita cancelada (administracion)",
            description = "Borrado fisico del registro; solo aplica a citas en estado CANCELADA")
    @ApiResponse(responseCode = "204", description = "Cita eliminada de la base de datos")
    public ResponseEntity<Void> eliminarDefinitivo(@PathVariable Long id) {
        citaService.eliminarDefinitivo(id);
        return ResponseEntity.noContent().build();
    }
}
