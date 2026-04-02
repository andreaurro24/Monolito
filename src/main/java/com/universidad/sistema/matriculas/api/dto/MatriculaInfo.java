// MODULAR MONOLITH: DTO público del módulo Matrículas.
// Es lo único que otros módulos (Notas) pueden ver de una matrícula.
// La entidad Matricula.java y sus relaciones internas nunca salen del módulo.
package com.universidad.sistema.matriculas.api.dto;

import com.universidad.sistema.matriculas.internal.model.Matricula;

/**
 * MODULAR MONOLITH: Representación pública de una matrícula.
 *
 * El módulo Notas usa este DTO para saber si un estudiante
 * está matriculado en una materia, sin necesidad de conocer
 * cómo se almacenan internamente las matrículas.
 */
public record MatriculaInfo(
        Long id,
        Long estudianteId,
        Long materiaId,
        String nombreMateria,
        Long periodoId,
        String nombrePeriodo
) {
    public static MatriculaInfo fromEntity(Matricula matricula) {
        return new MatriculaInfo(
                matricula.getId(),
                matricula.getEstudianteId(),
                matricula.getMateria().getId(),
                matricula.getMateria().getNombre(),
                matricula.getPeriodo().getId(),
                matricula.getPeriodo().getNombre()
        );
    }
}
