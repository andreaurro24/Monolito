// MODULAR MONOLITH: Test del módulo Matrículas con mock de EstudianteModuloApi.
// Demuestra que MatriculaService se puede probar en aislamiento completo:
// no necesita el módulo Estudiantes real para verificar existencia.
// El mock de EstudianteModuloApi simula la frontera del módulo.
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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * MODULAR MONOLITH: Tests unitarios del módulo Matrículas.
 *
 * La dependencia con el módulo Estudiantes se prueba mediante mock de
 * EstudianteModuloApi. Esto garantiza:
 * 1. Tests rápidos sin contexto Spring ni base de datos.
 * 2. Aislamiento real: el módulo Matrículas no conoce la implementación
 *    de EstudianteService ni EstudianteRepository.
 * 3. Preparación para migración: el día que Estudiantes sea microservicio,
 *    estos tests siguen pasando sin cambios.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("MatriculaService — Tests de aislamiento modular")
class MatriculaServiceTest {

    @Mock
    private MatriculaRepository matriculaRepository;

    @Mock
    private MateriaRepository materiaRepository;

    @Mock
    private PeriodoRepository periodoRepository;

    // MODULAR MONOLITH: mockeamos la INTERFAZ pública, no EstudianteService
    @Mock
    private EstudianteModuloApi estudianteApi;

    @InjectMocks
    private MatriculaService matriculaService;

    private Materia materiaExistente;
    private Periodo periodoExistente;

    @BeforeEach
    void setUp() {
        materiaExistente = new Materia("Arquitectura de Software", "ARQSW-001", 3);
        materiaExistente.setId(10L);
        periodoExistente = new Periodo("2026-1", true);
        periodoExistente.setId(1L);
    }

    @Nested
    @DisplayName("matricular()")
    class Matricular {

        @Test
        @DisplayName("debe lanzar excepción cuando el estudiante no existe en el módulo Estudiantes")
        void cuandoEstudianteNoExiste_lanzaExcepcion() {
            // MODULAR MONOLITH: el mock simula que EstudianteModuloApi dice "no existe".
            // En producción esto es una llamada al mismo proceso (monolito).
            // Si fuera microservicio, sería una llamada HTTP que devuelve false.
            when(estudianteApi.existe(99L)).thenReturn(false);

            assertThatThrownBy(() ->
                    matriculaService.matricular(99L, 10L, 1L))
                    .isInstanceOf(RecursoNoEncontradoException.class)
                    .hasMessageContaining("Estudiante no encontrado con id: 99");

            // Verificar que no se intentó crear la matrícula
            verify(matriculaRepository, never()).save(any());
        }

        @Test
        @DisplayName("debe lanzar excepción cuando se supera el límite de 7 materias")
        void cuandoSuperaLimiteMaterias_lanzaExcepcion() {
            when(estudianteApi.existe(1L)).thenReturn(true);
            when(materiaRepository.findById(10L)).thenReturn(Optional.of(materiaExistente));
            when(periodoRepository.findById(1L)).thenReturn(Optional.of(periodoExistente));
            when(matriculaRepository.existsByEstudianteIdAndMateriaIdAndPeriodoId(1L, 10L, 1L))
                    .thenReturn(false);
            // Simular que ya tiene 7 materias en el periodo
            when(matriculaRepository.contarMatriculasPorEstudianteYPeriodo(1L, 1L))
                    .thenReturn(7L);

            assertThatThrownBy(() ->
                    matriculaService.matricular(1L, 10L, 1L))
                    .isInstanceOf(ReglaNegocioException.class)
                    .hasMessageContaining("7 materias");

            verify(matriculaRepository, never()).save(any());
        }

        @Test
        @DisplayName("debe lanzar excepción cuando la matrícula es duplicada")
        void cuandoMatriculaDuplicada_lanzaExcepcion() {
            when(estudianteApi.existe(1L)).thenReturn(true);
            when(materiaRepository.findById(10L)).thenReturn(Optional.of(materiaExistente));
            when(periodoRepository.findById(1L)).thenReturn(Optional.of(periodoExistente));
            // Matrícula ya existe
            when(matriculaRepository.existsByEstudianteIdAndMateriaIdAndPeriodoId(1L, 10L, 1L))
                    .thenReturn(true);

            assertThatThrownBy(() ->
                    matriculaService.matricular(1L, 10L, 1L))
                    .isInstanceOf(ReglaNegocioException.class)
                    .hasMessageContaining("ya está matriculado");

            verify(matriculaRepository, never()).save(any());
        }

        @Test
        @DisplayName("debe lanzar excepción cuando la materia no existe")
        void cuandoMateriaNoExiste_lanzaExcepcion() {
            when(estudianteApi.existe(1L)).thenReturn(true);
            when(materiaRepository.findById(999L)).thenReturn(Optional.empty());

            assertThatThrownBy(() ->
                    matriculaService.matricular(1L, 999L, 1L))
                    .isInstanceOf(RecursoNoEncontradoException.class)
                    .hasMessageContaining("Materia no encontrada");

            verify(matriculaRepository, never()).save(any());
        }

        @Test
        @DisplayName("debe matricular exitosamente cuando todas las validaciones pasan")
        void cuandoTodasValidacionesPasan_matriculaExitosamente() {
            when(estudianteApi.existe(1L)).thenReturn(true);
            when(materiaRepository.findById(10L)).thenReturn(Optional.of(materiaExistente));
            when(periodoRepository.findById(1L)).thenReturn(Optional.of(periodoExistente));
            when(matriculaRepository.existsByEstudianteIdAndMateriaIdAndPeriodoId(1L, 10L, 1L))
                    .thenReturn(false);
            when(matriculaRepository.contarMatriculasPorEstudianteYPeriodo(1L, 1L))
                    .thenReturn(3L);  // Ya tiene 3, puede añadir más

            Matricula matriculaGuardada = new Matricula(1L, materiaExistente, periodoExistente);
            matriculaGuardada.setId(50L);
            when(matriculaRepository.save(any(Matricula.class))).thenReturn(matriculaGuardada);

            Matricula resultado = matriculaService.matricular(1L, 10L, 1L);

            assertThat(resultado).isNotNull();
            assertThat(resultado.getEstudianteId()).isEqualTo(1L);
            assertThat(resultado.getMateria().getNombre()).isEqualTo("Arquitectura de Software");

            verify(matriculaRepository, times(1)).save(any(Matricula.class));
            // MODULAR MONOLITH: verificar que se usó la API del módulo Estudiantes (no un repo)
            verify(estudianteApi, times(1)).existe(1L);
        }
    }
}
