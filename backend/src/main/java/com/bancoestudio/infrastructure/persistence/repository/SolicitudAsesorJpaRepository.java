package com.bancoestudio.infrastructure.persistence.repository;

import com.bancoestudio.domain.model.EstadoSolicitud;
import com.bancoestudio.infrastructure.persistence.entity.SolicitudAsesorEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SolicitudAsesorJpaRepository extends JpaRepository<SolicitudAsesorEntity, Long> {

    List<SolicitudAsesorEntity> findByEstadoOrderByCreatedAtAsc(EstadoSolicitud estado);

    Optional<SolicitudAsesorEntity> findFirstByUsuarioIdOrderByCreatedAtDesc(Long usuarioId);

    boolean existsByUsuarioIdAndEstado(Long usuarioId, EstadoSolicitud estado);
}
