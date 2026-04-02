// MODULAR MONOLITH: Repositorio privado de Periodo (módulo Matrículas).
// Opera exclusivamente sobre mat_periodos. Solo accesible dentro del módulo.
package com.universidad.sistema.matriculas.internal.repository;

import com.universidad.sistema.matriculas.internal.model.Periodo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PeriodoRepository extends JpaRepository<Periodo, Long> {
    Optional<Periodo> findFirstByActivoTrue();
}
