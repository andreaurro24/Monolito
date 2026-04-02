// MODULAR MONOLITH: DTO público del módulo Notas.
// Incluye el nombre del estudiante (obtenido via EstudianteModuloApi)
// aunque la entidad Nota.java solo guarda estudianteId (Long).
package com.universidad.sistema.notas.api.dto;

import com.universidad.sistema.notas.internal.model.Nota;

/**
 * MODULAR MONOLITH: Representación pública de una nota.
 *
 * Observación: incluye 'nombreEstudiante' aunque Nota.java solo
 * almacena estudianteId. El Service enriquece la respuesta
 * consultando EstudianteModuloApi antes de construir este DTO.
 */
public record NotaInfo(
        Long id,
        Long estudianteId,
        String nombreEstudiante,
        Long materiaId,
        String nombreMateria,
        Integer corte,
        Double valor
) {
    public static NotaInfo fromEntity(Nota nota, String nombreEstudiante, String nombreMateria) {
        return new NotaInfo(
                nota.getId(),
                nota.getEstudianteId(),
                nombreEstudiante,
                nota.getMateriaId(),
                nombreMateria,
                nota.getCorte(),
                nota.getValor()
        );
    }
}
