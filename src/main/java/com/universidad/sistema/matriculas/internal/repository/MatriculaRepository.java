// MODULAR MONOLITH: Repositorio privado de Matricula (módulo Matrículas).
// Opera exclusivamente sobre mat_matriculas. Nunca hace JOIN con tablas
// de otros módulos (est_* o not_*). Solo accesible dentro del módulo.
package com.universidad.sistema.matriculas.internal.repository;

import com.universidad.sistema.matriculas.internal.model.Matricula;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * MODULAR MONOLITH: Acceso a datos del módulo Matrículas.
 *
 * Las queries aquí SOLO tocan tablas mat_*. Para datos de estudiantes,
 * el Service usa EstudianteModuloApi, no un JOIN en esta query.
 */
public interface MatriculaRepository extends JpaRepository<Matricula, Long> {

    List<Matricula> findByEstudianteId(Long estudianteId);

    boolean existsByEstudianteIdAndMateriaIdAndPeriodoId(
            Long estudianteId, Long materiaId, Long periodoId);

    boolean existsByEstudianteIdAndMateriaId(Long estudianteId, Long materiaId);

    @Query("SELECT COUNT(m) FROM Matricula m WHERE m.estudianteId = :estudianteId AND m.periodo.id = :periodoId")
    long contarMatriculasPorEstudianteYPeriodo(
            @Param("estudianteId") Long estudianteId,
            @Param("periodoId") Long periodoId);
}
