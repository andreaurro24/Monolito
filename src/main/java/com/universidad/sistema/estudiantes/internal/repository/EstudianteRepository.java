// MODULAR MONOLITH: Repositorio privado del módulo Estudiantes.
// Solo EstudianteService (dentro de este módulo) accede a este repositorio.
// Ningún módulo externo puede ni debe importar esta interfaz.
package com.universidad.sistema.estudiantes.internal.repository;

import com.universidad.sistema.estudiantes.internal.model.Estudiante;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * MODULAR MONOLITH: Acceso a datos del módulo Estudiantes.
 *
 * Opera exclusivamente sobre la tabla est_estudiantes.
 * Las queries aquí nunca hacen JOIN con tablas de otros módulos
 * (not_* ni mat_*). Si se necesita información cruzada, se usa
 * la API del módulo correspondiente a nivel de Service.
 */
public interface EstudianteRepository extends JpaRepository<Estudiante, Long> {

    Optional<Estudiante> findByCodigo(String codigo);

    boolean existsByCodigo(String codigo);

    boolean existsByEmail(String email);
}
