package com.bancoestudio.infrastructure.persistence.repository;

import com.bancoestudio.domain.model.EstadoMaterial;
import com.bancoestudio.domain.model.TipoMaterial;
import com.bancoestudio.infrastructure.persistence.entity.MaterialEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MaterialJpaRepository extends JpaRepository<MaterialEntity, Long> {

    List<MaterialEntity> findByMateriaIdAndEstadoOrderByCreatedAtDesc(Long materiaId, EstadoMaterial estado);

    List<MaterialEntity> findByMateriaIdAndEstadoAndTipoOrderByCreatedAtDesc(Long materiaId, EstadoMaterial estado,
                                                                             TipoMaterial tipo);

    List<MaterialEntity> findByAutorIdOrderByCreatedAtDesc(Long autorId);

    List<MaterialEntity> findByEstadoOrderByCreatedAtAsc(EstadoMaterial estado, Pageable pageable);

    long countByEstado(EstadoMaterial estado);

    long countByMateriaIdAndEstado(Long materiaId, EstadoMaterial estado);

    @Query("""
            select new com.bancoestudio.infrastructure.persistence.repository.TextoMaterialRow(
                m.id, m.titulo, t.contenido)
            from MaterialEntity m, MaterialTextoEntity t
            where t.materialId = m.id
              and m.materiaId = :materiaId
              and m.estado = :estado
            order by m.createdAt desc
            """)
    List<TextoMaterialRow> buscarTextos(@Param("materiaId") Long materiaId,
                                        @Param("estado") EstadoMaterial estado,
                                        Pageable pageable);
}
