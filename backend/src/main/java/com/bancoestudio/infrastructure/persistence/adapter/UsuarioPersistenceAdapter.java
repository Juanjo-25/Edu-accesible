package com.bancoestudio.infrastructure.persistence.adapter;

import com.bancoestudio.domain.model.Rol;
import com.bancoestudio.domain.model.Usuario;
import com.bancoestudio.domain.port.out.UsuarioRepositoryPort;
import com.bancoestudio.infrastructure.persistence.entity.UsuarioEntity;
import com.bancoestudio.infrastructure.persistence.repository.UsuarioJpaRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Component
public class UsuarioPersistenceAdapter implements UsuarioRepositoryPort {

    private final UsuarioJpaRepository repository;

    public UsuarioPersistenceAdapter(UsuarioJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Usuario guardar(Usuario usuario) {
        UsuarioEntity e = new UsuarioEntity();
        e.setId(usuario.getId());
        e.setNombre(usuario.getNombre());
        e.setEmail(usuario.getEmail());
        e.setPasswordHash(usuario.getPasswordHash());
        e.setRol(usuario.getRol());
        e.setUniversidadId(usuario.getUniversidadId());
        e.setActivo(usuario.isActivo());
        e.setCreatedAt(usuario.getCreadoEn());
        return toDomain(repository.save(e));
    }

    @Override
    public Optional<Usuario> buscarPorId(Long id) {
        return repository.findById(id).map(UsuarioPersistenceAdapter::toDomain);
    }

    @Override
    public Optional<Usuario> buscarPorEmail(String email) {
        return repository.findByEmail(email).map(UsuarioPersistenceAdapter::toDomain);
    }

    @Override
    public boolean existePorEmail(String email) {
        return repository.existsByEmail(email);
    }

    @Override
    public List<Usuario> buscarPorIds(Collection<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return repository.findAllById(ids).stream().map(UsuarioPersistenceAdapter::toDomain).toList();
    }

    @Override
    public List<Usuario> buscar(String texto, Rol rol, int limite) {
        return repository.buscar(rol, PatronBusqueda.de(texto), PageRequest.of(0, limite)).stream()
                .map(UsuarioPersistenceAdapter::toDomain)
                .toList();
    }

    @Override
    public long contar() {
        return repository.count();
    }

    static Usuario toDomain(UsuarioEntity e) {
        return new Usuario(e.getId(), e.getNombre(), e.getEmail(), e.getPasswordHash(), e.getRol(),
                e.getUniversidadId(), e.isActivo(), e.getCreatedAt());
    }
}
