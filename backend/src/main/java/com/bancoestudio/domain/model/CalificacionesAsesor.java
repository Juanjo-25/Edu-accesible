package com.bancoestudio.domain.model;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Todas las reseñas de un asesor (más recientes primero) con su resumen y la cantidad por cada estrella.
 */
public record CalificacionesAsesor(
        ResumenCalificaciones resumen,
        Map<Integer, Long> distribucion,
        List<CalificacionDetalle> calificaciones
) {

    public static CalificacionesAsesor de(List<CalificacionDetalle> calificaciones) {
        Map<Integer, Long> distribucion = new LinkedHashMap<>();
        for (int estrellas = CalificacionAsesor.PUNTUACION_MAXIMA;
             estrellas >= CalificacionAsesor.PUNTUACION_MINIMA; estrellas--) {
            distribucion.put(estrellas, 0L);
        }
        calificaciones.forEach(d -> distribucion.merge(d.calificacion().getPuntuacion(), 1L, Long::sum));
        ResumenCalificaciones resumen = ResumenCalificaciones.de(
                calificaciones.stream().map(d -> d.calificacion().getPuntuacion()).toList());
        return new CalificacionesAsesor(resumen, Collections.unmodifiableMap(distribucion), List.copyOf(calificaciones));
    }
}
