
package com.example.reparaciones_sevilla.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;

/**
 * Manejador global de excepciones para todos los controladores MVC de la aplicación.
 *
 * @ControllerAdvice intercepta excepciones lanzadas desde cualquier @Controller (o desde
 * los servicios que estos invocan) para no repetir bloques try/catch en cada método
 * ni mostrar al usuario la pantalla de error genérica de Spring (Whitelabel Error Page).
 */

/**
 * [CHECKLIST DE DEPURACIÓN — Manejo global de errores]
 * - [x] Breakpoint en manejarIntegridadReferencial(): probado borrar usuario con averías -> HTTP 409.
 * - [x] Probado borrar usuario sin averías (Lucía Libre) -> borrado correcto y redirección 302.
 * - [x] Breakpoint en manejarNoEncontrado(): probado ID inexistente -> HTTP 404 con vista limpia.
 */
@ControllerAdvice
public class ManejadorGlobalException {

    /**
     * Captura errores de recurso inexistente (por ejemplo, GET /averias/999/editar)
     * y devuelve una página HTML limpia con código de estado HTTP 404 (Not Found).
     */
    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ModelAndView manejarNoEncontrado(RecursoNoEncontradoException ex) {
        ModelAndView mav = new ModelAndView("error/404");
        mav.setStatus(HttpStatus.NOT_FOUND);
        mav.addObject("tituloError", "Recurso no encontrado (404)");
        mav.addObject("mensajeError", ex.getMessage());
        return mav;
    }


    /**
     * Captura violaciones de integridad referencial o unicidad lanzadas por la base de datos
     * (traducidas por Spring desde SQLException a DataIntegrityViolationException).
     *
     * Caso didáctico principal: intentar eliminar un usuario que todavía tiene averias
     * apuntando a ella mediante la clave foránea averia.id_averia.
     * Se responde con HTTP 409 (Conflict) y una explicación clara para la persona usuaria.
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ModelAndView manejarIntegridadReferencial(DataIntegrityViolationException ex) {
        ModelAndView mav = new ModelAndView("error/409");
        mav.setStatus(HttpStatus.CONFLICT);
        mav.addObject("tituloError", "Conflicto de integridad de datos (409)");
        mav.addObject(
                "mensajeError",
                "No se puede completar la operación porque existen registros relacionados o un valor único duplicado en la base de datos.");
        return mav;
    }
}
