package com.example.reparaciones_sevilla.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidad principal vinculada a un Usuario (relación N:1 / 1:N).
 *
 * Averia es el lado propietario de la relación porque contiene la clave
 * foránea id_usuario. Se configura LAZY para controlar las cargas y evitar N+1.
 * para que los datos relacionados no se traen de la base de datos hasta que se acceden explícitamente, evita traer datos innecesarios
 * en la consulta SQL inicial (ayudando al rendimiento)
 */
@Entity
@Table(name = "averia")
@Getter
@Setter
@NoArgsConstructor
public class Averia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_averia")
    private Long idAveria;

    @ManyToOne(fetch = FetchType.LAZY, optional = false) //muchas averias tiene un usuario N:1
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;

    @Column(name = "electrodomestico", nullable = false, length = 50)
    private String electrodomestico;

    @Column(name = "marca", length = 50)
    private String marca;

    @Column(name = "descripcion_averia", columnDefinition = "TEXT")
    private String descripcionAveria;

    @Column(name = "solucion", columnDefinition = "TEXT")
    private String solucion;

    @Column(name = "coste", nullable = false, precision = 10, scale = 2)
    private BigDecimal coste = BigDecimal.ZERO;

    @Column(name = "importe", nullable = false, precision = 10, scale = 2)
    private BigDecimal importe = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING) //usamos el enun para los cuatro valores posibles
    @Column(name = "estado", nullable = false, length = 30)
    private EstadoAveria estado = EstadoAveria.PENDIENTE;

    @Column(name = "fecha", nullable = false)
    private LocalDateTime fecha = LocalDateTime.now();
}
