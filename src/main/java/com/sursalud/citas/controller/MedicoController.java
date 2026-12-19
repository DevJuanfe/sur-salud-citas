package com.sursalud.citas.controller;

import com.sursalud.citas.dto.CitaResponse;
import com.sursalud.citas.dto.DisponibilidadRequest;
import com.sursalud.citas.dto.HorariosDisponiblesResponse;
import com.sursalud.citas.dto.MedicoRequest;
import com.sursalud.citas.dto.MedicoResponse;
import com.sursalud.citas.dto.PacienteResponse;
import com.sursalud.citas.exception.ErrorResponse;
import com.sursalud.citas.service.MedicoService;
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
 * Endpoints REST de medicos: CRUD, disponibilidad, agenda y pacientes.
 */
@RestController
@RequestMapping("/medicos")
@Tag(name = "Medicos", description = "Gestion de medicos, disponibilidad y agenda")
public class MedicoController {

    private final MedicoService medicoService;

    public MedicoController(MedicoService medicoService) {
        this.medicoService = medicoService;
    }

    @GetMapping
    @Operation(summary = "Consultar medicos", description = "Lista los medicos; permite filtrar por especialidad y por estado activo")
    public List<MedicoResponse> listar(
            @Parameter(description = "Texto contenido en la especialidad", example = "pediatria")
            @RequestParam(required = false) String especialidad,
            @Parameter(description = "true para listar solo medicos activos")
            @RequestParam(required = false) Boolean activos) {
        return medicoService.listar(especialidad, activos);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar un medico por id")
    @ApiResponse(responseCode = "200", description = "Medico encontrado")
    @ApiResponse(responseCode = "404", description = "Medico inexistente",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public MedicoResponse obtener(@PathVariable Long id) {
        return medicoService.obtener(id);
    }

    @PostMapping
    @Operation(summary = "Crear medico")
    @ApiResponse(responseCode = "201", description = "Medico registrado")
    @ApiResponse(responseCode = "422", description = "Franja de atencion invalida",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<MedicoResponse> crear(@Valid @RequestBody MedicoRequest request) {
        MedicoResponse creado = medicoService.crear(request);
        URI ubicacion = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(creado.id()).toUri();
        return ResponseEntity.created(ubicacion).body(creado);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar medico")
    public MedicoResponse actualizar(@PathVariable Long id, @Valid @RequestBody MedicoRequest request) {
        return medicoService.actualizar(id, request);
    }

    @PatchMapping("/{id}/disponibilidad")
    @Operation(summary = "Administrar disponibilidad", description = "Activa o inactiva al medico y ajusta su franja diaria de atencion")
    public MedicoResponse actualizarDisponibilidad(@PathVariable Long id,
                                                   @Valid @RequestBody DisponibilidadRequest request) {
        return medicoService.actualizarDisponibilidad(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar medico", description = "Solo si no tiene citas; en caso contrario debe inactivarse")
    @ApiResponse(responseCode = "204", description = "Medico eliminado")
    @ApiResponse(responseCode = "409", description = "El medico tiene citas registradas",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        medicoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/agenda")
    @Operation(summary = "Visualizar agenda del medico", description = "Citas del medico en una fecha (por defecto, hoy)")
    public List<CitaResponse> agenda(
            @PathVariable Long id,
            @Parameter(description = "Fecha yyyy-MM-dd", example = "2027-02-15")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return medicoService.agenda(id, fecha);
    }

    @GetMapping("/{id}/horarios-disponibles")
    @Operation(summary = "Horarios libres del medico", description = "Bloques disponibles para agendar en una fecha (por defecto, hoy)")
    public HorariosDisponiblesResponse horariosDisponibles(
            @PathVariable Long id,
            @Parameter(description = "Fecha yyyy-MM-dd", example = "2027-02-15")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return medicoService.horariosDisponibles(id, fecha);
    }

    @GetMapping("/{id}/pacientes")
    @Operation(summary = "Consultar pacientes del medico", description = "Pacientes que tienen o han tenido citas con el medico")
    public List<PacienteResponse> pacientes(@PathVariable Long id) {
        return medicoService.pacientesAtendidos(id);
    }
}
