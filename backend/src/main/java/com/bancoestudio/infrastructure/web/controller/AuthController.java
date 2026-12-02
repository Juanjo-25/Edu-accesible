package com.bancoestudio.infrastructure.web.controller;

import com.bancoestudio.domain.port.in.AutenticacionUseCase;
import com.bancoestudio.domain.port.in.AutenticacionUseCase.LoginCommand;
import com.bancoestudio.domain.port.in.AutenticacionUseCase.RegistroCommand;
import com.bancoestudio.infrastructure.security.UsuarioAutenticado;
import com.bancoestudio.infrastructure.web.dto.AuthDto.AuthResponse;
import com.bancoestudio.infrastructure.web.dto.AuthDto.LoginRequest;
import com.bancoestudio.infrastructure.web.dto.AuthDto.RegistroRequest;
import com.bancoestudio.infrastructure.web.dto.AuthDto.UsuarioResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AutenticacionUseCase autenticacion;

    public AuthController(AutenticacionUseCase autenticacion) {
        this.autenticacion = autenticacion;
    }

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse registrar(@Valid @RequestBody RegistroRequest request) {
        return AuthResponse.from(autenticacion.registrar(new RegistroCommand(
                request.nombre(), request.email(), request.password(), request.universidadId())));
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return AuthResponse.from(autenticacion.iniciarSesion(new LoginCommand(request.email(), request.password())));
    }

    @GetMapping("/me")
    public UsuarioResponse me(@AuthenticationPrincipal UsuarioAutenticado usuario) {
        return UsuarioResponse.from(autenticacion.obtenerUsuario(usuario.id()));
    }
}
