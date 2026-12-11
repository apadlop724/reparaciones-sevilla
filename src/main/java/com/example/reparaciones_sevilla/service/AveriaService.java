
package com.example.reparaciones_sevilla.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.reparaciones_sevilla.dto.AveriaForm;
import com.example.reparaciones_sevilla.dto.AveriaListadoDto;
import com.example.reparaciones_sevilla.exception.RecursoNoEncontradoException;
import com.example.reparaciones_sevilla.model.Averia;
import com.example.reparaciones_sevilla.model.EstadoAveria;
import com.example.reparaciones_sevilla.model.Usuario;
import com.example.reparaciones_sevilla.repository.AveriaRepository;
import com.example.reparaciones_sevilla.repository.UsuarioRepository;

/**
 * Capa de servicio para el CRUD relacional de Averia y sus búsquedas paginadas.
 *
 * Separación MVC: el controlador solo gestiona HTTP, validación web y redirecciones;
 * este servicio encapsula las transacciones y la transformación entre entidades y DTOs.
 *
 * @Transactional(readOnly = true) a nivel de clase delimita las consultas en una
 * transacción de solo lectura. Con spring.jpa.open-in-view=false, la sesión de
 * Hibernate vive únicamente mientras se ejecuta el método del servicio.
 * Por eso es fundamental que:
 * - El listado devuelva Page<AveriaListadoDto> (ya con el nombre de usuario resuelto).
 * - La carga para editar lea averia.getUsuario().getId() dentro de la transacción
 *   y devuelva un DTO AveriaForm desacoplado de Hibernate.
 */


@Service
@Transactional(readOnly = true)
public class AveriaService {

    private final AveriaRepository averiaRepository;
    private final UsuarioRepository usuarioRepository;

    public AveriaService(AveriaRepository averiaRepository, UsuarioRepository usuarioRepository) {
        this.averiaRepository = averiaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    /**
     * Recupera una página de averías filtradas y las proyecta a AveriaListadoDto
     * dentro de la transacción para evitar LazyInitializationException en la vista.
     */
    public Page<AveriaListadoDto> buscarPaginado(
            String texto,
            EstadoAveria estado,
            Long idUsuario,
            Pageable pageable) {
        String textoLimpio = (texto == null || texto.isBlank()) ? null : texto.trim();
        return averiaRepository.buscarFiltradas(textoLimpio, estado, idUsuario, pageable)
                .map(this::mapearAListadoDto);
    }

    /**
     * Carga una avería por ID para rellenar el formulario de edición.
     * Si no existe, lanza RecursoNoEncontradoException (HTTP 404).
     */
    public AveriaForm obtenerParaEditar(Long idAveria) {
        Averia averia = buscarEntidadPorId(idAveria);
        AveriaForm form = new AveriaForm();
        form.setIdUsuario(averia.getUsuario().getIdUsuario());
        form.setElectrodomestico(averia.getElectrodomestico());
        form.setMarca(averia.getMarca());
        form.setDescripcionAveria(averia.getDescripcionAveria());
        form.setSolucion(averia.getSolucion());
        form.setCoste(averia.getCoste());
        form.setImporte(averia.getImporte());
        form.setEstado(averia.getEstado());
        form.setFecha(averia.getFecha());
        return form;
    }

    /**
     * Crea y persiste una nueva avería vinculada al usuario seleccionado.
     */
    @Transactional
    public Averia crear(AveriaForm form) {
        Averia averia = new Averia();
        aplicarDatosFormulario(averia, form);
        return averiaRepository.save(averia);
    }

    /**
     * Actualiza una avería existente y su relación con Usuario.
     */
    @Transactional
    public void actualizar(Long idAveria, AveriaForm form) {
        Averia averia = buscarEntidadPorId(idAveria);
        aplicarDatosFormulario(averia, form);
    }

    /**
     * Transición explícita de estado de negocio ejecutada dentro de @Transactional.
     * Al modificar el atributo en una entidad gestionada, Hibernate lanza el SQL UPDATE
     * automáticamente al confirmar la transacción (dirty checking).
     */

    /**
     * [CHECKLIST DE DEPURACIÓN — Servicio]
     * - [x] Breakpoint en cambiarEstado(): verificado dentro de @Transactional y observado el UPDATE
     *       de Hibernate al cerrar el método.
     * - [x] Breakpoint en obtenerParaEditar(): leídos los datos de usuario antes de salir de la
     *       transacción con spring.jpa.open-in-view=false.
     * - [x] Patrón aplicado: capa de servicio + inyección por constructor + SRP.
     */
    @Transactional
    public void cambiarEstado(Long idAveria, EstadoAveria nuevoEstado) {
        Averia averia = buscarEntidadPorId(idAveria);
        averia.setEstado(nuevoEstado);
    }

    /**
     * Elimina una avería por su identificador.
     */
    @Transactional
    public void eliminar(Long idAveria) {
        Averia averia = buscarEntidadPorId(idAveria);
        averiaRepository.delete(averia);
    }

    private Averia buscarEntidadPorId(Long idAveria) {
        return averiaRepository.findById(idAveria)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe ninguna avería con ID " + idAveria));
    }

    private void aplicarDatosFormulario(Averia averia, AveriaForm form) {
        Usuario usuario = usuarioRepository.findById(form.getIdUsuario())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe el cliente con ID " + form.getIdUsuario()));

        averia.setUsuario(usuario);
        averia.setElectrodomestico(form.getElectrodomestico().trim());
        averia.setMarca(limpiarOpcional(form.getMarca()));
        averia.setDescripcionAveria(form.getDescripcionAveria().trim());
        averia.setSolucion(limpiarOpcional(form.getSolucion()));
        averia.setCoste(form.getCoste());
        averia.setImporte(form.getImporte());
        averia.setEstado(form.getEstado());
        averia.setFecha(form.getFecha());
    }

    private AveriaListadoDto mapearAListadoDto(Averia a) {
        return new AveriaListadoDto(
                a.getIdAveria(),
                a.getUsuario().getIdUsuario(),
                a.getUsuario().getNombre(),
                a.getUsuario().getTelefono(),
                a.getElectrodomestico(),
                a.getMarca(),
                a.getDescripcionAveria(),
                a.getCoste(),
                a.getImporte(),
                a.getEstado(),
                a.getFecha());
    }

    private String limpiarOpcional(String valor) {
        return (valor == null || valor.isBlank()) ? null : valor.trim();
    }
}
