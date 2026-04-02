// MODULAR MONOLITH: Controlador REST del módulo Estudiantes.
// Expone la API HTTP del módulo en /api/estudiantes.
// Usa EstudianteService (interno) y devuelve EstudianteInfo (público).
package com.universidad.sistema.estudiantes.internal.controller;

import com.universidad.sistema.estudiantes.api.dto.EstudianteInfo;
import com.universidad.sistema.estudiantes.internal.service.EstudianteService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * MODULAR MONOLITH: Controlador HTTP del módulo Estudiantes.
 *
 * Importante: este controlador convierte entidades → EstudianteInfo (DTO público)
 * antes de responder. La entidad Estudiante.java NUNCA llega al cliente HTTP.
 */
@RestController
@RequestMapping("/api/estudiantes")
@RequiredArgsConstructor
public class EstudianteController {

    private final EstudianteService estudianteService;

    @GetMapping
    public List<EstudianteInfo> listarTodos() {
        return estudianteService.listarTodos().stream()
                .map(EstudianteInfo::fromEntity)
                .toList();
    }

    @GetMapping("/{id}")
    public EstudianteInfo buscarPorId(@PathVariable Long id) {
        return EstudianteInfo.fromEntity(estudianteService.buscarPorIdOFallar(id));
    }

    @GetMapping("/codigo/{codigo}")
    public EstudianteInfo buscarPorCodigo(@PathVariable String codigo) {
        return estudianteService.buscarPorCodigo(codigo)
                .map(EstudianteInfo::fromEntity)
                .orElseThrow(() -> new com.universidad.sistema.shared.exception.RecursoNoEncontradoException(
                        "Estudiante no encontrado con código: " + codigo));
    }

    @PostMapping
    public ResponseEntity<EstudianteInfo> crear(@Valid @RequestBody CrearEstudianteRequest request) {
        var estudiante = estudianteService.crear(request.nombre(), request.codigo(), request.email());
        return ResponseEntity.status(HttpStatus.CREATED).body(EstudianteInfo.fromEntity(estudiante));
    }

    @PutMapping("/{id}")
    public EstudianteInfo actualizar(@PathVariable Long id,
                                     @Valid @RequestBody ActualizarEstudianteRequest request) {
        return EstudianteInfo.fromEntity(
                estudianteService.actualizar(id, request.nombre(), request.email()));
    }

    // --- Request DTOs (internos al controlador) ---

    public record CrearEstudianteRequest(
            @NotBlank(message = "El nombre es obligatorio") String nombre,
            @NotBlank(message = "El código es obligatorio") String codigo,
            @Email @NotBlank(message = "El email es obligatorio") String email
    ) {}

    public record ActualizarEstudianteRequest(
            @NotBlank(message = "El nombre es obligatorio") String nombre,
            @Email @NotBlank(message = "El email es obligatorio") String email
    ) {}
}
