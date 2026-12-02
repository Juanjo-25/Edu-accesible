package com.bancoestudio.infrastructure.persistence.repository;

import com.bancoestudio.infrastructure.persistence.entity.FacultadEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FacultadJpaRepository extends JpaRepository<FacultadEntity, Long> {

    List<FacultadEntity> findByUniversidadIdOrderByNombreAsc(Long universidadId);

    boolean existsByUniversidadIdAndNombreIgnoreCase(Long universidadId, String nombre);
}
