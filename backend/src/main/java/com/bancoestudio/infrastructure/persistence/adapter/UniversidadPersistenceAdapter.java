package com.bancoestudio.infrastructure.persistence.adapter;

import com.bancoestudio.domain.model.Universidad;
import com.bancoestudio.domain.port.out.UniversidadRepositoryPort;
import com.bancoestudio.infrastructure.persistence.entity.UniversidadEntity;
import com.bancoestudio.infrastructure.persistence.repository.UniversidadJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class UniversidadPersistenceAdapter implements UniversidadRepositoryPort {

    private final UniversidadJpaRepository repository;

    public UniversidadPersistenceAdapter(UniversidadJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Universidad guardar(Universidad universidad) {
        return toDomain(repository.save(toEntity(universidad)));
    }

    @Override
    public Optional<Universidad> buscarPorId(Long id) {
        return repository.findById(id).map(UniversidadPersistenceAdapter::toDomain);
    }

    @Override
    public List<Universidad> listarTodas() {
        return repository.findAllByOrderByDestacadaDescNombreAsc().stream()
                .map(UniversidadPersistenceAdapter::toDomain)
                .toList();
    }

    @Override
    public boolean existePorSigla(String sigla) {
        return repository.existsBySiglaIgnoreCase(sigla);
    }

    @Override
    public boolean existePorNombre(String nombre) {
        return repository.existsByNombreIgnoreCase(nombre);
    }

    @Override
    public long contar() {
        return repository.count();
    }

    static Universidad toDomain(UniversidadEntity e) {
        return new Universidad(e.getId(), e.getNombre(), e.getSigla(), e.getCiudad(), e.getPais(), e.getLogoUrl(),
                e.isDestacada(), e.getCreatedAt());
    }

    static UniversidadEntity toEntity(Universidad u) {
        UniversidadEntity e = new UniversidadEntity();
        e.setId(u.id());
        e.setNombre(u.nombre());
        e.setSigla(u.sigla());
        e.setCiudad(u.ciudad());
        e.setPais(u.pais());
        e.setLogoUrl(u.logoUrl());
        e.setDestacada(u.destacada());
        e.setCreatedAt(u.creadoEn());
        return e;
    }
}
