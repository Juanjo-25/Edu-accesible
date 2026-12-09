package com.bancoestudio.domain.port.out;

import com.bancoestudio.domain.model.CalificacionAsesor;
import com.bancoestudio.domain.model.ResumenCalificaciones;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface CalificacionAsesorRepositoryPort {

    CalificacionAsesor guardar(CalificacionAsesor calificacion);

    Optional<CalificacionAsesor> buscarPorId(Long id);

    Optional<CalificacionAsesor> buscarPorAsesorYEstudiante(Long asesorId, Long estudianteId);

    /** Más recientes primero. */
    List<CalificacionAsesor> listarPorAsesor(Long asesorId);

    /** Promedio y total por asesor en una sola consulta; los asesores sin reseñas no aparecen en el mapa. */
    Map<Long, ResumenCalificaciones> resumirPorAsesores(Collection<Long> asesorIds);

    void eliminar(Long id);
}
