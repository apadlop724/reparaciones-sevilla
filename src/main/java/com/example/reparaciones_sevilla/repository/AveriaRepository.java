
package com.example.reparaciones_sevilla.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.reparaciones_sevilla.model.Averia;
import com.example.reparaciones_sevilla.model.EstadoAveria;

/**
 * Acceso a datos de Averia mediante Spring Data JPA.
 * Combina Derived Queries y @Query JPQL con paginación y countQuery explícito
 * para evitar problemas N+1 con open-in-view=false.
 */
public interface AveriaRepository extends JpaRepository<Averia, Long> {

    // Derived Query para contar averías por estado (útil para resúmenes o filtros rápidos).
    long countByEstado(EstadoAveria estado);

    // Derived Query para comprobar si un usuario tiene averías asociadas.
    boolean existsByUsuario_IdUsuario(Long idUsuario);

    // Consulta JPQL filtrada por texto parcial (electrodoméstico, marca o descripción),
    // estado opcional y usuario opcional, haciendo JOIN con usuario en una sola consulta.
    @Query(
            value = """
                    SELECT a FROM Averia a
                    JOIN a.usuario u
                    WHERE (:texto IS NULL OR :texto = ''
                           OR LOWER(a.electrodomestico) LIKE LOWER(CONCAT('%', :texto, '%'))
                           OR LOWER(a.marca) LIKE LOWER(CONCAT('%', :texto, '%'))
                           OR LOWER(a.descripcionAveria) LIKE LOWER(CONCAT('%', :texto, '%')))
                      AND (:estado IS NULL OR a.estado = :estado)
                      AND (:idUsuario IS NULL OR u.idUsuario = :idUsuario)
                    """,
            countQuery = """
                    SELECT COUNT(a) FROM Averia a
                    JOIN a.usuario u
                    WHERE (:texto IS NULL OR :texto = ''
                           OR LOWER(a.electrodomestico) LIKE LOWER(CONCAT('%', :texto, '%'))
                           OR LOWER(a.marca) LIKE LOWER(CONCAT('%', :texto, '%'))
                           OR LOWER(a.descripcionAveria) LIKE LOWER(CONCAT('%', :texto, '%')))
                      AND (:estado IS NULL OR a.estado = :estado)
                      AND (:idUsuario IS NULL OR u.idUsuario = :idUsuario)
                    """
    )

    /**
     * [CHECKLIST DE DEPURACIÓN — Repositorio y acceso a datos]
     * - [x] Pila observada: Spring Data JPA -> Hibernate ORM -> JDBC Driver (MariaDB/MySQL).
     * - [x] Consola SQL (show-sql=true): listado paginado sin N+1 (SELECT con JOIN + SELECT COUNT).
     * - [x] Comprobado que filtros y ordenación conservan totalElements y totalPages.
     */
    Page<Averia> buscarFiltradas(
            @Param("texto") String texto,
            @Param("estado") EstadoAveria estado,
            @Param("idUsuario") Long idUsuario,
            Pageable pageable);
}
