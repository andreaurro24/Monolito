// MODULAR MONOLITH: Controlador REST del módulo Matrículas.
// Expone la API HTTP en /api/matriculas y /api/materias.
// Convierte entidades internas → DTOs públicos antes de responder.
package com.universidad.sistema.matriculas.internal.controller;

import com.universidad.sistema.matriculas.api.dto.MatriculaInfo;
import com.universidad.sistema.matriculas.internal.model.Materia;
import com.universidad.sistema.matriculas.internal.service.MatriculaService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * MODULAR MONOLITH: Controlador HTTP del módulo Matrículas.
 *
 * Las respuestas usan MatriculaInfo (DTO público de api/dto/).
 * Las entidades Matricula, Materia y Periodo nunca llegan al cliente.
 */
@RestController
@RequiredArgsConstructor
public class MatriculaController {

    private final MatriculaService matriculaService;

    // --- Endpoints de Matrículas ---

    @PostMapping("/api/matriculas")
    public ResponseEntity<MatriculaInfo> matricular(
            @Valid @RequestBody MatricularRequest request) {
        var matricula = matriculaService.matricular(
                request.estudianteId(), request.materiaId(), request.periodoId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(MatriculaInfo.fromEntity(matricula));
    }

    @GetMapping("/api/matriculas/estudiante/{estudianteId}")
    public List<MatriculaInfo> listarPorEstudiante(@PathVariable Long estudianteId) {
        return matriculaService.listarPorEstudiante(estudianteId).stream()
                .map(MatriculaInfo::fromEntity)
                .toList();
    }

    @GetMapping("/api/matriculas/verificar")
    public boolean verificarMatricula(@RequestParam Long estudianteId,
                                       @RequestParam Long materiaId) {
        return matriculaService.estaMatriculado(estudianteId, materiaId);
    }

    // --- Endpoints de Materias ---

    @GetMapping("/api/materias")
    public List<MateriaResponse> listarMaterias() {
        return matriculaService.listarMaterias().stream()
                .map(m -> new MateriaResponse(m.getId(), m.getNombre(), m.getCodigo(), m.getCreditos()))
                .toList();
    }

    @PostMapping("/api/materias")
    public ResponseEntity<MateriaResponse> crearMateria(
            @Valid @RequestBody CrearMateriaRequest request) {
        Materia materia = matriculaService.crearMateria(
                request.nombre(), request.codigo(), request.creditos());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new MateriaResponse(materia.getId(), materia.getNombre(),
                        materia.getCodigo(), materia.getCreditos()));
    }

    // --- Request / Response DTOs (internos al controlador) ---

    public record MatricularRequest(
            @NotNull Long estudianteId,
            @NotNull Long materiaId,
            @NotNull Long periodoId
    ) {}

    public record CrearMateriaRequest(
            @NotBlank String nombre,
            @NotBlank String codigo,
            Integer creditos
    ) {}

    public record MateriaResponse(Long id, String nombre, String codigo, Integer creditos) {}
}
