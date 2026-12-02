package com.bancoestudio.infrastructure.web.controller;

import com.bancoestudio.domain.model.EstadoSolicitud;
import com.bancoestudio.domain.model.Rol;
import com.bancoestudio.domain.port.in.AdministracionUseCase;
import com.bancoestudio.infrastructure.security.UsuarioAutenticado;
import com.bancoestudio.infrastructure.web.dto.AsesorDto.SolicitudAsesorResponse;
import com.bancoestudio.infrastructure.web.dto.AuthDto.UsuarioResponse;
import com.bancoestudio.infrastructure.web.dto.MaterialDto.MotivoRequest;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Panel del ADMIN_JEFE: postulaciones de asesores y gestión de Sub-Administradores.
 */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdministracionUseCase administracion;

    public AdminController(AdministracionUseCase administracion) {
        this.administracion = administracion;
    }

    @GetMapping("/solicitudes-asesor")
    public List<SolicitudAsesorResponse> solicitudes(
            @RequestParam(defaultValue = "PENDIENTE") EstadoSolicitud estado) {
        return administracion.listarSolicitudes(estado).stream().map(SolicitudAsesorResponse::from).toList();
    }

    @PatchMapping("/solicitudes-asesor/{solicitudId}/aprobar")
    public SolicitudAsesorResponse aprobar(@PathVariable Long solicitudId,
                                           @AuthenticationPrincipal UsuarioAutenticado admin) {
        return SolicitudAsesorResponse.from(administracion.aprobarSolicitud(solicitudId, admin.id()));
    }

    @PatchMapping("/solicitudes-asesor/{solicitudId}/rechazar")
    public SolicitudAsesorResponse rechazar(@PathVariable Long solicitudId,
                                            @Valid @RequestBody(required = false) MotivoRequest request,
                                            @AuthenticationPrincipal UsuarioAutenticado admin) {
        String motivo = request == null ? null : request.motivo();
        return SolicitudAsesorResponse.from(administracion.rechazarSolicitud(solicitudId, admin.id(), motivo));
    }

    @GetMapping("/usuarios")
    public List<UsuarioResponse> usuarios(@RequestParam(name = "q", required = false) String texto,
                                          @RequestParam(required = false) Rol rol) {
        return administracion.buscarUsuarios(texto, rol).stream().map(UsuarioResponse::from).toList();
    }

    @PatchMapping("/usuarios/{usuarioId}/promover-subadmin")
    public UsuarioResponse promover(@PathVariable Long usuarioId,
                                    @AuthenticationPrincipal UsuarioAutenticado admin) {
        return UsuarioResponse.from(administracion.promoverASubAdmin(usuarioId, admin.id()));
    }

    @PatchMapping("/usuarios/{usuarioId}/revocar-subadmin")
    public UsuarioResponse revocar(@PathVariable Long usuarioId,
                                   @AuthenticationPrincipal UsuarioAutenticado admin) {
        return UsuarioResponse.from(administracion.revocarSubAdmin(usuarioId, admin.id()));
    }
}
