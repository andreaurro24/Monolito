// MODULAR MONOLITH: Fachada del módulo Notas.
// Implementa NotaModuloApi — exposición pública del módulo.
// Vive en el paquete raíz del módulo, fuera de internal/.
package com.universidad.sistema.notas;

import com.universidad.sistema.notas.api.NotaModuloApi;
import com.universidad.sistema.notas.api.dto.NotaInfo;
import com.universidad.sistema.notas.api.dto.PromedioInfo;
import com.universidad.sistema.notas.internal.service.NotaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * MODULAR MONOLITH: Implementación de la API pública del módulo Notas.
 *
 * Actualmente ningún módulo depende de NotasModulo, pero la fachada
 * existe para mantener la consistencia arquitectónica y facilitar
 * la eventual extracción del módulo como microservicio.
 */
@Component
@RequiredArgsConstructor
public class NotasModulo implements NotaModuloApi {

    // MODULAR MONOLITH: Acceso válido — estamos dentro del mismo módulo
    private final NotaService notaService;

    @Override
    public List<NotaInfo> consultarNotasPorEstudiante(Long estudianteId) {
        return notaService.consultarPorEstudiante(estudianteId);
    }

    @Override
    public List<NotaInfo> consultarNotasPorEstudianteYMateria(Long estudianteId, Long materiaId) {
        return notaService.consultarPorEstudianteYMateria(estudianteId, materiaId);
    }

    @Override
    public Optional<PromedioInfo> calcularPromedio(Long estudianteId, Long materiaId) {
        return notaService.calcularPromedio(estudianteId, materiaId);
    }
}
