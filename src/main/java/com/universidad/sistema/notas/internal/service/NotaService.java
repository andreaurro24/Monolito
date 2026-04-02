// MODULAR MONOLITH: Lógica de negocio del módulo Notas.
// DEPENDENCIAS CLAVE:
//   → EstudianteModuloApi: para verificar que el estudiante existe y obtener su nombre.
//   → MatriculaModuloApi: para verificar que el estudiante esté matriculado.
// NUNCA importa EstudianteService, EstudianteRepository, MatriculaService ni
// MatriculaRepository de los otros módulos (eso violaría el aislamiento).
package com.universidad.sistema.notas.internal.service;

import com.universidad.sistema.estudiantes.api.EstudianteModuloApi;
import com.universidad.sistema.estudiantes.api.dto.EstudianteInfo;
import com.universidad.sistema.matriculas.api.MatriculaModuloApi;
import com.universidad.sistema.notas.api.dto.NotaInfo;
import com.universidad.sistema.notas.api.dto.PromedioInfo;
import com.universidad.sistema.notas.internal.model.Nota;
import com.universidad.sistema.notas.internal.repository.NotaRepository;
import com.universidad.sistema.shared.exception.RecursoNoEncontradoException;
import com.universidad.sistema.shared.exception.ReglaNegocioException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * MODULAR MONOLITH: Service interno del módulo Notas.
 *
 * Reglas de negocio implementadas aquí:
 * - Nota entre 0.0 y 5.0.
 * - Corte entre 1 y 3.
 * - No duplicar nota (mismo estudiante + materia + corte).
 * - Estudiante debe estar matriculado (→ MatriculaModuloApi).
 * - Promedio ponderado: corte1*30% + corte2*30% + corte3*40%.
 * - Aprobado si promedio >= 3.0.
 *
 * Dependencias entre módulos:
 * NotaService → EstudianteModuloApi (interfaz)  ✅
 * NotaService → MatriculaModuloApi (interfaz)   ✅
 * NotaService → EstudianteService (PROHIBIDO)   ❌
 * NotaService → MatriculaService (PROHIBIDO)    ❌
 */
@Service
@RequiredArgsConstructor
@Transactional
public class NotaService {

    private final NotaRepository notaRepository;

    // MODULAR MONOLITH: dependencias a través de interfaces públicas, NO implementaciones
    private final EstudianteModuloApi estudianteApi;
    private final MatriculaModuloApi matriculaApi;

    public NotaInfo registrarNota(Long estudianteId, Long materiaId, Integer corte, Double valor) {
        // 1. Verificar que el estudiante existe (via API del módulo Estudiantes)
        EstudianteInfo estudiante = estudianteApi.buscarPorId(estudianteId)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Estudiante no encontrado: " + estudianteId));

        // 2. Verificar que está matriculado en la materia (via API del módulo Matrículas)
        // MODULAR MONOLITH: esta es la regla de negocio cross-módulo.
        // No hacemos JOIN entre not_notas y mat_matriculas — llamamos a la API.
        if (!matriculaApi.estaMatriculado(estudianteId, materiaId)) {
            throw new ReglaNegocioException(
                    "El estudiante '" + estudiante.nombre() +
                    "' no está matriculado en la materia con id: " + materiaId);
        }

        // 3. Verificar que la materia existe
        if (!matriculaApi.existeMateria(materiaId)) {
            throw new RecursoNoEncontradoException("Materia no encontrada con id: " + materiaId);
        }

        // 4. Validar rango de nota
        validarValorNota(valor);

        // 5. Validar corte
        validarCorte(corte);

        // 6. No duplicar nota (mismo estudiante + materia + corte)
        if (notaRepository.existsByEstudianteIdAndMateriaIdAndCorte(estudianteId, materiaId, corte)) {
            throw new ReglaNegocioException(
                    "Ya existe una nota para el estudiante '" + estudiante.nombre() +
                    "' en el corte " + corte + " de la materia id: " + materiaId +
                    ". Use el endpoint de actualización.");
        }

        // 7. Persistir (solo en not_notas, sin referencias a otras tablas)
        Nota nota = notaRepository.save(new Nota(estudianteId, materiaId, corte, valor));

        // El nombre de la materia se obtiene via MatriculaModuloApi si es necesario
        String nombreMateria = obtenerNombreMateria(estudianteId, materiaId);
        return NotaInfo.fromEntity(nota, estudiante.nombre(), nombreMateria);
    }

    @Transactional(readOnly = true)
    public List<NotaInfo> consultarPorEstudiante(Long estudianteId) {
        EstudianteInfo estudiante = estudianteApi.buscarPorId(estudianteId)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Estudiante no encontrado: " + estudianteId));

        List<Nota> notas = notaRepository.findByEstudianteId(estudianteId);

        // Obtener nombres de materias en batch (minimizar llamadas a MatriculaModuloApi)
        Map<Long, String> nombresMaterias = obtenerNombresMaterias(estudianteId);

        return notas.stream()
                .map(n -> NotaInfo.fromEntity(n, estudiante.nombre(),
                        nombresMaterias.getOrDefault(n.getMateriaId(), "Materia " + n.getMateriaId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<NotaInfo> consultarPorEstudianteYMateria(Long estudianteId, Long materiaId) {
        EstudianteInfo estudiante = estudianteApi.buscarPorId(estudianteId)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Estudiante no encontrado: " + estudianteId));

        String nombreMateria = obtenerNombreMateria(estudianteId, materiaId);

        return notaRepository.findByEstudianteIdAndMateriaId(estudianteId, materiaId).stream()
                .map(n -> NotaInfo.fromEntity(n, estudiante.nombre(), nombreMateria))
                .toList();
    }

    @Transactional(readOnly = true)
    public Optional<PromedioInfo> calcularPromedio(Long estudianteId, Long materiaId) {
        EstudianteInfo estudiante = estudianteApi.buscarPorId(estudianteId)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Estudiante no encontrado: " + estudianteId));

        List<Nota> notas = notaRepository.findByEstudianteIdAndMateriaId(estudianteId, materiaId);
        if (notas.isEmpty()) {
            return Optional.empty();
        }

        // Organizar notas por corte
        Map<Integer, Double> notasPorCorte = notas.stream()
                .collect(Collectors.toMap(Nota::getCorte, Nota::getValor));

        Double n1 = notasPorCorte.get(1);
        Double n2 = notasPorCorte.get(2);
        Double n3 = notasPorCorte.get(3);

        // Calcular promedio ponderado solo con los cortes disponibles
        double suma = 0.0;
        double peso = 0.0;
        if (n1 != null) { suma += n1 * 0.30; peso += 0.30; }
        if (n2 != null) { suma += n2 * 0.30; peso += 0.30; }
        if (n3 != null) { suma += n3 * 0.40; peso += 0.40; }

        double promedio = peso > 0 ? suma / peso : 0.0;
        // Redondear a 2 decimales
        promedio = Math.round(promedio * 100.0) / 100.0;

        String nombreMateria = obtenerNombreMateria(estudianteId, materiaId);

        return Optional.of(new PromedioInfo(
                estudianteId, estudiante.nombre(),
                materiaId, nombreMateria,
                n1, n2, n3,
                promedio,
                promedio >= 3.0
        ));
    }

    // --- Helpers privados ---

    private String obtenerNombreMateria(Long estudianteId, Long materiaId) {
        return matriculaApi.listarMatriculasPorEstudiante(estudianteId).stream()
                .filter(m -> m.materiaId().equals(materiaId))
                .map(m -> m.nombreMateria())
                .findFirst()
                .orElse("Materia " + materiaId);
    }

    private Map<Long, String> obtenerNombresMaterias(Long estudianteId) {
        return matriculaApi.listarMatriculasPorEstudiante(estudianteId).stream()
                .collect(Collectors.toMap(
                        m -> m.materiaId(),
                        m -> m.nombreMateria(),
                        (a, b) -> a  // en caso de duplicado, quedarse con el primero
                ));
    }

    private void validarValorNota(Double valor) {
        if (valor == null || valor < 0.0 || valor > 5.0) {
            throw new ReglaNegocioException(
                    "La nota debe estar entre 0.0 y 5.0. Valor recibido: " + valor);
        }
    }

    private void validarCorte(Integer corte) {
        if (corte == null || corte < 1 || corte > 3) {
            throw new ReglaNegocioException(
                    "El corte debe ser 1, 2 o 3. Valor recibido: " + corte);
        }
    }
}
