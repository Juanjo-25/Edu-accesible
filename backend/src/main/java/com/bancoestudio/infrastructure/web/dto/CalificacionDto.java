package com.bancoestudio.infrastructure.web.dto;

import com.bancoestudio.domain.model.CalificacionAsesor;
import com.bancoestudio.domain.model.CalificacionDetalle;
import com.bancoestudio.domain.model.CalificacionesAsesor;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public final class CalificacionDto {

    private CalificacionDto() {
    }

    public record CalificarRequest(
            @NotNull(message = "Elige de 1 a 5 estrellas")
            @Min(value = 1, message = "La calificación mínima es 1 estrella")
            @Max(value = 5, message = "La calificación máxima es 5 estrellas") Integer puntuacion,
            @Size(max = 1000, message = "El comentario admite máximo 1000 caracteres") String comentario
    ) {
    }

    public record CalificacionResponse(
            Long id,
            Long asesorId,
            String autorNombre,
            int puntuacion,
            String comentario,
            Instant creadoEn,
            Instant actualizadoEn
    ) {
        public static CalificacionResponse from(CalificacionDetalle d) {
            CalificacionAsesor c = d.calificacion();
            return new CalificacionResponse(c.getId(), c.getAsesorId(), d.autorNombre(), c.getPuntuacion(),
                    c.getComentario(), c.getCreadoEn(), c.getActualizadoEn());
        }
    }

    public record CalificacionesAsesorResponse(
            long total,
            Double promedio,
            /** Cantidad de reseñas por estrella, de 5 a 1. */
            Map<Integer, Long> distribucion,
            List<CalificacionResponse> calificaciones
    ) {
        public static CalificacionesAsesorResponse from(CalificacionesAsesor c) {
            return new CalificacionesAsesorResponse(c.resumen().total(), c.resumen().promedio(), c.distribucion(),
                    c.calificaciones().stream().map(CalificacionResponse::from).toList());
        }
    }
}
