// MODULAR MONOLITH: Entidad JPA privada del módulo Matrículas.
// Representa la matrícula de un estudiante en una materia para un periodo.
// IMPORTANTE: estudianteId es un Long, NO un @ManyToOne a Estudiante.java
// del módulo Estudiantes. Cada módulo es dueño de sus entidades.
// Tabla: mat_matriculas.
package com.universidad.sistema.matriculas.internal.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * MODULAR MONOLITH: Entidad interna Matricula.
 *
 * Tabla: mat_matriculas.
 *
 * Decisión de diseño clave:
 * - estudianteId: Long (NO @ManyToOne a Estudiante del módulo Estudiantes)
 *   → Preserva el aislamiento de módulos. Si necesitamos el nombre del
 *     estudiante, lo pedimos a EstudianteModuloApi.buscarPorId().
 * - materia y periodo: @ManyToOne a entidades del MISMO módulo (válido).
 *   → mat_materias y mat_periodos son del módulo Matrículas, está bien.
 */
@Entity
@Table(name = "mat_matriculas",
        uniqueConstraints = @UniqueConstraint(
                columnNames = {"estudiante_id", "materia_id", "periodo_id"},
                name = "uk_matricula_estudiante_materia_periodo"))
@Getter
@Setter
@NoArgsConstructor
public class Matricula {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // MODULAR MONOLITH: ID del estudiante como Long, NO como @ManyToOne.
    // El módulo Matrículas no tiene acceso a la entidad Estudiante.java.
    // Si necesita datos del estudiante, usa EstudianteModuloApi.
    @Column(name = "estudiante_id", nullable = false)
    private Long estudianteId;

    // Materia y Periodo son del MISMO módulo: esto sí es @ManyToOne válido.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "materia_id", nullable = false)
    private Materia materia;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "periodo_id", nullable = false)
    private Periodo periodo;

    public Matricula(Long estudianteId, Materia materia, Periodo periodo) {
        this.estudianteId = estudianteId;
        this.materia = materia;
        this.periodo = periodo;
    }
}
