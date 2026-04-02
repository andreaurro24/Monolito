// MODULAR MONOLITH: Entidad JPA privada del módulo Notas.
// DECISIÓN ARQUITECTÓNICA CLAVE: estudianteId y materiaId son Long,
// NO @ManyToOne a entidades de otros módulos. Esto garantiza el
// aislamiento: el módulo Notas no acopla su esquema al de Estudiantes
// ni al de Matrículas. Tabla: not_notas.
package com.universidad.sistema.notas.internal.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * MODULAR MONOLITH: Entidad interna Nota del módulo Notas.
 *
 * Tabla: not_notas (prefijo not_ indica propiedad del módulo Notas).
 *
 * Por qué estudianteId y materiaId son Long y no @ManyToOne:
 * - Módulo Notas no conoce la entidad Estudiante (está en internal/ del otro módulo).
 * - Módulo Notas no conoce la entidad Materia (está en internal/ del módulo Matrículas).
 * - Si necesita nombre del estudiante: llama EstudianteModuloApi.buscarPorId().
 * - Si necesita nombre de la materia: llama MatriculaModuloApi o lo devuelve el servicio.
 * - Sin @ManyToOne cross-module → sin JOINs cross-module → aislamiento real.
 */
@Entity
@Table(name = "not_notas",
        uniqueConstraints = @UniqueConstraint(
                columnNames = {"estudiante_id", "materia_id", "corte"},
                name = "uk_nota_estudiante_materia_corte"))
@Getter
@Setter
@NoArgsConstructor
public class Nota {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // MODULAR MONOLITH: ID del estudiante como Long, NO @ManyToOne a Estudiante.
    // Aislamiento: el esquema de not_notas no tiene FK a est_estudiantes.
    @Column(name = "estudiante_id", nullable = false)
    private Long estudianteId;

    // MODULAR MONOLITH: ID de la materia como Long, NO @ManyToOne a Materia.
    // Aislamiento: not_notas no tiene FK a mat_materias.
    @Column(name = "materia_id", nullable = false)
    private Long materiaId;

    @Column(nullable = false)
    private Integer corte;  // 1, 2 o 3

    @Column(nullable = false)
    private Double valor;   // 0.0 a 5.0

    public Nota(Long estudianteId, Long materiaId, Integer corte, Double valor) {
        this.estudianteId = estudianteId;
        this.materiaId = materiaId;
        this.corte = corte;
        this.valor = valor;
    }
}
