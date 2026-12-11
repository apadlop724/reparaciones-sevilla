
package com.example.reparaciones_sevilla.model;

import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidad Aparato (lado propietario de la relación N:M con Marca).
 * Genera la tabla intermedia aparato_marca sin crear una entidad adicional
 * porque la asociación o tabla intermedia no tiene columnas o atributos propios.
 */
@Entity
@Table(name = "aparatos")
@Getter
@Setter
@NoArgsConstructor
public class Aparato {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    @Column(name = "slug", nullable = false, unique = true, length = 100)
    private String slug;

    @Column(name = "texto_especifico", columnDefinition = "TEXT")
    private String textoEspecifico;

    @Column(name = "imagen", length = 100)
    private String imagen = "EleGeneric.JPG";

    @Column(name = "texto_servicios", columnDefinition = "TEXT")
    private String textoServicios;

    @Column(name = "imagen_reparando", length = 100)
    private String imagenReparando;

    @Column(name = "imagen_aparato", length = 100)
    private String imagenAparato;

    // FetchType.LAZY le indica a Hibernate que no cargue los datos de una relación hasta que el código los pida (por ejemplo, averia.getUsuario().getNombre() o usuario.getAverias()
    @ManyToMany(fetch = FetchType.LAZY) // muchos aparatos pueden tener muchas marcas, genera la tabla intermedia aparato_marca con los id de aparato y marca
    @JoinTable(
            name = "aparato_marca",
            joinColumns = @JoinColumn(name = "aparato_id"),
            inverseJoinColumns = @JoinColumn(name = "marca_id")
    )
    // he usado Set (HashSet) en vez de List: con relaciones @ManyToMany, Set evita duplicados y previene problemas de rendimiento que Hibernate
    // puede dar con List en colecciones múltiples.
    private Set<Marca> marcas = new HashSet<>();
}
