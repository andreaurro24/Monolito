// MODULAR MONOLITH: Contrato público del módulo Notas.
// Define lo que otros módulos pueden consultar sobre notas y promedios.
// Actualmente ningún otro módulo depende de Notas, pero la interfaz
// existe para mantener consistencia arquitectónica.
package com.universidad.sistema.notas.api;

import com.universidad.sistema.notas.api.dto.NotaInfo;
import com.universidad.sistema.notas.api.dto.PromedioInfo;

import java.util.List;
import java.util.Optional;

/**
 * MODULAR MONOLITH: API pública del módulo Notas.
 *
 * El módulo Notas está en el extremo de la cadena de dependencias:
 * depende de Estudiantes y Matrículas, pero ningún módulo depende de él.
 * Esta interfaz existe por consistencia y para facilitar testing.
 */
public interface NotaModuloApi {

    List<NotaInfo> consultarNotasPorEstudiante(Long estudianteId);

    List<NotaInfo> consultarNotasPorEstudianteYMateria(Long estudianteId, Long materiaId);

    Optional<PromedioInfo> calcularPromedio(Long estudianteId, Long materiaId);
}
