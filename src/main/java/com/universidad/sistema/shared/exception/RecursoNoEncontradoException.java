// MODULAR MONOLITH: Excepción para recursos no encontrados.
// Está en shared/ porque cualquier módulo la necesita.
// Produce HTTP 404 Not Found.
package com.universidad.sistema.shared.exception;

public class RecursoNoEncontradoException extends RuntimeException {

    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
