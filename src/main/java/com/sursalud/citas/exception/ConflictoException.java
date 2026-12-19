package com.sursalud.citas.exception;

/**
 * Se lanza cuando la operacion choca con el estado actual de los datos (HTTP 409),
 * por ejemplo una cita duplicada o un documento ya registrado.
 */
public class ConflictoException extends RuntimeException {

    public ConflictoException(String mensaje) {
        super(mensaje);
    }
}
