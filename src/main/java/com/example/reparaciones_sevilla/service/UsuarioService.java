
package com.example.reparaciones_sevilla.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.reparaciones_sevilla.dto.UsuarioForm;
import com.example.reparaciones_sevilla.dto.UsuarioResumenDto;
import com.example.reparaciones_sevilla.exception.RecursoNoEncontradoException;
import com.example.reparaciones_sevilla.model.Usuario;
import com.example.reparaciones_sevilla.repository.UsuarioRepository;

/**
 * Capa de Servicio para la gestión de Usuario (entidad padre en la relación 1:N).
 * Centraliza las transacciones (@Transactional) y las comprobaciones previas
 * antes de delegar en el repositorio.
 */


@Service
@Transactional(readOnly = true)
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    /**
     * Devuelve todos los usuarios ordenadas por nombre, contando cuántas averías tiene cada uno, o comprueban si un teléfono ya está registrado.
     */
    public List<Usuario> listarParaSelector() {
        return usuarioRepository.findAllByOrderByNombreAsc();
    }

    public List<UsuarioResumenDto> listarConTotalAverias() {
        return usuarioRepository.findAllConAveriasOrdenados().stream()
                .map(u -> new UsuarioResumenDto(
                        u.getIdUsuario(),
                        u.getNombre(),
                        u.getTelefono(),
                        u.getEmail(),
                        u.isEsAdmin(),
                        u.getAverias().size()))
                .toList();
    }

    public boolean existeTelefono(String telefono) {
        return telefono != null && usuarioRepository.existsByTelefono(telefono.trim());
    }

    /*
    * Inserta un nuevo usuario
     */
    @Transactional
    public Usuario crear(UsuarioForm form) {
        Usuario u = new Usuario();
        u.setNombre(form.getNombre().trim());
        u.setDireccion(limpiarOpcional(form.getDireccion()));
        u.setTelefono(form.getTelefono().trim());
        u.setMovil(limpiarOpcional(form.getMovil()));
        u.setEmail(limpiarOpcional(form.getEmail()));
        u.setPassword("");
        u.setEsAdmin(form.isEsAdmin());
        u.setMensaje(limpiarOpcional(form.getMensaje()));
        return usuarioRepository.save(u);
    }

    /**
     * Intenta eliminar el usuario. Si tiene averías asociadas, MariaDB lanza una
     * restricción de clave foránea que Spring traduce a DataIntegrityViolationException
     * y GlobalExceptionHandler captura devolviendo HTTP 409.
     */
    @Transactional
    public void eliminar(Long idUsuario) {
        Usuario usuario = usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe el usuario con ID " + idUsuario));
        usuarioRepository.delete(usuario);
        usuarioRepository.flush();
    }

    private String limpiarOpcional(String valor) {
        return (valor == null || valor.isBlank()) ? null : valor.trim();
    }
}
