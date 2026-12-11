
package com.example.reparaciones_sevilla.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.reparaciones_sevilla.model.Marca;

/**
 * Acceso a datos de Marca (lado inverso de la relación N:M con Aparato).
 */
public interface MarcaRepository extends JpaRepository<Marca, Long> {

    List<Marca> findAllByOrderByNombreAsc();

    boolean existsBySlug(String slug);
}
