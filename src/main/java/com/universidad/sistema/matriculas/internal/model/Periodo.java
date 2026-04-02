// MODULAR MONOLITH: Entidad JPA privada del módulo Matrículas.
// El concepto de "periodo académico" vive en este módulo porque
// afecta directamente las reglas de matrícula. Tabla: mat_periodos.
package com.universidad.sistema.matriculas.internal.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * MODULAR MONOLITH: Entidad interna Periodo del módulo Matrículas.
 *
 * Tabla: mat_periodos. Representa un semestre académico.
 * La restricción de "máximo 7 materias" aplica por periodo.
 */
@Entity
@Table(name = "mat_periodos")
@Getter
@Setter
@NoArgsConstructor
public class Periodo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String nombre;

    @Column(nullable = false)
    private boolean activo;

    public Periodo(String nombre, boolean activo) {
        this.nombre = nombre;
        this.activo = activo;
    }
}
