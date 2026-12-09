package com.bancoestudio.domain.port.in;

import com.bancoestudio.domain.model.CalificacionDetalle;
import com.bancoestudio.domain.model.CalificacionesAsesor;

import java.util.Optional;

public interface CalificacionAsesorUseCase {

    /** Público: reseñas de un asesor con su promedio y la cantidad por estrella. */
    CalificacionesAsesor listar(Long asesorId);

    Optional<CalificacionDetalle> obtenerMia(Long asesorId, Long estudianteId);

    /** Crea la reseña del estudiante o, si ya existía, la reemplaza. */
    CalificacionDetalle calificar(CalificarCommand command);

    void eliminarMia(Long asesorId, Long estudianteId);

    /** SUB_ADMIN o ADMIN_JEFE: retira una reseña ofensiva o falsa. */
    void eliminarComoModerador(Long calificacionId, Long moderadorId);

    record CalificarCommand(Long asesorId, Long estudianteId, Integer puntuacion, String comentario) {
    }
}
