
package com.example.reparaciones_sevilla.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.springframework.format.annotation.DateTimeFormat;

import com.example.reparaciones_sevilla.model.EstadoAveria;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DTO de entrada del formulario HTTP para alta y edición de Avería.
 * Separa los datos que envía el navegador de la entidad JPA Averia.
 * el servicio se encarga de resolver la entidad padre en la base de datos.
 */

@Getter
@Setter
@NoArgsConstructor
public class AveriaForm {

    @NotNull(message = "Debes seleccionar un cliente.")
    private Long idUsuario;

    @NotBlank(message = "El electrodoméstico es obligatorio.")
    @Size(min = 2, max = 50, message = "Debe tener entre 2 y 50 caracteres.")
    private String electrodomestico;

    @Size(max = 50, message = "La marca no puede superar los 50 caracteres.")
    private String marca;

    @NotBlank(message = "Describe brevemente la avería.")
    @Size(max = 1000, message = "La descripción no puede superar los 1000 caracteres.")
    private String descripcionAveria;

    @Size(max = 1000, message = "La solución no puede superar los 1000 caracteres.")
    private String solucion;

    @NotNull(message = "El coste es obligatorio.")
    @DecimalMin(value = "0.00", message = "El coste no puede ser negativo.")
    @Digits(integer = 8, fraction = 2, message = "Máximo 8 cifras enteras y 2 decimales.")
    private BigDecimal coste = BigDecimal.ZERO;

    @NotNull(message = "El importe es obligatorio.")
    @DecimalMin(value = "0.00", message = "El importe no puede ser negativo.")
    @Digits(integer = 8, fraction = 2, message = "Máximo 8 cifras enteras y 2 decimales.")
    private BigDecimal importe = BigDecimal.ZERO;

    @NotNull(message = "El estado es obligatorio.")
    private EstadoAveria estado = EstadoAveria.PENDIENTE;

    @NotNull(message = "La fecha es obligatoria.")
    @PastOrPresent(message = "La fecha no puede ser futura.")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm") // formato de fecha año-mes-dia y hora:min
    private LocalDateTime fecha = LocalDateTime.now().withSecond(0).withNano(0);
}
