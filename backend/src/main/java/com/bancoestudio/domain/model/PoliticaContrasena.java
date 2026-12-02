package com.bancoestudio.domain.model;

import com.bancoestudio.domain.exception.ReglaNegocioException;

/**
 * Regla de negocio para contraseñas: mínimo 8 caracteres, al menos una letra y un número.
 */
public final class PoliticaContrasena {

    public static final int LONGITUD_MINIMA = 8;
    public static final int LONGITUD_MAXIMA = 72; // límite de BCrypt

    private PoliticaContrasena() {
    }

    public static void validar(String contrasena) {
        if (contrasena == null || contrasena.length() < LONGITUD_MINIMA) {
            throw new ReglaNegocioException("La contraseña debe tener al menos " + LONGITUD_MINIMA + " caracteres");
        }
        if (contrasena.length() > LONGITUD_MAXIMA) {
            throw new ReglaNegocioException("La contraseña admite máximo " + LONGITUD_MAXIMA + " caracteres");
        }
        boolean tieneLetra = contrasena.chars().anyMatch(Character::isLetter);
        boolean tieneNumero = contrasena.chars().anyMatch(Character::isDigit);
        if (!tieneLetra || !tieneNumero) {
            throw new ReglaNegocioException("La contraseña debe contener al menos una letra y un número");
        }
    }
}
