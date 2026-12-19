package com.sursalud.citas.model;

/**
 * Ciclo de vida de una cita medica.
 * PROGRAMADA: creada por el paciente o la administracion.
 * CONFIRMADA: confirmada por el paciente o el medico.
 * ATENDIDA: la consulta se realizo.
 * CANCELADA: anulada; libera el horario del medico.
 * NO_ASISTIO: el paciente no se presento.
 */
public enum EstadoCita {
    PROGRAMADA,
    CONFIRMADA,
    ATENDIDA,
    CANCELADA,
    NO_ASISTIO;

    /** Estados que ocupan el horario del medico. */
    public boolean ocupaHorario() {
        return this == PROGRAMADA || this == CONFIRMADA;
    }

    /** Estados finales que ya no admiten cambios. */
    public boolean esFinal() {
        return this == ATENDIDA || this == CANCELADA || this == NO_ASISTIO;
    }
}
