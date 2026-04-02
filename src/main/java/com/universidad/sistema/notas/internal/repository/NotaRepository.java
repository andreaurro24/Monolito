// MODULAR MONOLITH: Repositorio privado del módulo Notas.
// Opera exclusivamente sobre not_notas. Las queries aquí NUNCA
// hacen JOIN con est_estudiantes ni mat_materias ni mat_matriculas.
package com.universidad.sistema.notas.internal.repository;

import com.universidad.sistema.notas.internal.model.Nota;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * MODULAR MONOLITH: Acceso a datos del módulo Notas.
 *
 * Todas las queries son sobre not_notas únicamente.
 * Para información de otros módulos, el Service usa las APIs públicas.
 */
public interface NotaRepository extends JpaRepository<Nota, Long> {

    List<Nota> findByEstudianteId(Long estudianteId);

    List<Nota> findByEstudianteIdAndMateriaId(Long estudianteId, Long materiaId);

    Optional<Nota> findByEstudianteIdAndMateriaIdAndCorte(
            Long estudianteId, Long materiaId, Integer corte);

    boolean existsByEstudianteIdAndMateriaIdAndCorte(
            Long estudianteId, Long materiaId, Integer corte);
}
