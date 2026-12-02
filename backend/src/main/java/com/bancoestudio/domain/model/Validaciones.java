package com.bancoestudio.domain.model;

import com.bancoestudio.domain.exception.ReglaNegocioException;

/**
 * Utilidades de validación reutilizadas por los modelos del dominio.
 */
public final class Validaciones {

    private Validaciones() {
    }

    public static String textoObligatorio(String valor, String campo, int maximo) {
        if (valor == null || valor.isBlank()) {
            throw new ReglaNegocioException("El campo '" + campo + "' es obligatorio");
        }
        String limpio = valor.trim();
        if (limpio.length() > maximo) {
            throw new ReglaNegocioException("El campo '" + campo + "' admite máximo " + maximo + " caracteres");
        }
        return limpio;
    }

    public static String textoOpcional(String valor, String campo, int maximo) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        String limpio = valor.trim();
        if (limpio.length() > maximo) {
            throw new ReglaNegocioException("El campo '" + campo + "' admite máximo " + maximo + " caracteres");
        }
        return limpio;
    }

    public static <T> T obligatorio(T valor, String campo) {
        if (valor == null) {
            throw new ReglaNegocioException("El campo '" + campo + "' es obligatorio");
        }
        return valor;
    }
}
