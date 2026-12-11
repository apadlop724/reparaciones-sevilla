
package com.example.reparaciones_sevilla.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.reparaciones_sevilla.dto.UsuarioForm;
import com.example.reparaciones_sevilla.service.UsuarioService;

import jakarta.validation.Valid;

/**
 * Controlador web MVC para la gestión de Usuario (entidad padre en la relación 1:N).
 * Gestiona la visualización del listado con recuento de averías, el alta con
 * comprobación de teléfono duplicado y el borrado de clientes.
 */
@Controller
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    /**
     * Muestra la vista principal de usuarios junto con el total de averías asociadas
     * a cada uno y prepara el objeto del formulario para registrar nuevos clientes.
     */
    @GetMapping("/usuarios")
    public String listar(Model model) {
        if (!model.containsAttribute("usuarioForm")) {
            model.addAttribute("usuarioForm", new UsuarioForm());
        }
        model.addAttribute("usuariosResumen", usuarioService.listarConTotalAverias());
        return "usuarios/index";
    }

    /**
     * Procesa el alta de un nuevo usuario validando los campos del formulario y
     * comprobando previamente que el número de teléfono no esté registrado.
     */
    @PostMapping("/usuarios")
    public String crear(
            @Valid @ModelAttribute("usuarioForm") UsuarioForm form,
            BindingResult resultado,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (!resultado.hasErrors() && usuarioService.existeTelefono(form.getTelefono())) {
            resultado.rejectValue("telefono", "duplicado", "Ya existe un usuario con ese teléfono.");
        }

        if (resultado.hasErrors()) {
            model.addAttribute("usuariosResumen", usuarioService.listarConTotalAverias());
            return "usuarios/index";
        }

        usuarioService.crear(form);
        redirectAttributes.addFlashAttribute("mensajeExito", "Usuario creado correctamente.");
        return "redirect:/usuarios";
    }

    /**
     * Elimina un usuario por su ID y redirige al listado con mensaje de confirmación.
     * Si tiene averías vinculadas, la excepción de integridad será capturada globalmente.
     */
    @PostMapping("/usuarios/{id}/eliminar")
    public String eliminar(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        usuarioService.eliminar(id);
        redirectAttributes.addFlashAttribute("mensajeExito", "Usuario eliminado correctamente.");
        return "redirect:/usuarios";
    }
}
