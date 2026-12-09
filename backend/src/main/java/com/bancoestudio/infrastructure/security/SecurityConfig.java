package com.bancoestudio.infrastructure.security;

import com.bancoestudio.domain.port.out.UsuarioRepositoryPort;
import com.bancoestudio.infrastructure.config.CorsProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.access.hierarchicalroles.RoleHierarchy;
import org.springframework.security.access.hierarchicalroles.RoleHierarchyImpl;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.time.Duration;
import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /**
     * Jerarquía de roles: ADMIN_JEFE hereda todo lo de SUB_ADMIN; SUB_ADMIN y ASESOR heredan lo de ESTUDIANTE.
     * (El ADMIN_JEFE no hereda ASESOR porque el perfil de tutoría es personal.)
     */
    @Bean
    public RoleHierarchy roleHierarchy() {
        return RoleHierarchyImpl.fromHierarchy("""
                ROLE_ADMIN_JEFE > ROLE_SUB_ADMIN
                ROLE_SUB_ADMIN > ROLE_ESTUDIANTE
                ROLE_ASESOR > ROLE_ESTUDIANTE
                """);
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   JwtTokenProvider tokenProvider,
                                                   UsuarioRepositoryPort usuarios,
                                                   RestSecurityErrorHandler errorHandler) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(cors -> {
                })
                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(e -> e
                        .authenticationEntryPoint(errorHandler)
                        .accessDeniedHandler(errorHandler))
                .authorizeHttpRequests(auth -> auth
                        // Infraestructura
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/error", "/actuator/health", "/actuator/health/**").permitAll()
                        // Autenticación
                        .requestMatchers(HttpMethod.POST, "/api/auth/registro", "/api/auth/login").permitAll()
                        // Lectura pública del catálogo, materiales aprobados, asesores y métricas
                        .requestMatchers(HttpMethod.GET,
                                "/api/catalogo/**",
                                "/api/estadisticas",
                                "/api/materias/*/materiales",
                                "/api/materias/*/docentes",
                                "/api/materias/*/asesores",
                                "/api/asesores/*/calificaciones").permitAll()
                        // Descargas firmadas del almacenamiento local (la firma HMAC es la autorización)
                        .requestMatchers(HttpMethod.GET, "/api/archivos/local").permitAll()
                        // Jerarquía estricta por rol
                        .requestMatchers("/api/admin/**").hasRole("ADMIN_JEFE")
                        .requestMatchers("/api/moderacion/**").hasRole("SUB_ADMIN")
                        .requestMatchers("/api/asesores/perfil", "/api/asesores/perfil/**").hasRole("ASESOR")
                        .requestMatchers("/api/**").hasRole("ESTUDIANTE")
                        .anyRequest().denyAll())
                .addFilterBefore(new JwtAuthenticationFilter(tokenProvider, usuarios),
                        UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource(CorsProperties corsProperties) {
        CorsConfiguration config = new CorsConfiguration();
        List<String> origenes = corsProperties.allowedOrigins() == null ? List.of() : corsProperties.allowedOrigins()
                .stream().map(String::trim).filter(s -> !s.isEmpty()).toList();
        config.setAllowedOriginPatterns(origenes);
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept", "X-Requested-With"));
        config.setExposedHeaders(List.of("Content-Disposition"));
        config.setAllowCredentials(false);
        config.setMaxAge(Duration.ofHours(1));
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(10);
    }
}
