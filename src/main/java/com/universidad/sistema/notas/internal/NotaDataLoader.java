// MODULAR MONOLITH: DataLoader del módulo Notas.
// Carga notas de ejemplo para los estudiantes ya matriculados.
// @Order(3): se ejecuta después de EstudianteDataLoader (1) y MatriculaDataLoader (2).
package com.universidad.sistema.notas.internal;

import com.universidad.sistema.notas.internal.service.NotaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * MODULAR MONOLITH: Carga de datos de ejemplo del módulo Notas.
 *
 * Notas cargadas para los estudiantes matriculados en el DataLoader de Matrículas:
 * - Ana (1) en Arquitectura (1): cortes 1, 2, 3
 * - Ana (1) en BD (2): cortes 1, 2
 * - Carlos (2) en Arquitectura (1): corte 1
 * - Laura (3) en POO (3): cortes 1, 2, 3
 *
 * IDs de materias: Arquitectura=1, BD=2, POO=3 (creados en MatriculaDataLoader).
 */
@Component
@Order(3)
@RequiredArgsConstructor
@Slf4j
public class NotaDataLoader implements ApplicationRunner {

    private final NotaService notaService;

    @Override
    public void run(ApplicationArguments args) {
        log.info("=== [Módulo Notas] Cargando datos de ejemplo ===");

        // Ana (1) en Arquitectura (1) — notas completas (aprueba con promedio 4.0)
        notaService.registrarNota(1L, 1L, 1, 4.0);
        notaService.registrarNota(1L, 1L, 2, 3.8);
        notaService.registrarNota(1L, 1L, 3, 4.2);

        // Ana (1) en BD (2) — solo 2 cortes
        notaService.registrarNota(1L, 2L, 1, 3.5);
        notaService.registrarNota(1L, 2L, 2, 4.0);

        // Ana (1) en POO (3) — nota baja en corte 1
        notaService.registrarNota(1L, 3L, 1, 2.5);

        // Carlos (2) en Arquitectura (1)
        notaService.registrarNota(2L, 1L, 1, 3.0);
        notaService.registrarNota(2L, 1L, 2, 3.5);

        // Carlos (2) en BD (2)
        notaService.registrarNota(2L, 2L, 1, 4.5);

        // Laura (3) en POO (3) — notas completas (aprueba)
        notaService.registrarNota(3L, 3L, 1, 3.8);
        notaService.registrarNota(3L, 3L, 2, 4.0);
        notaService.registrarNota(3L, 3L, 3, 4.5);

        // Andrés (4) en Arquitectura (1)
        notaService.registrarNota(4L, 1L, 1, 2.8);

        // Valentina (5) en BD (2)
        notaService.registrarNota(5L, 2L, 1, 4.8);
        notaService.registrarNota(5L, 2L, 2, 4.5);
        notaService.registrarNota(5L, 2L, 3, 5.0);

        log.info("=== [Módulo Notas] 16 notas de ejemplo cargadas ===");
    }
}
