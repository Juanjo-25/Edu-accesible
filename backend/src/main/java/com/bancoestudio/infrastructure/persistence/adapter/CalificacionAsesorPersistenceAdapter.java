package com.bancoestudio.infrastructure.persistence.adapter;

import com.bancoestudio.domain.model.CalificacionAsesor;
import com.bancoestudio.domain.model.ResumenCalificaciones;
import com.bancoestudio.domain.port.out.CalificacionAsesorRepositoryPort;
import com.bancoestudio.infrastructure.persistence.entity.CalificacionAsesorEntity;
import com.bancoestudio.infrastructure.persistence.repository.CalificacionAsesorJpaRepository;
import com.bancoestudio.infrastructure.persistence.repository.ResumenCalificacionRow;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class CalificacionAsesorPersistenceAdapter implements CalificacionAsesorRepositoryPort {

    private final CalificacionAsesorJpaRepository repository;

    public CalificacionAsesorPersistenceAdapter(CalificacionAsesorJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public CalificacionAsesor guardar(CalificacionAsesor c) {
        CalificacionAsesorEntity e = c.getId() == null
                ? new CalificacionAsesorEntity()
                : repository.findById(c.getId()).orElseGet(CalificacionAsesorEntity::new);
        e.setAsesorId(c.getAsesorId());
        e.setEstudianteId(c.getEstudianteId());
        e.setPuntuacion(c.getPuntuacion());
        e.setComentario(c.getComentario());
        e.setCreatedAt(e.getCreatedAt() == null ? c.getCreadoEn() : e.getCreatedAt());
        e.setUpdatedAt(c.getActualizadoEn());
        return toDomain(repository.saveAndFlush(e));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CalificacionAsesor> buscarPorId(Long id) {
        return repository.findById(id).map(CalificacionAsesorPersistenceAdapter::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CalificacionAsesor> buscarPorAsesorYEstudiante(Long asesorId, Long estudianteId) {
        return repository.findByAsesorIdAndEstudianteId(asesorId, estudianteId)
                .map(CalificacionAsesorPersistenceAdapter::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CalificacionAsesor> listarPorAsesor(Long asesorId) {
        return repository.findByAsesorIdOrderByUpdatedAtDescIdDesc(asesorId).stream()
                .map(CalificacionAsesorPersistenceAdapter::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Map<Long, ResumenCalificaciones> resumirPorAsesores(Collection<Long> asesorIds) {
        if (asesorIds == null || asesorIds.isEmpty()) {
            return Map.of();
        }
        return repository.resumirPorAsesores(asesorIds).stream()
                .collect(Collectors.toMap(ResumenCalificacionRow::asesorId,
                        r -> new ResumenCalificaciones(r.total(), r.promedio())));
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        repository.deleteById(id);
    }

    static CalificacionAsesor toDomain(CalificacionAsesorEntity e) {
        return new CalificacionAsesor(e.getId(), e.getAsesorId(), e.getEstudianteId(), e.getPuntuacion(),
                e.getComentario(), e.getCreatedAt(), e.getUpdatedAt());
    }
}
