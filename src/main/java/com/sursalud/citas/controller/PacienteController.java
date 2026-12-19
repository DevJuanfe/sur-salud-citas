package com.sursalud.citas.controller;

import com.sursalud.citas.dto.CitaResponse;
import com.sursalud.citas.dto.PacienteRequest;
import com.sursalud.citas.dto.PacienteResponse;
import com.sursalud.citas.exception.ErrorResponse;
import com.sursalud.citas.service.PacienteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * Endpoints REST de pacientes. El controlador solo recibe, valida y delega en la capa de servicio.
 */
@RestController
@RequestMapping("/pacientes")
@Tag(name = "Pacientes", description = "Registro y consulta de pacientes e historial de citas")
public class PacienteController {

    private final PacienteService pacienteService;

    public PacienteController(PacienteService pacienteService) {
        this.pacienteService = pacienteService;
    }

    @GetMapping
    @Operation(summary = "Consultar pacientes", description = "Lista todos los pacientes o filtra por numero de documento")
    public List<PacienteResponse> listar(
            @Parameter(description = "Documento exacto del paciente", example = "1012345678")
            @RequestParam(required = false) String documento) {
        return pacienteService.listar(documento);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar un paciente por id")
    @ApiResponse(responseCode = "200", description = "Paciente encontrado")
    @ApiResponse(responseCode = "404", description = "Paciente inexistente",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public PacienteResponse obtener(@PathVariable Long id) {
        return pacienteService.obtener(id);
    }

    @GetMapping("/{id}/citas")
    @Operation(summary = "Historial de citas del paciente", description = "Todas las citas del paciente, de la mas reciente a la mas antigua")
    public List<CitaResponse> historial(@PathVariable Long id) {
        return pacienteService.historialCitas(id);
    }

    @PostMapping
    @Operation(summary = "Crear paciente (registro)")
    @ApiResponse(responseCode = "201", description = "Paciente registrado")
    @ApiResponse(responseCode = "400", description = "Datos invalidos",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "409", description = "Documento o correo ya registrado",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<PacienteResponse> crear(@Valid @RequestBody PacienteRequest request) {
        PacienteResponse creado = pacienteService.crear(request);
        URI ubicacion = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(creado.id()).toUri();
        return ResponseEntity.created(ubicacion).body(creado);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar paciente")
    public PacienteResponse actualizar(@PathVariable Long id, @Valid @RequestBody PacienteRequest request) {
        return pacienteService.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar paciente", description = "Solo se permite si el paciente no tiene citas, para conservar el historial")
    @ApiResponse(responseCode = "204", description = "Paciente eliminado")
    @ApiResponse(responseCode = "409", description = "El paciente tiene citas registradas",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        pacienteService.eliminar(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
