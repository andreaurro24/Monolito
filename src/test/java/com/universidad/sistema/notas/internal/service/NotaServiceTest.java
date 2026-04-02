// MODULAR MONOLITH: Test del módulo Notas con mocks de APIs externas.
// Este test demuestra el aislamiento del módulo: NotaService se prueba
// sin necesitar los módulos Estudiantes ni Matrículas reales.
// Los mocks de EstudianteModuloApi y MatriculaModuloApi reemplazan
// exactamente lo que reemplazaría una llamada HTTP si los módulos
// fueran microservicios.
package com.universidad.sistema.notas.internal.service;

import com.universidad.sistema.estudiantes.api.EstudianteModuloApi;
import com.universidad.sistema.estudiantes.api.dto.EstudianteInfo;
import com.universidad.sistema.matriculas.api.MatriculaModuloApi;
import com.universidad.sistema.matriculas.api.dto.MatriculaInfo;
import com.universidad.sistema.notas.api.dto.NotaInfo;
import com.universidad.sistema.notas.api.dto.PromedioInfo;
import com.universidad.sistema.notas.internal.model.Nota;
import com.universidad.sistema.notas.internal.repository.NotaRepository;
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

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * MODULAR MONOLITH: Tests unitarios del módulo Notas.
 *
 * Se usan mocks de EstudianteModuloApi y MatriculaModuloApi para demostrar que:
 * 1. NotaService solo depende de las interfaces, no de implementaciones.
 * 2. El módulo Notas puede testearse en completo aislamiento.
 * 3. Si las APIs cambian de llamada local a HTTP, estos tests siguen válidos.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("NotaService — Tests de aislamiento modular")
class NotaServiceTest {

    @Mock
    private NotaRepository notaRepository;

    // MODULAR MONOLITH: mockeamos la INTERFAZ pública, no la implementación
    @Mock
    private EstudianteModuloApi estudianteApi;

    // MODULAR MONOLITH: mockeamos la INTERFAZ pública, no la implementación
    @Mock
    private MatriculaModuloApi matriculaApi;

    @InjectMocks
    private NotaService notaService;

    private EstudianteInfo estudianteExistente;
    private MatriculaInfo matriculaExistente;

    @BeforeEach
    void setUp() {
        estudianteExistente = new EstudianteInfo(1L, "Ana García", "EST-001", "ana@unisabana.edu.co");
        matriculaExistente = new MatriculaInfo(1L, 1L, 10L, "Arquitectura de Software", 1L, "2026-1");
    }

    @Nested
    @DisplayName("registrarNota()")
    class RegistrarNota {

        @Test
        @DisplayName("debe lanzar excepción cuando el estudiante no existe")
        void cuandoEstudianteNoExiste_lanzaExcepcion() {
            // MODULAR MONOLITH: el mock simula lo que haría una llamada HTTP
            // a un microservicio de estudiantes que devuelve 404.
            when(estudianteApi.buscarPorId(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() ->
                    notaService.registrarNota(99L, 10L, 1, 4.0))
                    .isInstanceOf(RecursoNoEncontradoException.class)
                    .hasMessageContaining("Estudiante no encontrado: 99");

            // Verificar que nunca se consultó la matrícula (falla rápido)
            verify(matriculaApi, never()).estaMatriculado(anyLong(), anyLong());
            verify(notaRepository, never()).save(any());
        }

        @Test
        @DisplayName("debe lanzar excepción cuando el estudiante no está matriculado")
        void cuandoNoEstaMatriculado_lanzaExcepcion() {
            when(estudianteApi.buscarPorId(1L)).thenReturn(Optional.of(estudianteExistente));
            // MODULAR MONOLITH: el mock simula que MatriculaModuloApi dice "no matriculado"
            // (equivalente a que el microservicio de matrículas devuelva false)
            when(matriculaApi.estaMatriculado(1L, 10L)).thenReturn(false);

            assertThatThrownBy(() ->
                    notaService.registrarNota(1L, 10L, 1, 4.0))
                    .isInstanceOf(ReglaNegocioException.class)
                    .hasMessageContaining("no está matriculado");

            verify(notaRepository, never()).save(any());
        }

        @Test
        @DisplayName("debe lanzar excepción cuando el valor de la nota está fuera de rango")
        void cuandoNotaFueraDeRango_lanzaExcepcion() {
            when(estudianteApi.buscarPorId(1L)).thenReturn(Optional.of(estudianteExistente));
            when(matriculaApi.estaMatriculado(1L, 10L)).thenReturn(true);
            when(matriculaApi.existeMateria(10L)).thenReturn(true);

            assertThatThrownBy(() ->
                    notaService.registrarNota(1L, 10L, 1, 5.1))
                    .isInstanceOf(ReglaNegocioException.class)
                    .hasMessageContaining("0.0 y 5.0");

            assertThatThrownBy(() ->
                    notaService.registrarNota(1L, 10L, 1, -0.1))
                    .isInstanceOf(ReglaNegocioException.class)
                    .hasMessageContaining("0.0 y 5.0");
        }

        @Test
        @DisplayName("debe lanzar excepción cuando ya existe nota para ese corte")
        void cuandoNotaDuplicada_lanzaExcepcion() {
            when(estudianteApi.buscarPorId(1L)).thenReturn(Optional.of(estudianteExistente));
            when(matriculaApi.estaMatriculado(1L, 10L)).thenReturn(true);
            when(matriculaApi.existeMateria(10L)).thenReturn(true);
            when(notaRepository.existsByEstudianteIdAndMateriaIdAndCorte(1L, 10L, 1))
                    .thenReturn(true);

            assertThatThrownBy(() ->
                    notaService.registrarNota(1L, 10L, 1, 4.0))
                    .isInstanceOf(ReglaNegocioException.class)
                    .hasMessageContaining("Ya existe una nota");
        }

        @Test
        @DisplayName("debe registrar la nota exitosamente cuando todas las validaciones pasan")
        void cuandoTodasValidacionesPasan_registraExitosamente() {
            // Preparar mocks
            when(estudianteApi.buscarPorId(1L)).thenReturn(Optional.of(estudianteExistente));
            when(matriculaApi.estaMatriculado(1L, 10L)).thenReturn(true);
            when(matriculaApi.existeMateria(10L)).thenReturn(true);
            when(notaRepository.existsByEstudianteIdAndMateriaIdAndCorte(1L, 10L, 1))
                    .thenReturn(false);
            when(matriculaApi.listarMatriculasPorEstudiante(1L))
                    .thenReturn(List.of(matriculaExistente));

            Nota notaGuardada = new Nota(1L, 10L, 1, 4.0);
            notaGuardada.setId(100L); // simular ID generado por BD
            // Usar reflección-libre: el setter está disponible
            when(notaRepository.save(any(Nota.class))).thenReturn(notaGuardada);

            // Ejecutar
            NotaInfo resultado = notaService.registrarNota(1L, 10L, 1, 4.0);

            // Verificar
            assertThat(resultado).isNotNull();
            assertThat(resultado.estudianteId()).isEqualTo(1L);
            assertThat(resultado.valor()).isEqualTo(4.0);
            assertThat(resultado.corte()).isEqualTo(1);
            assertThat(resultado.nombreEstudiante()).isEqualTo("Ana García");

            // Verificar que se persistió exactamente una vez
            verify(notaRepository, times(1)).save(any(Nota.class));
        }
    }

    @Nested
    @DisplayName("calcularPromedio()")
    class CalcularPromedio {

        @Test
        @DisplayName("debe calcular promedio ponderado correctamente (30-30-40)")
        void calcularPromedioPonderado() {
            when(estudianteApi.buscarPorId(1L)).thenReturn(Optional.of(estudianteExistente));
            when(matriculaApi.listarMatriculasPorEstudiante(1L))
                    .thenReturn(List.of(matriculaExistente));

            Nota n1 = new Nota(1L, 10L, 1, 4.0);
            Nota n2 = new Nota(1L, 10L, 2, 3.0);
            Nota n3 = new Nota(1L, 10L, 3, 5.0);
            when(notaRepository.findByEstudianteIdAndMateriaId(1L, 10L))
                    .thenReturn(List.of(n1, n2, n3));

            Optional<PromedioInfo> resultado = notaService.calcularPromedio(1L, 10L);

            assertThat(resultado).isPresent();
            PromedioInfo promedio = resultado.get();
            // 4.0*0.3 + 3.0*0.3 + 5.0*0.4 = 1.2 + 0.9 + 2.0 = 4.1
            assertThat(promedio.promedioPonderado()).isEqualTo(4.1);
            assertThat(promedio.aprobado()).isTrue();
        }

        @Test
        @DisplayName("debe marcar como reprobado cuando promedio < 3.0")
        void cuandoPromedioMenorA3_marcaReprobado() {
            when(estudianteApi.buscarPorId(1L)).thenReturn(Optional.of(estudianteExistente));
            when(matriculaApi.listarMatriculasPorEstudiante(1L))
                    .thenReturn(List.of(matriculaExistente));

            Nota n1 = new Nota(1L, 10L, 1, 1.5);
            Nota n2 = new Nota(1L, 10L, 2, 2.0);
            Nota n3 = new Nota(1L, 10L, 3, 2.5);
            when(notaRepository.findByEstudianteIdAndMateriaId(1L, 10L))
                    .thenReturn(List.of(n1, n2, n3));

            Optional<PromedioInfo> resultado = notaService.calcularPromedio(1L, 10L);

            assertThat(resultado).isPresent();
            assertThat(resultado.get().aprobado()).isFalse();
            assertThat(resultado.get().promedioPonderado()).isLessThan(3.0);
        }

        @Test
        @DisplayName("debe retornar Optional.empty() si no hay notas")
        void cuandoNoHayNotas_retornaEmpty() {
            when(estudianteApi.buscarPorId(1L)).thenReturn(Optional.of(estudianteExistente));
            when(notaRepository.findByEstudianteIdAndMateriaId(1L, 10L))
                    .thenReturn(List.of());

            Optional<PromedioInfo> resultado = notaService.calcularPromedio(1L, 10L);

            assertThat(resultado).isEmpty();
        }
    }
}
