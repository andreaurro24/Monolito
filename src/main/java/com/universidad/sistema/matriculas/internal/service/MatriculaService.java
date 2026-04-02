// MODULAR MONOLITH: Lógica de negocio del módulo Matrículas.
// DEPENDENCIA CLAVE: usa EstudianteModuloApi (interfaz pública) para
// verificar que el estudiante existe. NUNCA importa EstudianteService
// ni EstudianteRepository del módulo Estudiantes.
package com.universidad.sistema.matriculas.internal.service;

import com.universidad.sistema.estudiantes.api.EstudianteModuloApi;
import com.universidad.sistema.matriculas.internal.model.Materia;
import com.universidad.sistema.matriculas.internal.model.Matricula;
import com.universidad.sistema.matriculas.internal.model.Periodo;
import com.universidad.sistema.matriculas.internal.repository.MateriaRepository;
import com.universidad.sistema.matriculas.internal.repository.MatriculaRepository;
import com.universidad.sistema.matriculas.internal.repository.PeriodoRepository;
import com.universidad.sistema.shared.exception.RecursoNoEncontradoException;
import com.universidad.sistema.shared.exception.ReglaNegocioException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * MODULAR MONOLITH: Service interno del módulo Matrículas.
 *
 * Reglas de negocio implementadas aquí:
 * - Solo puede matricularse si el estudiante existe (→ EstudianteModuloApi).
 * - Máximo 7 materias por periodo.
 * - No duplicar matrícula (mismo estudiante + materia + periodo).
 *
 * Dependencia entre módulos: MatriculaService → EstudianteModuloApi (interfaz).
 * NUNCA: MatriculaService → EstudianteService (implementación interna).
 */
@Service
@RequiredArgsConstructor
@Transactional
public class MatriculaService {

    private static final int MAX_MATERIAS_POR_PERIODO = 7;

    private final MatriculaRepository matriculaRepository;
    private final MateriaRepository materiaRepository;
    private final PeriodoRepository periodoRepository;

    // MODULAR MONOLITH: dependencia del módulo Matrículas hacia Estudiantes
    // a través de la interfaz pública, NO de la implementación interna.
    private final EstudianteModuloApi estudianteApi;

    public Matricula matricular(Long estudianteId, Long materiaId, Long periodoId) {
        // 1. Verificar que el estudiante existe (via API del módulo Estudiantes)
        if (!estudianteApi.existe(estudianteId)) {
            throw new RecursoNoEncontradoException(
                    "Estudiante no encontrado con id: " + estudianteId);
        }

        // 2. Verificar que la materia existe (datos propios del módulo)
        Materia materia = materiaRepository.findById(materiaId)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Materia no encontrada con id: " + materiaId));

        // 3. Verificar que el periodo existe (datos propios del módulo)
        Periodo periodo = periodoRepository.findById(periodoId)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Periodo no encontrado con id: " + periodoId));

        // 4. No duplicar matrícula
        if (matriculaRepository.existsByEstudianteIdAndMateriaIdAndPeriodoId(
                estudianteId, materiaId, periodoId)) {
            throw new ReglaNegocioException(
                    "El estudiante ya está matriculado en esta materia para el periodo indicado");
        }

        // 5. Máximo 7 materias por periodo
        long materiasActuales = matriculaRepository
                .contarMatriculasPorEstudianteYPeriodo(estudianteId, periodoId);
        if (materiasActuales >= MAX_MATERIAS_POR_PERIODO) {
            throw new ReglaNegocioException(
                    "El estudiante ya tiene " + MAX_MATERIAS_POR_PERIODO +
                    " materias matriculadas en el periodo. No se puede exceder el límite.");
        }

        return matriculaRepository.save(new Matricula(estudianteId, materia, periodo));
    }

    @Transactional(readOnly = true)
    public List<Matricula> listarPorEstudiante(Long estudianteId) {
        return matriculaRepository.findByEstudianteId(estudianteId);
    }

    @Transactional(readOnly = true)
    public boolean estaMatriculado(Long estudianteId, Long materiaId) {
        return matriculaRepository.existsByEstudianteIdAndMateriaId(estudianteId, materiaId);
    }

    @Transactional(readOnly = true)
    public boolean existeMateria(Long materiaId) {
        return materiaRepository.existsById(materiaId);
    }

    public Materia crearMateria(String nombre, String codigo, Integer creditos) {
        if (materiaRepository.existsByCodigo(codigo)) {
            throw new ReglaNegocioException("Ya existe una materia con el código: " + codigo);
        }
        return materiaRepository.save(new Materia(nombre, codigo, creditos));
    }

    public Periodo crearPeriodo(String nombre, boolean activo) {
        return periodoRepository.save(new Periodo(nombre, activo));
    }

    @Transactional(readOnly = true)
    public List<Materia> listarMaterias() {
        return materiaRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Periodo obtenerPeriodoActivo() {
        return periodoRepository.findFirstByActivoTrue()
                .orElseThrow(() -> new RecursoNoEncontradoException("No hay periodo activo"));
    }
}
