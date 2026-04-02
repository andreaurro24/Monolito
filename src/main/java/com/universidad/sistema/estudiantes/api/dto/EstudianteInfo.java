// MODULAR MONOLITH: DTO público del módulo Estudiantes.
// Es el único objeto que este módulo comparte con el mundo exterior.
// Contiene solo los datos que otros módulos necesitan conocer.
// La entidad JPA Estudiante.java NUNCA sale de internal/model/.
package com.universidad.sistema.estudiantes.api.dto;

import com.universidad.sistema.estudiantes.internal.model.Estudiante;

/**
 * MODULAR MONOLITH: Subconjunto público de la entidad Estudiante.
 *
 * Si el módulo de Estudiantes se extrajera como microservicio,
 * este DTO sería exactamente lo que devolvería el endpoint REST.
 * Los otros módulos (Notas, Matrículas) solo conocen este record.
 */
public record EstudianteInfo(
        Long id,
        String nombre,
        String codigo,
        String email
) {
    /**
     * Factory method: convierte la entidad interna → DTO público.
     * Este método está aquí (y no en el Service) para que la conversión
     * sea responsabilidad del módulo que expone el dato.
     */
    public static EstudianteInfo fromEntity(Estudiante estudiante) {
        return new EstudianteInfo(
                estudiante.getId(),
                estudiante.getNombre(),
                estudiante.getCodigo(),
                estudiante.getEmail()
        );
    }
}
