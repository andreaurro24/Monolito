// MODULAR MONOLITH: Entidad JPA privada del módulo Matrículas.
// Las materias pertenecen a este módulo porque son el objeto sobre
// el cual se hacen las matrículas. Tabla: mat_materias.
package com.universidad.sistema.matriculas.internal.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * MODULAR MONOLITH: Entidad interna Materia del módulo Matrículas.
 *
 * Tabla: mat_materias (prefijo mat_ indica que es propiedad del módulo Matrículas).
 * El módulo Notas referencia materias por su ID (Long), no por esta entidad.
 */
@Entity
@Table(name = "mat_materias")
@Getter
@Setter
@NoArgsConstructor
public class Materia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String nombre;

    @Column(nullable = false)
    private String codigo;

    @Column
    private Integer creditos;

    public Materia(String nombre, String codigo, Integer creditos) {
        this.nombre = nombre;
        this.codigo = codigo;
        this.creditos = creditos;
    }
}
