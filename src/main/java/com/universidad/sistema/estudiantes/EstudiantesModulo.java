// MODULAR MONOLITH: Fachada del módulo Estudiantes.
// Esta clase es el PUENTE entre la API pública (api/) y la
// implementación interna (internal/). Vive en el paquete raíz
// del módulo (no en internal/) para ser visible como @Component.
//
// Es el único punto de entrada para que OTROS módulos consulten
// datos de estudiantes. Implementa EstudianteModuloApi.
package com.universidad.sistema.estudiantes;

import com.universidad.sistema.estudiantes.api.EstudianteModuloApi;
import com.universidad.sistema.estudiantes.api.dto.EstudianteInfo;
import com.universidad.sistema.estudiantes.internal.service.EstudianteService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * MODULAR MONOLITH: Implementación de la API pública del módulo Estudiantes.
 *
 * Patrón Facade: delega en EstudianteService (internal/) pero expone
 * solo EstudianteInfo (DTO público). Los módulos Notas y Matrículas
 * inyectan EstudianteModuloApi (la interfaz), no esta clase.
 *
 * Si el módulo se extrajera como microservicio, se reemplazaría esta
 * clase por una implementación que haga llamadas HTTP. El resto no cambia.
 */
@Component
@RequiredArgsConstructor
public class EstudiantesModulo implements EstudianteModuloApi {

    // MODULAR MONOLITH: Acceso válido — estamos dentro del mismo módulo
    private final EstudianteService estudianteService;

    @Override
    public Optional<EstudianteInfo> buscarPorId(Long id) {
        return estudianteService.buscarPorId(id)
                .map(EstudianteInfo::fromEntity);
    }

    @Override
    public Optional<EstudianteInfo> buscarPorCodigo(String codigo) {
        return estudianteService.buscarPorCodigo(codigo)
                .map(EstudianteInfo::fromEntity);
    }

    @Override
    public List<EstudianteInfo> listarTodos() {
        return estudianteService.listarTodos().stream()
                .map(EstudianteInfo::fromEntity)
                .toList();
    }

    @Override
    public boolean existe(Long id) {
        return estudianteService.existe(id);
    }
}
