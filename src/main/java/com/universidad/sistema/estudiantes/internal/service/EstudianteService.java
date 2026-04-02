// MODULAR MONOLITH: Lógica de negocio del módulo Estudiantes.
// Contiene todas las reglas de negocio propias de este módulo.
// Es privado: solo EstudiantesModulo (la fachada api/) lo usa desde afuera.
package com.universidad.sistema.estudiantes.internal.service;

import com.universidad.sistema.estudiantes.internal.model.Estudiante;
import com.universidad.sistema.estudiantes.internal.repository.EstudianteRepository;
import com.universidad.sistema.shared.exception.RecursoNoEncontradoException;
import com.universidad.sistema.shared.exception.ReglaNegocioException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * MODULAR MONOLITH: Service interno del módulo Estudiantes.
 *
 * Reglas de negocio implementadas aquí:
 * - Código de estudiante debe ser único.
 * - Email con dominio @unisabana.edu.co.
 * - Nombre no puede estar vacío.
 *
 * Este service NO depende de ningún otro módulo. El módulo Estudiantes
 * es el más base de la jerarquía de dependencias.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class EstudianteService {

    private final EstudianteRepository estudianteRepository;

    public Estudiante crear(String nombre, String codigo, String email) {
        validarEmail(email);
        validarCodigoUnico(codigo);
        validarEmailUnico(email);

        return estudianteRepository.save(new Estudiante(nombre, codigo, email));
    }

    @Transactional(readOnly = true)
    public Optional<Estudiante> buscarPorId(Long id) {
        return estudianteRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public Estudiante buscarPorIdOFallar(Long id) {
        return estudianteRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Estudiante no encontrado con id: " + id));
    }

    @Transactional(readOnly = true)
    public Optional<Estudiante> buscarPorCodigo(String codigo) {
        return estudianteRepository.findByCodigo(codigo);
    }

    @Transactional(readOnly = true)
    public List<Estudiante> listarTodos() {
        return estudianteRepository.findAll();
    }

    @Transactional(readOnly = true)
    public boolean existe(Long id) {
        return estudianteRepository.existsById(id);
    }

    public Estudiante actualizar(Long id, String nombre, String email) {
        Estudiante estudiante = buscarPorIdOFallar(id);
        if (!estudiante.getEmail().equals(email)) {
            validarEmail(email);
            validarEmailUnico(email);
        }
        estudiante.setNombre(nombre);
        estudiante.setEmail(email);
        return estudianteRepository.save(estudiante);
    }

    // --- Validaciones de reglas de negocio ---

    private void validarEmail(String email) {
        // MODULAR MONOLITH: Regla de negocio — dominio institucional obligatorio
        if (!email.endsWith("@unisabana.edu.co")) {
            throw new ReglaNegocioException(
                    "El email debe pertenecer al dominio @unisabana.edu.co. Email recibido: " + email);
        }
    }

    private void validarCodigoUnico(String codigo) {
        if (estudianteRepository.existsByCodigo(codigo)) {
            throw new ReglaNegocioException(
                    "Ya existe un estudiante con el código: " + codigo);
        }
    }

    private void validarEmailUnico(String email) {
        if (estudianteRepository.existsByEmail(email)) {
            throw new ReglaNegocioException(
                    "Ya existe un estudiante con el email: " + email);
        }
    }
}
