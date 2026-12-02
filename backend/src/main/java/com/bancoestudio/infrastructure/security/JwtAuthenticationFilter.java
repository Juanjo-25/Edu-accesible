package com.bancoestudio.infrastructure.security;

import com.bancoestudio.domain.model.Usuario;
import com.bancoestudio.domain.port.out.UsuarioRepositoryPort;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Lee "Authorization: Bearer <jwt>", valida la firma y carga el rol ACTUAL del usuario desde la BD.
 * Así, si el ADMIN_JEFE revoca un SUB_ADMIN, el cambio aplica de inmediato aunque el token siga vigente.
 * No es un @Component para que Spring Boot no lo registre dos veces como filtro de servlet.
 */
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String PREFIJO = "Bearer ";

    private final JwtTokenProvider tokenProvider;
    private final UsuarioRepositoryPort usuarios;

    public JwtAuthenticationFilter(JwtTokenProvider tokenProvider, UsuarioRepositoryPort usuarios) {
        this.tokenProvider = tokenProvider;
        this.usuarios = usuarios;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String cabecera = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (cabecera != null && cabecera.startsWith(PREFIJO)
                && SecurityContextHolder.getContext().getAuthentication() == null) {
            String token = cabecera.substring(PREFIJO.length()).trim();
            tokenProvider.validarYObtenerUsuarioId(token)
                    .flatMap(usuarios::buscarPorId)
                    .filter(Usuario::isActivo)
                    .ifPresent(usuario -> autenticar(usuario, request));
        }
        chain.doFilter(request, response);
    }

    private void autenticar(Usuario usuario, HttpServletRequest request) {
        UsuarioAutenticado principal = new UsuarioAutenticado(usuario.getId(), usuario.getEmail(),
                usuario.getNombre(), usuario.getRol());
        UsernamePasswordAuthenticationToken autenticacion = new UsernamePasswordAuthenticationToken(
                principal, null, List.of(new SimpleGrantedAuthority(usuario.getRol().name())));
        autenticacion.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
        SecurityContextHolder.getContext().setAuthentication(autenticacion);
    }
}
