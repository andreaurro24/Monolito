// MODULAR MONOLITH: Excepción para violaciones de reglas de negocio.
// Está en shared/ porque cualquier módulo puede lanzarla.
// Produce HTTP 422 Unprocessable Entity.
package com.universidad.sistema.shared.exception;

public class ReglaNegocioException extends RuntimeException {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
