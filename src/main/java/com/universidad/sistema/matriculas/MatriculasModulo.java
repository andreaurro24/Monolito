// MODULAR MONOLITH: Fachada del módulo Matrículas.
// Implementa MatriculaModuloApi — el único punto de entrada para que
// otros módulos (Notas) consulten datos de matrículas.
// Vive en el paquete raíz del módulo, fuera de internal/.
package com.universidad.sistema.matriculas;

import com.universidad.sistema.matriculas.api.MatriculaModuloApi;
import com.universidad.sistema.matriculas.api.dto.MatriculaInfo;
import com.universidad.sistema.matriculas.internal.service.MatriculaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * MODULAR MONOLITH: Implementación de la API pública del módulo Matrículas.
 *
 * El módulo Notas inyecta MatriculaModuloApi (la interfaz), no esta clase.
 * Si el módulo se extrajera como microservicio, solo esta clase cambiaría:
 * pasaría de llamadas locales a llamadas HTTP. NotaService no cambiaría.
 */
@Component
@RequiredArgsConstructor
public class MatriculasModulo implements MatriculaModuloApi {

    // MODULAR MONOLITH: Acceso válido — estamos dentro del mismo módulo
    private final MatriculaService matriculaService;

    @Override
    public boolean estaMatriculado(Long estudianteId, Long materiaId) {
        return matriculaService.estaMatriculado(estudianteId, materiaId);
    }

    @Override
    public List<MatriculaInfo> listarMatriculasPorEstudiante(Long estudianteId) {
        return matriculaService.listarPorEstudiante(estudianteId).stream()
                .map(MatriculaInfo::fromEntity)
                .toList();
    }

    @Override
    public boolean existeMateria(Long materiaId) {
        return matriculaService.existeMateria(materiaId);
    }
}
