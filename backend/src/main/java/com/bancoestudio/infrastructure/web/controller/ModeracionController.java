package com.bancoestudio.infrastructure.web.controller;

import com.bancoestudio.domain.model.EstadoMaterial;
import com.bancoestudio.domain.port.in.ModeracionUseCase;
import com.bancoestudio.infrastructure.security.UsuarioAutenticado;
import com.bancoestudio.infrastructure.web.dto.MaterialDto.MaterialResponse;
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
 * Bandeja de moderación (SUB_ADMIN y ADMIN_JEFE por jerarquía de roles).
 */
@RestController
@RequestMapping("/api/moderacion")
public class ModeracionController {

    private final ModeracionUseCase moderacion;

    public ModeracionController(ModeracionUseCase moderacion) {
        this.moderacion = moderacion;
    }

    @GetMapping("/materiales")
    public List<MaterialResponse> bandeja(@RequestParam(defaultValue = "PENDIENTE") EstadoMaterial estado) {
        return moderacion.listarPorEstado(estado).stream().map(MaterialResponse::from).toList();
    }

    @PatchMapping("/materiales/{materialId}/aprobar")
    public MaterialResponse aprobar(@PathVariable Long materialId,
                                    @AuthenticationPrincipal UsuarioAutenticado moderador) {
        return MaterialResponse.from(moderacion.aprobar(materialId, moderador.id()));
    }

    @PatchMapping("/materiales/{materialId}/rechazar")
    public MaterialResponse rechazar(@PathVariable Long materialId,
                                     @Valid @RequestBody(required = false) MotivoRequest request,
                                     @AuthenticationPrincipal UsuarioAutenticado moderador) {
        String motivo = request == null ? null : request.motivo();
        return MaterialResponse.from(moderacion.rechazar(materialId, moderador.id(), motivo));
    }
}
