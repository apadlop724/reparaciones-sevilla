
package com.example.reparaciones_sevilla.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DTO de entrada para dar de alta usuarios (entidad padre).
 */
@Getter
@Setter
@NoArgsConstructor
public class UsuarioForm {

    @NotBlank(message = "El nombre es obligatorio.")
    @Size(min = 2, max = 100, message = "El nombre debe tener entre 2 y 100 caracteres.")
    private String nombre;

    @Size(max = 150, message = "La dirección no puede superar los 150 caracteres.")
    private String direccion;

    @NotBlank(message = "El teléfono es obligatorio.")
    @Pattern(regexp = "^[0-9+\\s-]{7,20}$", message = "Teléfono no válido.")
    private String telefono;

    @Pattern(regexp = "^$|^[0-9+\\s-]{7,20}$", message = "Móvil no válido.")
    private String movil;

    @Email(message = "Correo electrónico no válido.")
    @Size(max = 100, message = "El email no puede superar los 100 caracteres.")
    private String email;

    private boolean esAdmin;

    @Size(max = 500, message = "El mensaje no puede superar los 500 caracteres.")
    private String mensaje;
}
