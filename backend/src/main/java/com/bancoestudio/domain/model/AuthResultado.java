package com.bancoestudio.domain.model;

public record AuthResultado(
        TokenGenerado token,
        Usuario usuario
) {
}
