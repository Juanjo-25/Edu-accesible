package com.bancoestudio.domain.model;

import com.bancoestudio.domain.exception.ReglaNegocioException;

import java.text.Normalizer;
import java.time.Instant;
import java.util.Locale;
import java.util.Set;

/**
 * Docente de una universidad. Lo crean los estudiantes al subir un aporte; es único por universidad
 * según su nombre normalizado (sin tildes, mayúsculas ni espacios dobles), para evitar duplicados
 * como "Juan Pérez" y "juan  perez".
 */
public record Docente(
        Long id,
        Long universidadId,
        String nombre,
        String nombreNormalizado,
        Instant creadoEn
) {

    public static final int MINIMO_NOMBRE = 3;
    public static final int MAXIMO_NOMBRE = 150;
    private static final Set<String> CONECTORES = Set.of("de", "del", "la", "las", "los", "y", "e", "da", "van", "von");

    public static Docente nuevo(Long universidadId, String nombre) {
        String limpio = limpiar(nombre);
        if (limpio.length() < MINIMO_NOMBRE) {
            throw new ReglaNegocioException("Escribe el nombre del docente (mínimo " + MINIMO_NOMBRE + " letras)");
        }
        if (limpio.length() > MAXIMO_NOMBRE) {
            throw new ReglaNegocioException("El nombre del docente admite máximo " + MAXIMO_NOMBRE + " caracteres");
        }
        if (limpio.chars().noneMatch(Character::isLetter)) {
            throw new ReglaNegocioException("El nombre del docente debe contener letras");
        }
        return new Docente(null, Validaciones.obligatorio(universidadId, "universidadId"),
                presentar(limpio), normalizar(limpio), Instant.now());
    }

    /** Clave para comparar nombres: minúsculas, sin tildes y con un solo espacio entre palabras. */
    public static String normalizar(String nombre) {
        String limpio = limpiar(nombre).toLowerCase(Locale.ROOT);
        return Normalizer.normalize(limpio, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
    }

    private static String limpiar(String nombre) {
        return nombre == null ? "" : nombre.trim().replaceAll("\\s+", " ");
    }

    /** "MARÍA DE LA PAZ gómez" -> "María de la Paz Gómez" (conserva las tildes que escribió el usuario). */
    private static String presentar(String nombre) {
        String[] palabras = nombre.toLowerCase(Locale.ROOT).split(" ");
        StringBuilder resultado = new StringBuilder();
        for (int i = 0; i < palabras.length; i++) {
            String palabra = palabras[i];
            boolean conector = i > 0 && CONECTORES.contains(palabra);
            if (i > 0) {
                resultado.append(' ');
            }
            resultado.append(conector ? palabra : palabra.substring(0, 1).toUpperCase(Locale.ROOT) + palabra.substring(1));
        }
        return resultado.toString();
    }
}
