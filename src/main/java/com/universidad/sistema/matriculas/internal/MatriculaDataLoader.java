// MODULAR MONOLITH: DataLoader del módulo Matrículas.
// Crea materias, un periodo activo y matricula estudiantes.
// @Order(2): se ejecuta después del EstudianteDataLoader (@Order(1))
// porque necesita que los estudiantes con IDs 1-5 existan.
package com.universidad.sistema.matriculas.internal;

import com.universidad.sistema.matriculas.internal.service.MatriculaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * MODULAR MONOLITH: Carga de datos de ejemplo del módulo Matrículas.
 *
 * Materias creadas:
 * - Arquitectura de Software (ARQSW-001)
 * - Bases de Datos (BD-001)
 * - Programación Orientada a Objetos (POO-001)
 *
 * Periodo activo: 2026-1
 *
 * Matrículas de ejemplo (IDs de estudiantes 1-5 creados por EstudianteDataLoader):
 * - Est 1 (Ana): Arquitectura, BD, POO
 * - Est 2 (Carlos): Arquitectura, BD
 * - Est 3 (Laura): POO
 */
@Component
@Order(2)
@RequiredArgsConstructor
@Slf4j
public class MatriculaDataLoader implements ApplicationRunner {

    private final MatriculaService matriculaService;

    @Override
    public void run(ApplicationArguments args) {
        log.info("=== [Módulo Matrículas] Cargando datos de ejemplo ===");

        // Crear materias
        var arquitectura = matriculaService.crearMateria("Arquitectura de Software", "ARQSW-001", 3);
        var baseDatos    = matriculaService.crearMateria("Bases de Datos", "BD-001", 3);
        var poo          = matriculaService.crearMateria("Programación Orientada a Objetos", "POO-001", 3);

        // Crear periodo activo
        var periodo = matriculaService.crearPeriodo("2026-1", true);

        Long pid = periodo.getId();
        Long aidArq = arquitectura.getId();
        Long aidBD  = baseDatos.getId();
        Long aidPOO = poo.getId();

        // Matricular estudiantes (IDs 1-5 creados en @Order(1))
        matriculaService.matricular(1L, aidArq, pid);
        matriculaService.matricular(1L, aidBD,  pid);
        matriculaService.matricular(1L, aidPOO, pid);

        matriculaService.matricular(2L, aidArq, pid);
        matriculaService.matricular(2L, aidBD,  pid);

        matriculaService.matricular(3L, aidPOO, pid);

        matriculaService.matricular(4L, aidArq, pid);
        matriculaService.matricular(4L, aidPOO, pid);

        matriculaService.matricular(5L, aidBD,  pid);

        log.info("=== [Módulo Matrículas] 3 materias, 1 periodo, 9 matrículas cargadas ===");
    }
}
