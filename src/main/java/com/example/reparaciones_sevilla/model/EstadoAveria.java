package com.example.reparaciones_sevilla.model;

/**
 * Enun con los estados posibles de una avería en el flujo del taller.
 * Se persiste como texto mediante @Enumerated(EnumType.STRING).
 */
public enum EstadoAveria {
    PENDIENTE,
    EN_CURSO,
    REPARADO,
    NULO
}
