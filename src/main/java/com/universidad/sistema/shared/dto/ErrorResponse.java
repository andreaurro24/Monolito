// MODULAR MONOLITH: DTO genérico para respuestas de error HTTP.
// Está en shared/dto/ porque el GlobalExceptionHandler lo usa
// para responder a errores de cualquier módulo de forma uniforme.
package com.universidad.sistema.shared.dto;

import java.time.LocalDateTime;

public record ErrorResponse(
        String error,
        String mensaje,
        String ruta,
        LocalDateTime timestamp
) {
    public static ErrorResponse of(String error, String mensaje, String ruta) {
        return new ErrorResponse(error, mensaje, ruta, LocalDateTime.now());
    }
}
