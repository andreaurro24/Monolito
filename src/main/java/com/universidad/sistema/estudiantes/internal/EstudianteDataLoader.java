// MODULAR MONOLITH: DataLoader del módulo Estudiantes.
// Cada módulo es responsable de cargar sus propios datos de ejemplo.
// Esto refuerza la autonomía del módulo: no hay un DataLoader global
// que conozca las entrañas de todos los módulos.
package com.universidad.sistema.estudiantes.internal;

import com.universidad.sistema.estudiantes.internal.service.EstudianteService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * MODULAR MONOLITH: Carga de datos de ejemplo del módulo Estudiantes.
 *
 * Se ejecuta con @Order(1) porque los otros módulos dependen de que
 * los estudiantes existan primero (MatriculaService valida que el
 * estudiante exista antes de matricularlo).
 */
@Component
@Order(1)
@RequiredArgsConstructor
@Slf4j
public class EstudianteDataLoader implements ApplicationRunner {

    private final EstudianteService estudianteService;

    @Override
    public void run(ApplicationArguments args) {
        log.info("=== [Módulo Estudiantes] Cargando datos de ejemplo ===");

        estudianteService.crear("Ana García López",       "EST-001", "ana.garcia@unisabana.edu.co");
        estudianteService.crear("Carlos Martínez Ruiz",  "EST-002", "carlos.martinez@unisabana.edu.co");
        estudianteService.crear("Laura Rodríguez Silva", "EST-003", "laura.rodriguez@unisabana.edu.co");
        estudianteService.crear("Andrés Pérez Gómez",    "EST-004", "andres.perez@unisabana.edu.co");
        estudianteService.crear("Valentina Torres Cruz", "EST-005", "valentina.torres@unisabana.edu.co");

        log.info("=== [Módulo Estudiantes] 5 estudiantes cargados ===");
    }
}
