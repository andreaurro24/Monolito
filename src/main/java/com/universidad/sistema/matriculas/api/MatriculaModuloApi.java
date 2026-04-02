// MODULAR MONOLITH: Contrato público del módulo Matrículas.
// Esta interfaz es TODO lo que los otros módulos pueden ver de Matrículas.
// El módulo Notas la usa para verificar si un estudiante puede recibir notas.
package com.universidad.sistema.matriculas.api;

import com.universidad.sistema.matriculas.api.dto.MatriculaInfo;

import java.util.List;

/**
 * MODULAR MONOLITH: API pública del módulo Matrículas.
 *
 * El caso de uso más importante para otros módulos es estaMatriculado():
 * el módulo Notas DEBE verificar que un estudiante esté matriculado en
 * la materia antes de registrar una nota. Esta verificación se hace
 * aquí, no en la base de datos con un JOIN.
 */
public interface MatriculaModuloApi {

    /**
     * Verifica si un estudiante está matriculado en una materia.
     * El módulo Notas llama este método antes de registrar cada nota.
     */
    boolean estaMatriculado(Long estudianteId, Long materiaId);

    /**
     * Lista todas las matrículas activas de un estudiante.
     */
    List<MatriculaInfo> listarMatriculasPorEstudiante(Long estudianteId);

    /**
     * Verifica si una materia existe en el sistema.
     */
    boolean existeMateria(Long materiaId);
}
