
package com.example.reparaciones_sevilla.exception;

/**
 * Excepción de dominio lanzada cuando un identificador solicitado no existe en base de datos.
 * (por ejemplo, al editar o eliminar un id inexistente) Capturada de forma global por GlobalExceptionHandler para devolver HTTP 404.
 *
 * Extiende RuntimeException para que Spring haga rollback automático si ocurre
 * dentro de una transacción y pueda ser capturada de forma centralizada por
 * @ControllerAdvice.
 */

public class RecursoNoEncontradoException extends RuntimeException {

    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
