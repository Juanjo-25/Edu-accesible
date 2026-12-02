package com.bancoestudio.application.service;

import com.bancoestudio.domain.exception.AccesoDenegadoException;
import com.bancoestudio.domain.exception.ConflictoException;
import com.bancoestudio.domain.exception.CredencialesInvalidasException;
import com.bancoestudio.domain.exception.RecursoNoEncontradoException;
import com.bancoestudio.domain.model.AuthResultado;
import com.bancoestudio.domain.model.PoliticaContrasena;
import com.bancoestudio.domain.model.Usuario;
import com.bancoestudio.domain.port.in.AutenticacionUseCase;
import com.bancoestudio.domain.port.out.PasswordEncoderPort;
import com.bancoestudio.domain.port.out.TokenProviderPort;
import com.bancoestudio.domain.port.out.UniversidadRepositoryPort;
import com.bancoestudio.domain.port.out.UsuarioRepositoryPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

public class AutenticacionService implements AutenticacionUseCase {

    private final UsuarioRepositoryPort usuarios;
    private final UniversidadRepositoryPort universidades;
    private final PasswordEncoderPort passwordEncoder;
    private final TokenProviderPort tokenProvider;

    public AutenticacionService(UsuarioRepositoryPort usuarios, UniversidadRepositoryPort universidades,
                                PasswordEncoderPort passwordEncoder, TokenProviderPort tokenProvider) {
        this.usuarios = usuarios;
        this.universidades = universidades;
        this.passwordEncoder = passwordEncoder;
        this.tokenProvider = tokenProvider;
    }

    @Override
    @Transactional
    public AuthResultado registrar(RegistroCommand command) {
        PoliticaContrasena.validar(command.password());
        String email = Usuario.normalizarEmail(command.email());
        if (usuarios.existePorEmail(email)) {
            throw new ConflictoException("Ya existe una cuenta registrada con ese correo");
        }
        if (command.universidadId() != null && universidades.buscarPorId(command.universidadId()).isEmpty()) {
            throw RecursoNoEncontradoException.de("Universidad", command.universidadId());
        }
        Usuario nuevo = Usuario.nuevoEstudiante(command.nombre(), email,
                passwordEncoder.encriptar(command.password()), command.universidadId());
        Usuario guardado = usuarios.guardar(nuevo);
        return new AuthResultado(tokenProvider.generarToken(guardado), guardado);
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResultado iniciarSesion(LoginCommand command) {
        if (command.email() == null || command.password() == null) {
            throw new CredencialesInvalidasException();
        }
        Usuario usuario = usuarios.buscarPorEmail(command.email().trim().toLowerCase(Locale.ROOT))
                .orElseThrow(CredencialesInvalidasException::new);
        if (!passwordEncoder.coincide(command.password(), usuario.getPasswordHash())) {
            throw new CredencialesInvalidasException();
        }
        if (!usuario.isActivo()) {
            throw new AccesoDenegadoException("Tu cuenta está desactivada. Contacta al administrador");
        }
        return new AuthResultado(tokenProvider.generarToken(usuario), usuario);
    }

    @Override
    @Transactional(readOnly = true)
    public Usuario obtenerUsuario(Long usuarioId) {
        return usuarios.buscarPorId(usuarioId)
                .orElseThrow(() -> RecursoNoEncontradoException.de("Usuario", usuarioId));
    }
}
