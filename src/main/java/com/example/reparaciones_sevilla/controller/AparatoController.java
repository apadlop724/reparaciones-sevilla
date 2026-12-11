
package com.example.reparaciones_sevilla.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.reparaciones_sevilla.dto.AparatoForm;
import com.example.reparaciones_sevilla.service.AparatoService;

import jakarta.validation.Valid;

/**
 * Controlador web MVC para gestionar Aparato y su asociación con Marca (relación N:M).
 * Controla la visualización del catálogo de aparatos junto con sus marcas y el alta
 * de nuevos registros validando que el slug sea único.
 */
@Controller
public class AparatoController {

    private final AparatoService aparatoService;

    public AparatoController(AparatoService aparatoService) {
        this.aparatoService = aparatoService;
    }

    /**
     * Muestra la vista principal de aparatos cargando el listado con sus marcas asociadas,
     * el catálogo completo de marcas disponibles para el formulario y un objeto AparatoForm vacío.
     */
    @GetMapping("/aparatos")
    public String listar(Model model) {
        if (!model.containsAttribute("aparatoForm")) {
            model.addAttribute("aparatoForm", new AparatoForm());
        }
        model.addAttribute("aparatos", aparatoService.listarTodosConMarcas());
        model.addAttribute("marcasDisponibles", aparatoService.listarMarcas());
        return "aparatos/index";
    }

    /**
     * Procesa el formulario de creación de un nuevo aparato.
     * Valida los campos, verifica que el slug no esté duplicado y, si todo es correcto,
     * guarda el aparato vinculado a las marcas seleccionadas redirigiendo al listado.
     */
    @PostMapping("/aparatos")
    public String crear(
            @Valid @ModelAttribute("aparatoForm") AparatoForm form,
            BindingResult resultado,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (!resultado.hasErrors() && aparatoService.existeSlug(form.getSlug())) {
            resultado.rejectValue("slug", "duplicado", "Ya existe un aparato con ese slug.");
        }

        if (resultado.hasErrors()) {
            model.addAttribute("aparatos", aparatoService.listarTodosConMarcas());
            model.addAttribute("marcasDisponibles", aparatoService.listarMarcas());
            return "aparatos/index";
        }

        aparatoService.crear(form);
        redirectAttributes.addFlashAttribute("mensajeExito", "Aparato creado y vinculado a sus marcas.");
        return "redirect:/aparatos";
    }
}
