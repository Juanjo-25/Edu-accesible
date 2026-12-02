package com.bancoestudio.infrastructure.security;

import com.bancoestudio.domain.model.Rol;

/**
 * Principal de Spring Security construido a partir del JWT y del estado actual en base de datos.
 */
public record UsuarioAutenticado(
        Long id,
        String email,
        String nombre,
        Rol rol
) {
}
