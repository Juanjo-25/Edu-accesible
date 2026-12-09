package com.bancoestudio.domain.model;

import java.util.Locale;

/**
 * Vista de lectura de una reseña con el nombre público de su autor ("Ana E." en lugar del nombre completo).
 */
public record CalificacionDetalle(CalificacionAsesor calificacion, String autorNombre) {

    public static CalificacionDetalle de(CalificacionAsesor calificacion, String nombreCompleto) {
        return new CalificacionDetalle(calificacion, nombrePublico(nombreCompleto));
    }

    /** Primer nombre y la inicial del último apellido: protege la identidad sin perder cercanía. */
    static String nombrePublico(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.isBlank()) {
            return "Estudiante";
        }
        String[] partes = nombreCompleto.trim().split("\\s+");
        if (partes.length == 1) {
            return partes[0];
        }
        String ultimo = partes[partes.length - 1];
        return partes[0] + " " + ultimo.substring(0, ultimo.offsetByCodePoints(0, 1)).toUpperCase(Locale.ROOT) + ".";
    }
}
