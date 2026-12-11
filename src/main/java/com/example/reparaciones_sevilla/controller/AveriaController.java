
package com.example.reparaciones_sevilla.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.reparaciones_sevilla.dto.AveriaForm;
import com.example.reparaciones_sevilla.dto.AveriaListadoDto;
import com.example.reparaciones_sevilla.model.EstadoAveria;
import com.example.reparaciones_sevilla.service.AveriaService;
import com.example.reparaciones_sevilla.service.UsuarioService;

import jakarta.validation.Valid;

/**
 * Controlador MVC principal para el CRUD relacional, filtrado, paginación y cambio de estado de Averia.
 *
 * Separación de capas: No contiene lógica de acceso a datos ni bloques try/catch de excepciones, ni contiene transacciones o reglas
 * de negocio; delega la persistencia en AveriaService y UsuarioService y los errores (404 / integridad) los maneja
 * de forma centralizada ManejadorGlobalExcepciones y prepara el Model para Thymeleaf.
 */


@Controller
public class AveriaController {

    private final AveriaService averiaService;
    private final UsuarioService usuarioService;

    public AveriaController(AveriaService averiaService, UsuarioService usuarioService) {
        this.averiaService = averiaService;
        this.usuarioService = usuarioService;
    }

    /**
     * Muestra la vista principal con el listado paginado de averías aplicando
     * los filtros opcionales recibidos por URL y prepara el formulario de alta rápida.
     */

    /**
     * [CHECKLIST DE DEPURACIÓN — Controlador]
     * - [x] Breakpoint en crear(): verificado con datos inválidos que BindingResult.hasErrors() es true
     *       y que se recargan selectores y estados antes de volver a averias/index.
     * - [x] Network del navegador: alta válida responde 302 (POST/Redirect/GET) y redirige a /averias.
     * - [x] Probado GET /averias/99999/editar: lanza RecursoNoEncontradoException y muestra vista 404.
     * - [x] Patrón aplicado: separación MVC (sin repositorios en controlador) + DTO de entrada.
     */
    @GetMapping({"/", "/averias"})
    public String listar(
            @RequestParam(name = "texto", required = false) String texto,
            @RequestParam(name = "estado", required = false) EstadoAveria estado,
            @RequestParam(name = "idUsuario", required = false) Long idUsuario,
            @PageableDefault(size = 8, sort = "fecha", direction = Sort.Direction.DESC) Pageable pageable,
            Model model) {

        Page<AveriaListadoDto> pagina = averiaService.buscarPaginado(texto, estado, idUsuario, pageable);
        model.addAttribute("paginaAverias", pagina);
        model.addAttribute("textoFiltro", texto == null ? "" : texto);
        model.addAttribute("estadoFiltro", estado);
        model.addAttribute("usuarioFiltro", idUsuario);
        if (!model.containsAttribute("averiaForm")) {
            model.addAttribute("averiaForm", new AveriaForm());
        }
        cargarCatalogos(model);
        return "averias/index";
    }

    /**
     * Procesa el formulario de creación de una nueva avería.
     * Si hay errores de validación recarga la vista principal conservando los filtros;
     * si es válido, guarda el registro y redirige al listado con un mensaje de confirmación.
     */
    @PostMapping("/averias")
    public String crear(
            @Valid @ModelAttribute("averiaForm") AveriaForm form,
            BindingResult resultado,
            @RequestParam(name = "texto", required = false) String texto,
            @RequestParam(name = "estado", required = false) EstadoAveria estado,
            @RequestParam(name = "idUsuario", required = false) Long idUsuario,
            @PageableDefault(size = 8, sort = "fecha", direction = Sort.Direction.DESC) Pageable pageable,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (resultado.hasErrors()) {
            Page<AveriaListadoDto> pagina = averiaService.buscarPaginado(texto, estado, idUsuario, pageable);
            model.addAttribute("paginaAverias", pagina);
            model.addAttribute("textoFiltro", texto == null ? "" : texto);
            model.addAttribute("estadoFiltro", estado);
            model.addAttribute("usuarioFiltro", idUsuario);
            cargarCatalogos(model);
            return "averias/index";
        }

        averiaService.crear(form);
        redirectAttributes.addFlashAttribute("mensajeExito", "Avería registrada correctamente.");
        return "redirect:/averias";
    }

    /**
     * Carga los datos de una avería existente por su ID y muestra el formulario de edición.
     */
    @GetMapping("/averias/{id}/editar")
    public String mostrarEdicion(@PathVariable("id") Long id, Model model) {
        if (!model.containsAttribute("averiaForm")) {
            model.addAttribute("averiaForm", averiaService.obtenerParaEditar(id));
        }
        model.addAttribute("idAveria", id);
        cargarCatalogos(model);
        return "averias/editar";
    }

    /**
     * Valida y guarda los cambios realizados sobre una avería existente.
     */
    @PostMapping("/averias/{id}/editar")
    public String actualizar(
            @PathVariable("id") Long id,
            @Valid @ModelAttribute("averiaForm") AveriaForm form,
            BindingResult resultado,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (resultado.hasErrors()) {
            model.addAttribute("idAveria", id);
            cargarCatalogos(model);
            return "averias/editar";
        }

        averiaService.actualizar(id, form);
        redirectAttributes.addFlashAttribute("mensajeExito", "Avería #" + id + " actualizada correctamente.");
        return "redirect:/averias";
    }

    /**
     * Actualiza rápidamente el estado de una avería desde el listado y redirige
     * conservando los filtros de búsqueda y la página actual del usuario.
     */
    @PostMapping("/averias/{id}/estado")
    public String cambiarEstado(
            @PathVariable("id") Long id,
            @RequestParam("nuevoEstado") EstadoAveria nuevoEstado,
            @RequestParam(name = "texto", required = false) String texto,
            @RequestParam(name = "estado", required = false) EstadoAveria estado,
            @RequestParam(name = "idUsuario", required = false) Long idUsuario,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "8") int size,
            RedirectAttributes redirectAttributes) {

        averiaService.cambiarEstado(id, nuevoEstado);
        redirectAttributes.addFlashAttribute(
                "mensajeExito", "Estado de la avería #" + id + " cambiado a " + nuevoEstado + ".");

        if (texto != null && !texto.isBlank()) {
            redirectAttributes.addAttribute("texto", texto);
        }
        if (estado != null) {
            redirectAttributes.addAttribute("estado", estado);
        }
        if (idUsuario != null) {
            redirectAttributes.addAttribute("idUsuario", idUsuario);
        }
        redirectAttributes.addAttribute("page", page);
        redirectAttributes.addAttribute("size", size);
        return "redirect:/averias";
    }

    /**
     * Elimina una avería por su ID y redirige al listado principal con aviso de confirmación.
     */
    @PostMapping("/averias/{id}/eliminar")
    public String eliminar(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        averiaService.eliminar(id);
        redirectAttributes.addFlashAttribute("mensajeExito", "Avería #" + id + " eliminada.");
        return "redirect:/averias";
    }

    /**
     * Método auxiliar para cargar en el modelo los listados necesarios
     * en los desplegables de la vista (clientes y estados posibles).
     */
    private void cargarCatalogos(Model model) {
        model.addAttribute("usuarios", usuarioService.listarParaSelector());
        model.addAttribute("estados", EstadoAveria.values());
    }
}
