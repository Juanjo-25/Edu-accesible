package com.bancoestudio.infrastructure.web.controller;

import com.bancoestudio.domain.port.in.AsesorUseCase;
import com.bancoestudio.domain.port.in.AsesorUseCase.ActualizarPerfilCommand;
import com.bancoestudio.domain.port.in.AsesorUseCase.PostulacionCommand;
import com.bancoestudio.infrastructure.security.UsuarioAutenticado;
import com.bancoestudio.infrastructure.web.dto.AsesorDto.ActualizarPerfilRequest;
import com.bancoestudio.infrastructure.web.dto.AsesorDto.AsesorResponse;
import com.bancoestudio.infrastructure.web.dto.AsesorDto.PostulacionRequest;
import com.bancoestudio.infrastructure.web.dto.AsesorDto.SolicitudAsesorResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class AsesorController {

    private final AsesorUseCase asesores;

    public AsesorController(AsesorUseCase asesores) {
        this.asesores = asesores;
    }

    /** Público: tarjetas de asesores verificados de una materia. */
    @GetMapping("/api/materias/{materiaId}/asesores")
    public List<AsesorResponse> deMateria(@PathVariable Long materiaId) {
        return asesores.listarAsesoresDeMateria(materiaId).stream().map(AsesorResponse::from).toList();
    }

    /** ESTUDIANTE: enviar postulación para ser ASESOR. */
    @PostMapping("/api/asesores/solicitudes")
    @ResponseStatus(HttpStatus.CREATED)
    public SolicitudAsesorResponse postularse(@Valid @RequestBody PostulacionRequest request,
                                              @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return SolicitudAsesorResponse.from(asesores.postularse(new PostulacionCommand(usuario.id(),
                request.descripcion(), request.tarifaHora(), request.moneda(), request.tipoContacto(),
                request.contacto(), request.materiaIds())));
    }

    /** Estado de mi última postulación (204 si nunca se ha postulado). */
    @GetMapping("/api/asesores/solicitudes/mia")
    public ResponseEntity<SolicitudAsesorResponse> miSolicitud(@AuthenticationPrincipal UsuarioAutenticado usuario) {
        return asesores.obtenerMiUltimaSolicitud(usuario.id())
                .map(SolicitudAsesorResponse::from)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    /** ASESOR: ver mi perfil de tutoría. */
    @GetMapping("/api/asesores/perfil")
    public AsesorResponse miPerfil(@AuthenticationPrincipal UsuarioAutenticado usuario) {
        return AsesorResponse.from(asesores.obtenerMiPerfil(usuario.id()));
    }

    /** ASESOR: actualizar tarifa, materias, descripción y contacto. */
    @PutMapping("/api/asesores/perfil")
    public AsesorResponse actualizarPerfil(@Valid @RequestBody ActualizarPerfilRequest request,
                                           @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return AsesorResponse.from(asesores.actualizarMiPerfil(new ActualizarPerfilCommand(usuario.id(),
                request.descripcion(), request.tarifaHora(), request.moneda(), request.tipoContacto(),
                request.contacto(), request.materiaIds(), request.activo() == null || request.activo())));
    }
}
