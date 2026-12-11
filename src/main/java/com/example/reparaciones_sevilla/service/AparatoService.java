
package com.example.reparaciones_sevilla.service;

import java.util.HashSet;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.reparaciones_sevilla.dto.AparatoForm;
import com.example.reparaciones_sevilla.model.Aparato;
import com.example.reparaciones_sevilla.model.Marca;
import com.example.reparaciones_sevilla.repository.AparatoRepository;
import com.example.reparaciones_sevilla.repository.MarcaRepository;

/**
 * Servicio para gestionar Aparato y su asociación N:M con Marca.
 */
@Service
@Transactional(readOnly = true)
public class AparatoService {

    private final AparatoRepository aparatoRepository;
    private final MarcaRepository marcaRepository;

    public AparatoService(AparatoRepository aparatoRepository, MarcaRepository marcaRepository) {
        this.aparatoRepository = aparatoRepository;
        this.marcaRepository = marcaRepository;
    }

    /**
     * Recupera todos los aparatos cargando sus marcas asociadas para evitar
     * consultas adicionales (N+1) o errores de sesión cerrada.
     */
    public List<Aparato> listarTodosConMarcas() {
        return aparatoRepository.findAllConMarcas();
    }

    /**
     * Devuelve el catálogo completo de marcas ordenadas alfabéticamente.
     */
    public List<Marca> listarMarcas() {
        return marcaRepository.findAllByOrderByNombreAsc();
    }

    /**
     * Comprueba si ya existe un aparato registrado con el identificador de URL (slug) indicado.
     */
    public boolean existeSlug(String slug) {
        return slug != null && aparatoRepository.existsBySlug(slug.trim());
    }

    /**
     * Crea y persiste un nuevo aparato, vinculándolo con el conjunto de marcas
     * seleccionadas en el formulario (relación N:M).
     */
    @Transactional
    public Aparato crear(AparatoForm form) {
        Aparato aparato = new Aparato();
        aparato.setNombre(form.getNombre().trim());
        aparato.setSlug(form.getSlug().trim().toLowerCase());
        aparato.setTextoEspecifico(form.getTextoEspecifico());

        if (form.getMarcasIds() != null && !form.getMarcasIds().isEmpty()) {
            List<Marca> marcasSeleccionadas = marcaRepository.findAllById(form.getMarcasIds());
            aparato.setMarcas(new HashSet<>(marcasSeleccionadas));
        }

        return aparatoRepository.save(aparato);
    }
}

