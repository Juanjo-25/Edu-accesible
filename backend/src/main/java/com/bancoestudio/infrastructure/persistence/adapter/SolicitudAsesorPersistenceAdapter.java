package com.bancoestudio.infrastructure.persistence.adapter;

import com.bancoestudio.domain.model.Contacto;
import com.bancoestudio.domain.model.EstadoSolicitud;
import com.bancoestudio.domain.model.SolicitudAsesor;
import com.bancoestudio.domain.model.Tarifa;
import com.bancoestudio.domain.port.out.SolicitudAsesorRepositoryPort;
import com.bancoestudio.infrastructure.persistence.entity.SolicitudAsesorEntity;
import com.bancoestudio.infrastructure.persistence.repository.SolicitudAsesorJpaRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;

@Component
public class SolicitudAsesorPersistenceAdapter implements SolicitudAsesorRepositoryPort {

    private final SolicitudAsesorJpaRepository repository;

    public SolicitudAsesorPersistenceAdapter(SolicitudAsesorJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public SolicitudAsesor guardar(SolicitudAsesor s) {
        SolicitudAsesorEntity e = new SolicitudAsesorEntity();
        e.setId(s.getId());
        e.setUsuarioId(s.getUsuarioId());
        e.setDescripcion(s.getDescripcion());
        e.setTarifaHora(s.getTarifa().montoPorHora());
        e.setMoneda(s.getTarifa().moneda());
        e.setTipoContacto(s.getContacto().tipo());
        e.setContacto(s.getContacto().valor());
        e.setEstado(s.getEstado());
        e.setMotivoRechazo(s.getMotivoRechazo());
        e.setRevisadoPor(s.getRevisadoPor());
        e.setRevisadoAt(s.getRevisadoEn());
        e.setCreatedAt(s.getCreadoEn());
        e.setMateriaIds(new LinkedHashSet<>(s.getMateriaIds()));
        return toDomain(repository.save(e));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<SolicitudAsesor> buscarPorId(Long id) {
        return repository.findById(id).map(SolicitudAsesorPersistenceAdapter::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SolicitudAsesor> listarPorEstado(EstadoSolicitud estado) {
        return repository.findByEstadoOrderByCreatedAtAsc(estado).stream()
                .map(SolicitudAsesorPersistenceAdapter::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<SolicitudAsesor> buscarUltimaPorUsuario(Long usuarioId) {
        return repository.findFirstByUsuarioIdOrderByCreatedAtDesc(usuarioId)
                .map(SolicitudAsesorPersistenceAdapter::toDomain);
    }

    @Override
    public boolean existePendientePorUsuario(Long usuarioId) {
        return repository.existsByUsuarioIdAndEstado(usuarioId, EstadoSolicitud.PENDIENTE);
    }

    static SolicitudAsesor toDomain(SolicitudAsesorEntity e) {
        return new SolicitudAsesor(e.getId(), e.getUsuarioId(), e.getDescripcion(),
                new Tarifa(e.getTarifaHora(), e.getMoneda()),
                new Contacto(e.getTipoContacto(), e.getContacto()),
                new LinkedHashSet<>(e.getMateriaIds()), e.getEstado(), e.getMotivoRechazo(), e.getRevisadoPor(),
                e.getRevisadoAt(), e.getCreatedAt());
    }
}
