package com.bancoestudio.infrastructure.persistence.repository;

import com.bancoestudio.infrastructure.persistence.entity.UniversidadEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UniversidadJpaRepository extends JpaRepository<UniversidadEntity, Long> {

    List<UniversidadEntity> findAllByOrderByDestacadaDescNombreAsc();

    boolean existsBySiglaIgnoreCase(String sigla);

    boolean existsByNombreIgnoreCase(String nombre);
}
