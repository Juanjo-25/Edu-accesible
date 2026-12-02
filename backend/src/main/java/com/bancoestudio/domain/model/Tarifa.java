package com.bancoestudio.domain.model;

import com.bancoestudio.domain.exception.ReglaNegocioException;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Objeto de valor: tarifa por hora de un asesor.
 */
public record Tarifa(BigDecimal montoPorHora, Moneda moneda) {

    private static final BigDecimal MAXIMO = new BigDecimal("9999999999.99");

    public Tarifa {
        if (montoPorHora == null || montoPorHora.signum() <= 0) {
            throw new ReglaNegocioException("La tarifa por hora debe ser mayor que cero");
        }
        if (montoPorHora.compareTo(MAXIMO) > 0) {
            throw new ReglaNegocioException("La tarifa por hora es demasiado alta");
        }
        if (moneda == null) {
            throw new ReglaNegocioException("La moneda de la tarifa es obligatoria (COP o USD)");
        }
        montoPorHora = montoPorHora.setScale(2, RoundingMode.HALF_UP);
    }
}
