package com.bancoestudio.domain.model;

import java.time.Instant;

public record TokenGenerado(
        String token,
        Instant expiraEn
) {
}
