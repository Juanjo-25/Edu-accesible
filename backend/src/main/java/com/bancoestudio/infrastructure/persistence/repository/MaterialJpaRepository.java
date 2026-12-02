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

    /**
     * Materiales de una materia en un estado, con filtros opcionales:
     * tipo (null = todos), docenteId (null = todos) y sinDocente (true = solo los que no tienen docente).
     */
    @Query("""
            select m from MaterialEntity m
            where m.materiaId = :materiaId
              and m.estado = :estado
              and (:tipo is null or m.tipo = :tipo)
              and (:docenteId is null or m.docenteId = :docenteId)
              and (:sinDocente = false or m.docenteId is null)
            order by m.createdAt desc
            """)
    List<MaterialEntity> buscarPorMateria(@Param("materiaId") Long materiaId,
                                          @Param("estado") EstadoMaterial estado,
                                          @Param("tipo") TipoMaterial tipo,
                                          @Param("docenteId") Long docenteId,
                                          @Param("sinDocente") boolean sinDocente);

    List<MaterialEntity> findByAutorIdOrderByCreatedAtDesc(Long autorId);

    List<MaterialEntity> findByEstadoOrderByCreatedAtAsc(EstadoMaterial estado, Pageable pageable);

    long countByEstado(EstadoMaterial estado);

    long countByMateriaIdAndEstado(Long materiaId, EstadoMaterial estado);

    long countByMateriaIdAndEstadoAndDocenteIdIsNull(Long materiaId, EstadoMaterial estado);

    @Query("""
            select new com.bancoestudio.infrastructure.persistence.repository.TextoMaterialRow(
                m.id, m.titulo, t.contenido)
            from MaterialEntity m, MaterialTextoEntity t
            where t.materialId = m.id
              and m.materiaId = :materiaId
              and m.estado = :estado
              and (:docenteId is null or m.docenteId = :docenteId)
            order by m.createdAt desc
            """)
    List<TextoMaterialRow> buscarTextos(@Param("materiaId") Long materiaId,
                                        @Param("estado") EstadoMaterial estado,
                                        @Param("docenteId") Long docenteId,
                                        Pageable pageable);
}
