package com.bancoestudio.infrastructure.web.dto;

import com.bancoestudio.domain.model.AuthResultado;
import com.bancoestudio.domain.model.Usuario;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public final class AuthDto {

    private AuthDto() {
    }

    public record RegistroRequest(
            @NotBlank(message = "El nombre es obligatorio") @Size(max = 150) String nombre,
            @NotBlank(message = "El correo es obligatorio") @Email(message = "Correo inválido") @Size(max = 180) String email,
            @NotBlank(message = "La contraseña es obligatoria")
            @Size(min = 8, max = 72, message = "La contraseña debe tener entre 8 y 72 caracteres") String password,
            Long universidadId
    ) {
    }

    public record LoginRequest(
            @NotBlank(message = "El correo es obligatorio") String email,
            @NotBlank(message = "La contraseña es obligatoria") String password
    ) {
    }

    public record UsuarioResponse(
            Long id,
            String nombre,
            String email,
            String rol,
            String rolEtiqueta,
            Long universidadId,
            boolean activo,
            Instant creadoEn
    ) {
        public static UsuarioResponse from(Usuario u) {
            return new UsuarioResponse(u.getId(), u.getNombre(), u.getEmail(), u.getRol().name(),
                    u.getRol().etiqueta(), u.getUniversidadId(), u.isActivo(), u.getCreadoEn());
        }
    }

    public record AuthResponse(
            String token,
            String tipo,
            Instant expiraEn,
            UsuarioResponse usuario
    ) {
        public static AuthResponse from(AuthResultado r) {
            return new AuthResponse(r.token().token(), "Bearer", r.token().expiraEn(), UsuarioResponse.from(r.usuario()));
        }
    }
}
