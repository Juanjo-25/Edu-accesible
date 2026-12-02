package com.bancoestudio.infrastructure.persistence.adapter;

import com.bancoestudio.domain.model.Facultad;
import com.bancoestudio.domain.port.out.FacultadRepositoryPort;
import com.bancoestudio.infrastructure.persistence.entity.FacultadEntity;
import com.bancoestudio.infrastructure.persistence.repository.FacultadJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class FacultadPersistenceAdapter implements FacultadRepositoryPort {

    private final FacultadJpaRepository repository;

    public FacultadPersistenceAdapter(FacultadJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Facultad guardar(Facultad facultad) {
        FacultadEntity e = new FacultadEntity();
        e.setId(facultad.id());
        e.setUniversidadId(facultad.universidadId());
        e.setNombre(facultad.nombre());
        e.setCreatedAt(facultad.creadoEn());
        return toDomain(repository.save(e));
    }

    @Override
    public Optional<Facultad> buscarPorId(Long id) {
        return repository.findById(id).map(FacultadPersistenceAdapter::toDomain);
    }

    @Override
    public List<Facultad> listarPorUniversidad(Long universidadId) {
        return repository.findByUniversidadIdOrderByNombreAsc(universidadId).stream()
                .map(FacultadPersistenceAdapter::toDomain)
                .toList();
    }

    @Override
    public boolean existePorUniversidadYNombre(Long universidadId, String nombre) {
        return repository.existsByUniversidadIdAndNombreIgnoreCase(universidadId, nombre);
    }

    static Facultad toDomain(FacultadEntity e) {
        return new Facultad(e.getId(), e.getUniversidadId(), e.getNombre(), e.getCreatedAt());
    }
}
