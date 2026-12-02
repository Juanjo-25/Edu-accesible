package com.bancoestudio.infrastructure.persistence.adapter;

import java.text.Normalizer;
import java.util.Locale;

/**
 * Construye patrones LIKE en minúsculas, sin tildes y con comodines escapados,
 * coherentes con public.f_unaccent(lower(columna)) en PostgreSQL.
 */
final class PatronBusqueda {

    private PatronBusqueda() {
    }

    static String de(String texto) {
        if (texto == null || texto.isBlank()) {
            return "%";
        }
        String normalizado = Normalizer.normalize(texto.trim().toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
        return "%" + normalizado + "%";
    }
}
