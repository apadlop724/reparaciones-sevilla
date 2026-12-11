
package com.example.reparaciones_sevilla.dto;

/**
 * DTO de salida para listar usuarios indicando cuántas averías hijas tienen asociadas.
 * * Permite identificar qué usuarios tienen hijos (y fallarán al borrarse
 *  * por integridad referencial) frente a las averias vacías que sí pueden eliminarse.
 */


public record UsuarioResumenDto(
        Long idUsuario,
        String nombre,
        String telefono,
        String email,
        boolean esAdmin,
        int totalAverias) {
}
