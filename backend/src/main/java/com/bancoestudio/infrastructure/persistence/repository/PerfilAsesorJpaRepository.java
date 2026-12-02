package com.bancoestudio.infrastructure.persistence.repository;

import com.bancoestudio.infrastructure.persistence.entity.PerfilAsesorEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PerfilAsesorJpaRepository extends JpaRepository<PerfilAsesorEntity, Long> {

    @Query("""
            select p from PerfilAsesorEntity p
            where p.activo = true and :materiaId member of p.materiaIds
            order by p.tarifaHora asc
            """)
    List<PerfilAsesorEntity> findActivosPorMateria(@Param("materiaId") Long materiaId);

    long countByActivoTrue();

    @Query("""
            select count(p) from PerfilAsesorEntity p
            where p.activo = true and :materiaId member of p.materiaIds
            """)
    long countActivosPorMateria(@Param("materiaId") Long materiaId);
}
