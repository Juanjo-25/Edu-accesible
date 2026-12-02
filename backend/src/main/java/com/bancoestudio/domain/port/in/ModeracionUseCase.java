package com.bancoestudio.domain.port.in;

import com.bancoestudio.domain.model.EstadoMaterial;
import com.bancoestudio.domain.model.MaterialDetalle;

import java.util.List;

/**
 * Moderación de contenido (SUB_ADMIN y ADMIN_JEFE).
 */
public interface ModeracionUseCase {

    List<MaterialDetalle> listarPorEstado(EstadoMaterial estado);

    MaterialDetalle aprobar(Long materialId, Long moderadorId);

    MaterialDetalle rechazar(Long materialId, Long moderadorId, String motivo);
}
