// MODULAR MONOLITH: Repositorio privado de Materia (módulo Matrículas).
// Opera exclusivamente sobre mat_materias. Solo accesible dentro del módulo.
package com.universidad.sistema.matriculas.internal.repository;

import com.universidad.sistema.matriculas.internal.model.Materia;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MateriaRepository extends JpaRepository<Materia, Long> {
    Optional<Materia> findByCodigo(String codigo);
    boolean existsByCodigo(String codigo);
}
