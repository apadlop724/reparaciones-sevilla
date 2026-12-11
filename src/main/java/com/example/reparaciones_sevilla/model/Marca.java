
package com.example.reparaciones_sevilla.model;

import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidad Marca (lado inverso de la relación N:M con Aparato).
 */
@Entity
@Table(name = "marcas")
@Getter
@Setter
@NoArgsConstructor
public class Marca {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    @Column(name = "slug", nullable = false, unique = true, length = 100)
    private String slug;

    @Column(name = "texto_marca", columnDefinition = "TEXT")
    private String textoMarca;

    @Column(name = "imagen", length = 100)
    private String imagen = "generico.jpg";

    // // FetchType.LAZY le indica a Hibernate que no cargue los datos de una relación hasta que el código los pida (por ejemplo, averia.getUsuario().getNombre() o usuario.getAverias()
    @ManyToMany(mappedBy = "marcas", fetch = FetchType.LAZY) // muchas marcas pueden tener mchos aparatos
    // // he usado Set (HashSet) en vez de List: con relaciones @ManyToMany, Set evita duplicados y previene problemas de rendimiento que Hibernate
    //    // puede dar con List en colecciones múltiples.
    private Set<Aparato> aparatos = new HashSet<>();
}
