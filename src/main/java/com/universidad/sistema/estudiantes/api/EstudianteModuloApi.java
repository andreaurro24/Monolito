// MODULAR MONOLITH: Contrato público del módulo Estudiantes.
// Esta interfaz es TODO lo que los otros módulos pueden ver de Estudiantes.
// Es el equivalente a un endpoint REST si este módulo fuera un microservicio.
package com.universidad.sistema.estudiantes.api;

import com.universidad.sistema.estudiantes.api.dto.EstudianteInfo;

import java.util.List;
import java.util.Optional;

/**
 * MODULAR MONOLITH: API pública del módulo Estudiantes.
 *
 * REGLA DE ORO: Si extraemos el módulo Estudiantes como microservicio,
 * reemplazamos la implementación de esta interfaz (de llamada local a
 * llamada HTTP con RestTemplate/WebClient) y NINGÚN otro módulo cambia.
 *
 * Los módulos Notas y Matrículas dependen de esta interfaz, nunca
 * de EstudianteService, EstudianteRepository ni Estudiante.java.
 */
public interface EstudianteModuloApi {

    /**
     * Busca un estudiante por su ID interno.
     * Devuelve Optional.empty() si no existe (no lanza excepción).
     */
    Optional<EstudianteInfo> buscarPorId(Long id);

    /**
     * Busca un estudiante por su código institucional (ej: "EST-001").
     */
    Optional<EstudianteInfo> buscarPorCodigo(String codigo);

    /**
     * Lista todos los estudiantes activos en el sistema.
     */
    List<EstudianteInfo> listarTodos();

    /**
     * Verifica si un estudiante existe (útil para validaciones rápidas).
     * Más eficiente que buscarPorId() cuando solo necesitas saber si existe.
     */
    boolean existe(Long id);
}
