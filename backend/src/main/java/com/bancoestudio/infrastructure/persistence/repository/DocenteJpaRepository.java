package com.bancoestudio.infrastructure.persistence.repository;

import com.bancoestudio.domain.model.EstadoMaterial;
import com.bancoestudio.infrastructure.persistence.entity.DocenteEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface DocenteJpaRepository extends JpaRepository<DocenteEntity, Long> {

    Optional<DocenteEntity> findByUniversidadIdAndNombreNormalizado(Long universidadId, String nombreNormalizado);

    /** "patron" llega normalizado (minúsculas, sin tildes) y con comodines, p. ej. "%perez%". */
    @Query("""
            select d from DocenteEntity d
            where d.universidadId = :universidadId
              and d.nombreNormalizado like :patron
            order by d.nombre asc
            """)
    List<DocenteEntity> buscar(@Param("universidadId") Long universidadId,
                               @Param("patron") String patron,
                               Pageable pageable);

    @Query("""
            select new com.bancoestudio.infrastructure.persistence.repository.DocenteConteoRow(
                d.id, d.nombre, count(m.id))
            from MaterialEntity m, DocenteEntity d
            where d.id = m.docenteId
              and m.materiaId = :materiaId
              and m.estado = :estado
            group by d.id, d.nombre
            order by d.nombre asc
            """)
    List<DocenteConteoRow> contarMaterialesPorDocente(@Param("materiaId") Long materiaId,
                                                      @Param("estado") EstadoMaterial estado);
}
