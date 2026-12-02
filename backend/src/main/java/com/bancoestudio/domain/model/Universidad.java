package com.bancoestudio.domain.model;

import java.time.Instant;
import java.util.Locale;

public record Universidad(
        Long id,
        String nombre,
        String sigla,
        String ciudad,
        String pais,
        String logoUrl,
        boolean destacada,
        Instant creadoEn
) {

    public static Universidad nueva(String nombre, String sigla, String ciudad, String pais,
                                    String logoUrl, boolean destacada) {
        String paisValido = Validaciones.textoOpcional(pais, "pais", 80);
        return new Universidad(
                null,
                Validaciones.textoObligatorio(nombre, "nombre", 200),
                Validaciones.textoObligatorio(sigla, "sigla", 30).toUpperCase(Locale.ROOT),
                Validaciones.textoObligatorio(ciudad, "ciudad", 120),
                paisValido == null ? "Colombia" : paisValido,
                Validaciones.textoOpcional(logoUrl, "logoUrl", 500),
                destacada,
                Instant.now());
    }
}
