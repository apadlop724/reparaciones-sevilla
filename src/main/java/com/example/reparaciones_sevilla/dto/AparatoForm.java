
package com.example.reparaciones_sevilla.dto;

import java.util.ArrayList;
import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DTO de entrada para alta de Aparato con selección múltiple de Marcas (relación N:M).
 */
@Getter
@Setter
@NoArgsConstructor
public class AparatoForm {

    @NotBlank(message = "El nombre del aparato es obligatorio.")
    @Size(min = 2, max = 100, message = "Debe tener entre 2 y 100 caracteres.")
    private String nombre;

    @NotBlank(message = "El slug es obligatorio.")
    @Size(min = 2, max = 100, message = "Debe tener entre 2 y 100 caracteres.")
    private String slug;

    @Size(max = 1000, message = "El texto específico no puede superar los 1000 caracteres.")
    private String textoEspecifico;

    private List<Long> marcasIds = new ArrayList<>();
}


