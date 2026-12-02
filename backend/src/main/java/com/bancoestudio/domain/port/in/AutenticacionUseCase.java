package com.bancoestudio.domain.port.in;

import com.bancoestudio.domain.model.AuthResultado;
import com.bancoestudio.domain.model.Usuario;

public interface AutenticacionUseCase {

    AuthResultado registrar(RegistroCommand command);

    AuthResultado iniciarSesion(LoginCommand command);

    Usuario obtenerUsuario(Long usuarioId);

    record RegistroCommand(String nombre, String email, String password, Long universidadId) {
    }

    record LoginCommand(String email, String password) {
    }
}
