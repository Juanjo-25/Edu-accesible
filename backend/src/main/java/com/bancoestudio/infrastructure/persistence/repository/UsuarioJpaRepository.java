package com.bancoestudio.infrastructure.persistence.repository;

import com.bancoestudio.domain.model.Rol;
import com.bancoestudio.infrastructure.persistence.entity.UsuarioEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UsuarioJpaRepository extends JpaRepository<UsuarioEntity, Long> {

    Optional<UsuarioEntity> findByEmail(String email);

    boolean existsByEmail(String email);

    @Query("""
            select u from UsuarioEntity u
            where (:rol is null or u.rol = :rol)
              and (f_unaccent(lower(u.nombre)) like :patron or lower(u.email) like :patron)
            order by u.nombre asc
            """)
    List<UsuarioEntity> buscar(@Param("rol") Rol rol, @Param("patron") String patron, Pageable pageable);
}
