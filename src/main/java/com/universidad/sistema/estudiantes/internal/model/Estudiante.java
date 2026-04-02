// MODULAR MONOLITH: Entidad JPA privada del módulo Estudiantes.
// Esta clase NUNCA sale de internal/. Si otro módulo necesita datos
// de un estudiante, obtiene un EstudianteInfo (DTO público) a través
// de EstudianteModuloApi, no una referencia a esta entidad.
package com.universidad.sistema.estudiantes.internal.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * MODULAR MONOLITH: Entidad interna del módulo Estudiantes.
 *
 * Tabla: est_estudiantes (prefijo est_ identifica el módulo propietario).
 * Esta entidad encapsula todos los datos de un estudiante, incluyendo
 * campos que NO se exponen en EstudianteInfo (potencialmente: teléfono,
 * dirección, etc.). El módulo controla qué datos comparte.
 */
@Entity
@Table(name = "est_estudiantes")
@Getter
@Setter
@NoArgsConstructor
public class Estudiante {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre es obligatorio")
    @Column(nullable = false)
    private String nombre;

    @NotBlank(message = "El código es obligatorio")
    @Column(nullable = false, unique = true)
    private String codigo;

    @Email(message = "El email debe tener formato válido")
    @NotBlank(message = "El email es obligatorio")
    @Column(nullable = false, unique = true)
    private String email;

    public Estudiante(String nombre, String codigo, String email) {
        this.nombre = nombre;
        this.codigo = codigo;
        this.email = email;
    }
}
