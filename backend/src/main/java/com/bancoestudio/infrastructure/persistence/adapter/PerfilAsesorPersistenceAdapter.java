package com.bancoestudio.infrastructure.persistence.adapter;

import com.bancoestudio.domain.model.Contacto;
import com.bancoestudio.domain.model.CvAsesor;
import com.bancoestudio.domain.model.PerfilAsesor;
import com.bancoestudio.domain.model.Tarifa;
import com.bancoestudio.domain.port.out.PerfilAsesorRepositoryPort;
import com.bancoestudio.infrastructure.persistence.entity.PerfilAsesorEntity;
import com.bancoestudio.infrastructure.persistence.repository.PerfilAsesorJpaRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;

@Component
public class PerfilAsesorPersistenceAdapter implements PerfilAsesorRepositoryPort {

    private final PerfilAsesorJpaRepository repository;

    public PerfilAsesorPersistenceAdapter(PerfilAsesorJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public PerfilAsesor guardar(PerfilAsesor p) {
        PerfilAsesorEntity e = repository.findById(p.getUsuarioId()).orElseGet(PerfilAsesorEntity::new);
        e.setUsuarioId(p.getUsuarioId());
        e.setDescripcion(p.getDescripcion());
        e.setTarifaHora(p.getTarifa().montoPorHora());
        e.setMoneda(p.getTarifa().moneda());
        e.setTipoContacto(p.getContacto().tipo());
        e.setContacto(p.getContacto().valor());
        e.setActivo(p.isActivo());
        e.setCreatedAt(e.getCreatedAt() == null ? p.getCreadoEn() : e.getCreatedAt());
        e.setUpdatedAt(p.getActualizadoEn());
        CvAsesor cv = p.getCv().orElse(null);
        e.setCvStoragePath(cv == null ? null : cv.storagePath());
        e.setCvNombreArchivo(cv == null ? null : cv.nombreArchivo());
        e.setCvTamanoBytes(cv == null ? null : cv.tamanoBytes());
        e.setCvUpdatedAt(cv == null ? null : cv.actualizadoEn());
        e.getMateriaIds().clear();
        e.getMateriaIds().addAll(p.getMateriaIds());
        return toDomain(repository.save(e));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<PerfilAsesor> buscarPorUsuarioId(Long usuarioId) {
        return repository.findById(usuarioId).map(PerfilAsesorPersistenceAdapter::toDomain);
    }

    @Override
    public boolean existePorUsuarioId(Long usuarioId) {
        return repository.existsById(usuarioId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PerfilAsesor> listarActivosPorMateria(Long materiaId) {
        return repository.findActivosPorMateria(materiaId).stream()
                .map(PerfilAsesorPersistenceAdapter::toDomain)
                .toList();
    }

    @Override
    public long contarActivos() {
        return repository.countByActivoTrue();
    }

    @Override
    public long contarActivosPorMateria(Long materiaId) {
        return repository.countActivosPorMateria(materiaId);
    }

    static PerfilAsesor toDomain(PerfilAsesorEntity e) {
        return new PerfilAsesor(e.getUsuarioId(), e.getDescripcion(),
                new Tarifa(e.getTarifaHora(), e.getMoneda()),
                new Contacto(e.getTipoContacto(), e.getContacto()),
                new LinkedHashSet<>(e.getMateriaIds()), e.isActivo(), e.getCreatedAt(), e.getUpdatedAt(),
                cvDe(e));
    }

    private static CvAsesor cvDe(PerfilAsesorEntity e) {
        if (e.getCvStoragePath() == null) {
            return null;
        }
        return new CvAsesor(e.getCvStoragePath(), e.getCvNombreArchivo(),
                e.getCvTamanoBytes() == null ? 0 : e.getCvTamanoBytes(),
                e.getCvUpdatedAt() == null ? e.getUpdatedAt() : e.getCvUpdatedAt());
    }
}
