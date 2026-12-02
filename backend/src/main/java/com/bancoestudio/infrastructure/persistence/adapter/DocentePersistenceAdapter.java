package com.bancoestudio.infrastructure.persistence.adapter;

import com.bancoestudio.domain.model.Docente;
import com.bancoestudio.domain.model.DocenteResumen;
import com.bancoestudio.domain.model.EstadoMaterial;
import com.bancoestudio.domain.port.out.DocenteRepositoryPort;
import com.bancoestudio.infrastructure.persistence.entity.DocenteEntity;
import com.bancoestudio.infrastructure.persistence.repository.DocenteJpaRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Component
public class DocentePersistenceAdapter implements DocenteRepositoryPort {

    private final DocenteJpaRepository repository;

    public DocentePersistenceAdapter(DocenteJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Docente guardar(Docente docente) {
        DocenteEntity e = new DocenteEntity();
        e.setId(docente.id());
        e.setUniversidadId(docente.universidadId());
        e.setNombre(docente.nombre());
        e.setNombreNormalizado(docente.nombreNormalizado());
        e.setCreatedAt(docente.creadoEn());
        return toDomain(repository.save(e));
    }

    @Override
    public Optional<Docente> buscarPorId(Long id) {
        return repository.findById(id).map(DocentePersistenceAdapter::toDomain);
    }

    @Override
    public List<Docente> buscarPorIds(Collection<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return repository.findAllById(ids).stream().map(DocentePersistenceAdapter::toDomain).toList();
    }

    @Override
    public Optional<Docente> buscarPorNombreNormalizado(Long universidadId, String nombreNormalizado) {
        return repository.findByUniversidadIdAndNombreNormalizado(universidadId, nombreNormalizado)
                .map(DocentePersistenceAdapter::toDomain);
    }

    @Override
    public List<Docente> buscar(Long universidadId, String texto, int limite) {
        return repository.buscar(universidadId, PatronBusqueda.de(texto), PageRequest.of(0, limite)).stream()
                .map(DocentePersistenceAdapter::toDomain)
                .toList();
    }

    @Override
    public List<DocenteResumen> listarConMaterialesAprobados(Long materiaId) {
        return repository.contarMaterialesPorDocente(materiaId, EstadoMaterial.APROBADO).stream()
                .map(r -> new DocenteResumen(r.id(), r.nombre(), r.totalMateriales()))
                .toList();
    }

    static Docente toDomain(DocenteEntity e) {
        return new Docente(e.getId(), e.getUniversidadId(), e.getNombre(), e.getNombreNormalizado(), e.getCreatedAt());
    }
}
