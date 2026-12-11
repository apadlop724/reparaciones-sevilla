
package com.example.reparaciones_sevilla.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.example.reparaciones_sevilla.model.Usuario;

/**
 * Acceso a datos de la entidad padre Usuario.
 */
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    // Derived Query para cargar opciones ordenadas alfabéticamente en selectores (<select>).
    List<Usuario> findAllByOrderByNombreAsc();

    // Derived Query para comprobar duplicados de teléfono antes de guardar.
    boolean existsByTelefono(String telefono);

    // Consulta JPQL con LEFT JOIN para listar usuarios y poder mostrar cuántos hijos tienen
    // sin disparar una consulta extra por cada fila.
    @Query("SELECT DISTINCT u FROM Usuario u LEFT JOIN FETCH u.averias ORDER BY u.nombre ASC")
    List<Usuario> findAllConAveriasOrdenados();
}

