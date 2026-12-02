package com.bancoestudio.infrastructure.persistence.repository;

import com.bancoestudio.infrastructure.persistence.entity.MateriaEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MateriaJpaRepository extends JpaRepository<MateriaEntity, Long> {

    boolean existsByFacultadIdAndCodigoIgnoreCase(Long facultadId, String codigo);

    /**
     * Filtro en cascada. "patron" llega en minúsculas, sin tildes y con comodines (p. ej. "%calculo%" o "%").
     * f_unaccent es la función del script SQL que permite buscar "calculo" y encontrar "Cálculo".
     */
    @Query("""
            select new com.bancoestudio.infrastructure.persistence.repository.MateriaResumenRow(
                m.id, m.codigo, m.nombre, m.descripcion, m.semestre,
                f.id, f.nombre, u.id, u.nombre, u.sigla)
            from MateriaEntity m, FacultadEntity f, UniversidadEntity u
            where f.id = m.facultadId
              and u.id = f.universidadId
              and (:universidadId is null or u.id = :universidadId)
              and (:facultadId is null or f.id = :facultadId)
              and (f_unaccent(lower(m.nombre)) like :patron or lower(m.codigo) like :patron)
            order by u.nombre asc, m.semestre asc nulls last, m.nombre asc
            """)
    List<MateriaResumenRow> buscar(@Param("universidadId") Long universidadId,
                                   @Param("facultadId") Long facultadId,
                                   @Param("patron") String patron,
                                   Pageable pageable);
}
