package com.bancoestudio.infrastructure.web.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.springframework.http.HttpStatus;

import java.time.Instant;
import java.util.Map;

/**
 * Formato único de error que consume el frontend (Axios) y Bruno.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiError(
        Instant timestamp,
        int status,
        String error,
        String mensaje,
        String ruta,
        Map<String, String> campos
) {

    public static ApiError de(HttpStatus status, String mensaje, String ruta) {
        return new ApiError(Instant.now(), status.value(), status.getReasonPhrase(), mensaje, ruta, null);
    }

    public static ApiError conCampos(HttpStatus status, String mensaje, String ruta, Map<String, String> campos) {
        return new ApiError(Instant.now(), status.value(), status.getReasonPhrase(), mensaje, ruta, campos);
    }
}
