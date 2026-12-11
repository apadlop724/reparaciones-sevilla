
package com.example.reparaciones_sevilla.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.example.reparaciones_sevilla.model.EstadoAveria;

/**
 * DTO de salida (solo lectura) para mostrar cada fila en el listado paginado de averias.
 *
 * ¿Por qué un record en lugar de pasar directamente la entidad Averia a la vista?
 * 1. Con spring.jpa.open-in-view=false, la sesión de Hibernate se cierra al salir del servicio.
 *    Si pasáramos la entidad Averia con usuario en FetchType.LAZY, Thymeleaf fallaría con
 *    LazyInitializationException al leer averia.getUsuario().getNombre().
 * 2. Al proyectar directamente estos campos desde JPQL, Hibernate ejecuta un único SELECT con JOIN
 *    en lugar de lanzar consultas N+1 por cada fila.
 * 3. Prepara la arquitectura para futuras APIs REST: el mismo Page<AveriaListadoDto> podrá
 *    devolverse como JSON desde un @RestController sin exponer entidades ni sufrir ciclos infinitos.
 */
public record AveriaListadoDto(
        Long idAveria,
        Long idUsuario,
        String nombreUsuario,
        String telefonoUsuario,
        String electrodomestico,
        String marca,
        String descripcionAveria,
        BigDecimal coste,
        BigDecimal importe,
        EstadoAveria estado,
        LocalDateTime fecha) {
}
