package com.bancoestudio.domain.model;

import java.time.Instant;

public record Facultad(
        Long id,
        Long universidadId,
        String nombre,
        Instant creadoEn
) {

    public static Facultad nueva(Long universidadId, String nombre) {
        return new Facultad(
                null,
                Validaciones.obligatorio(universidadId, "universidadId"),
                Validaciones.textoObligatorio(nombre, "nombre", 200),
                Instant.now());
    }
}
