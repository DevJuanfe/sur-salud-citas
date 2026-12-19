package com.sursalud.citas.exception;

/**
 * Se lanza cuando la solicitud es valida en formato pero incumple una regla del negocio (HTTP 422),
 * por ejemplo una cita fuera de la franja de atencion del medico.
 */
public class ReglaNegocioException extends RuntimeException {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
