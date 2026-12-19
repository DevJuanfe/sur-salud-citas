package com.sursalud.citas.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Datos de entrada para registrar o actualizar un paciente.
 */
@Schema(description = "Datos para registrar o actualizar un paciente")
public record PacienteRequest(

        @Schema(example = "Laura Martinez Rojas")
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 120, message = "El nombre admite maximo 120 caracteres")
        String nombre,

        @Schema(example = "1012345678", description = "Numero de documento, solo digitos (5 a 15)")
        @NotBlank(message = "El documento es obligatorio")
        @Pattern(regexp = "\\d{5,15}", message = "El documento debe contener entre 5 y 15 digitos")
        String documento,

        @Schema(example = "3104567890")
        @NotBlank(message = "El telefono es obligatorio")
        @Pattern(regexp = "\\+?\\d{7,15}", message = "El telefono debe contener entre 7 y 15 digitos")
        String telefono,

        @Schema(example = "laura.martinez@correo.com")
        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El correo no tiene un formato valido")
        @Size(max = 120, message = "El correo admite maximo 120 caracteres")
        String correo
) {
}
