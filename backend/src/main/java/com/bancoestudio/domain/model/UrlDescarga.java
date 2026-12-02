package com.bancoestudio.domain.model;

import java.time.Instant;

/**
 * URL firmada y temporal para descargar o visualizar un archivo del almacenamiento.
 */
public record UrlDescarga(
        String url,
        Instant expiraEn
) {
}
