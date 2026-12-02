package com.bancoestudio.domain.port.out;

import com.bancoestudio.domain.model.EstadoSolicitud;
import com.bancoestudio.domain.model.SolicitudAsesor;

import java.util.List;
import java.util.Optional;

public interface SolicitudAsesorRepositoryPort {

    SolicitudAsesor guardar(SolicitudAsesor solicitud);

    Optional<SolicitudAsesor> buscarPorId(Long id);

    List<SolicitudAsesor> listarPorEstado(EstadoSolicitud estado);

    Optional<SolicitudAsesor> buscarUltimaPorUsuario(Long usuarioId);

    boolean existePendientePorUsuario(Long usuarioId);
}
