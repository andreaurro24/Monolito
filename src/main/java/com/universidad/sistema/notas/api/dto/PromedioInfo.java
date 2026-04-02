// MODULAR MONOLITH: DTO público del módulo Notas.
// Representa el promedio calculado de un estudiante en una materia.
// Incluye si aprobó (promedio >= 3.0) según las reglas del módulo.
package com.universidad.sistema.notas.api.dto;

/**
 * MODULAR MONOLITH: Resultado del cálculo de promedio ponderado.
 *
 * Cortes y ponderación:
 * - Corte 1: 30% del total
 * - Corte 2: 30% del total
 * - Corte 3: 40% del total
 *
 * Aprobado si promedio >= 3.0 (sistema colombiano 0.0-5.0).
 */
public record PromedioInfo(
        Long estudianteId,
        String nombreEstudiante,
        Long materiaId,
        String nombreMateria,
        Double notaCorte1,
        Double notaCorte2,
        Double notaCorte3,
        Double promedioPonderado,
        boolean aprobado
) {}
