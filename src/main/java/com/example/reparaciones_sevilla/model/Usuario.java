package com.example.reparaciones_sevilla.model;


import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidad padre de la relación 1:N con Averia.
 *
 * No lleva CascadeType.REMOVE en @OneToMany para que la base de datos impida
 * borrar un usuario que tenga averías asociadas (provocando DataIntegrityViolationException -> 409).
 */
@Entity
@Table(name = "usuario")
@Getter
@Setter
@NoArgsConstructor
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario")
    private Long idUsuario;

    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    @Column(name = "direccion", length = 150)
    private String direccion;

    @Column(name = "telefono", nullable = false, unique = true, length = 20)
    private String telefono;

    @Column(name = "movil", length = 20)
    private String movil;

    @Column(name = "email", length = 100)
    private String email;

    @Column(name = "password", length = 255)
    private String password;

    @Column(name = "es_admin", nullable = false)
    private boolean esAdmin;

    @Column(name = "mensaje", columnDefinition = "TEXT")
    private String mensaje;

    // mappedBy apunta al atributo "usuario" en la tabla Averia; inicializada vacía para evitar nulls.
    @OneToMany(mappedBy = "usuario", fetch = FetchType.LAZY) //un usuario yiene muchas averias 1:N
    private List<Averia> averias = new ArrayList<>();
}
