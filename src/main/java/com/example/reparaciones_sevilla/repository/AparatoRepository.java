
package com.example.reparaciones_sevilla.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.example.reparaciones_sevilla.model.Aparato;

/**
 * Acceso a datos de Aparato (lado propietario de la relación N:M con Marca).
 */
public interface AparatoRepository extends JpaRepository<Aparato, Long> {

    List<Aparato> findAllByOrderByNombreAsc();

    boolean existsBySlug(String slug);

    @Query("SELECT DISTINCT a FROM Aparato a LEFT JOIN FETCH a.marcas ORDER BY a.nombre ASC")
    List<Aparato> findAllConMarcas();
}
