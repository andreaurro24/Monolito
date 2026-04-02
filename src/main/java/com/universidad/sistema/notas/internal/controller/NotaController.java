// MODULAR MONOLITH: Controlador REST del módulo Notas.
// Expone la API HTTP en /api/notas.
// Devuelve NotaInfo y PromedioInfo (DTOs públicos de api/dto/).
package com.universidad.sistema.notas.internal.controller;

import com.universidad.sistema.notas.api.dto.NotaInfo;
import com.universidad.sistema.notas.api.dto.PromedioInfo;
import com.universidad.sistema.notas.internal.service.NotaService;
import com.universidad.sistema.shared.exception.RecursoNoEncontradoException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * MODULAR MONOLITH: Controlador HTTP del módulo Notas.
 *
 * Las respuestas son DTOs públicos (NotaInfo, PromedioInfo).
 * La entidad Nota.java nunca sale de internal/model/.
 */
@RestController
@RequestMapping("/api/notas")
@RequiredArgsConstructor
public class NotaController {

    private final NotaService notaService;

    @PostMapping
    public ResponseEntity<NotaInfo> registrarNota(@Valid @RequestBody RegistrarNotaRequest request) {
        NotaInfo nota = notaService.registrarNota(
                request.estudianteId(),
                request.materiaId(),
                request.corte(),
                request.valor());
        return ResponseEntity.status(HttpStatus.CREATED).body(nota);
    }

    @GetMapping("/estudiante/{estudianteId}")
    public List<NotaInfo> consultarPorEstudiante(@PathVariable Long estudianteId) {
        return notaService.consultarPorEstudiante(estudianteId);
    }

    @GetMapping("/estudiante/{estudianteId}/materia/{materiaId}")
    public List<NotaInfo> consultarPorEstudianteYMateria(
            @PathVariable Long estudianteId,
            @PathVariable Long materiaId) {
        return notaService.consultarPorEstudianteYMateria(estudianteId, materiaId);
    }

    @GetMapping("/estudiante/{estudianteId}/materia/{materiaId}/promedio")
    public PromedioInfo calcularPromedio(
            @PathVariable Long estudianteId,
            @PathVariable Long materiaId) {
        return notaService.calcularPromedio(estudianteId, materiaId)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No hay notas para el estudiante " + estudianteId +
                        " en la materia " + materiaId));
    }

    // --- Request DTO (interno al controlador) ---

    public record RegistrarNotaRequest(
            @NotNull(message = "El id del estudiante es obligatorio") Long estudianteId,
            @NotNull(message = "El id de la materia es obligatorio") Long materiaId,
            @NotNull @Min(1) @Max(3) Integer corte,
            @NotNull Double valor
    ) {}
}
