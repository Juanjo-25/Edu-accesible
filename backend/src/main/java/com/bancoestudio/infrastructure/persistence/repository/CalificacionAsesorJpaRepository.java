package com.bancoestudio.infrastructure.persistence.repository;

import com.bancoestudio.infrastructure.persistence.entity.CalificacionAsesorEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface CalificacionAsesorJpaRepository extends JpaRepository<CalificacionAsesorEntity, Long> {

    Optional<CalificacionAsesorEntity> findByAsesorIdAndEstudianteId(Long asesorId, Long estudianteId);

    List<CalificacionAsesorEntity> findByAsesorIdOrderByUpdatedAtDescIdDesc(Long asesorId);

    @Query("""
            select new com.bancoestudio.infrastructure.persistence.repository.ResumenCalificacionRow(
                c.asesorId, count(c), avg(c.puntuacion))
            from CalificacionAsesorEntity c
            where c.asesorId in :asesorIds
            group by c.asesorId
            """)
    List<ResumenCalificacionRow> resumirPorAsesores(@Param("asesorIds") Collection<Long> asesorIds);
}
