package com.bancoestudio.infrastructure.web.controller;

import com.bancoestudio.domain.port.in.CalificacionAsesorUseCase;
import com.bancoestudio.domain.port.in.CalificacionAsesorUseCase.CalificarCommand;
import com.bancoestudio.infrastructure.security.UsuarioAutenticado;
import com.bancoestudio.infrastructure.web.dto.CalificacionDto.CalificacionResponse;
import com.bancoestudio.infrastructure.web.dto.CalificacionDto.CalificacionesAsesorResponse;
import com.bancoestudio.infrastructure.web.dto.CalificacionDto.CalificarRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Reseñas de asesores: lectura pública, una reseña editable por estudiante y retiro por moderación.
 */
@RestController
public class CalificacionAsesorController {

    private final CalificacionAsesorUseCase calificaciones;

    public CalificacionAsesorController(CalificacionAsesorUseCase calificaciones) {
        this.calificaciones = calificaciones;
    }

    /** Público: promedio, cantidad por estrella y reseñas (más recientes primero). */
    @GetMapping("/api/asesores/{asesorId}/calificaciones")
    public CalificacionesAsesorResponse listar(@PathVariable Long asesorId) {
        return CalificacionesAsesorResponse.from(calificaciones.listar(asesorId));
    }

    /** Mi reseña de este asesor (204 si aún no lo he calificado). */
    @GetMapping("/api/asesores/{asesorId}/calificaciones/mia")
    public ResponseEntity<CalificacionResponse> mia(@PathVariable Long asesorId,
                                                    @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return calificaciones.obtenerMia(asesorId, usuario.id())
                .map(CalificacionResponse::from)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    /** Crea o reemplaza mi reseña: { puntuacion: 1-5, comentario? }. */
    @PutMapping("/api/asesores/{asesorId}/calificaciones/mia")
    public CalificacionResponse calificar(@PathVariable Long asesorId,
                                          @Valid @RequestBody CalificarRequest request,
                                          @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return CalificacionResponse.from(calificaciones.calificar(
                new CalificarCommand(asesorId, usuario.id(), request.puntuacion(), request.comentario())));
    }

    @DeleteMapping("/api/asesores/{asesorId}/calificaciones/mia")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminarMia(@PathVariable Long asesorId, @AuthenticationPrincipal UsuarioAutenticado usuario) {
        calificaciones.eliminarMia(asesorId, usuario.id());
    }

    /** SUB_ADMIN o ADMIN_JEFE: retirar una reseña ofensiva o falsa. */
    @DeleteMapping("/api/moderacion/calificaciones/{calificacionId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminarComoModerador(@PathVariable Long calificacionId,
                                      @AuthenticationPrincipal UsuarioAutenticado moderador) {
        calificaciones.eliminarComoModerador(calificacionId, moderador.id());
    }
}
