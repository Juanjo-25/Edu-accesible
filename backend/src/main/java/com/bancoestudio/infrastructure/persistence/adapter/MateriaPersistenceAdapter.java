package com.bancoestudio.infrastructure.persistence.adapter;

import com.bancoestudio.domain.model.Materia;
import com.bancoestudio.domain.model.MateriaResumen;
import com.bancoestudio.domain.port.out.MateriaRepositoryPort;
import com.bancoestudio.infrastructure.persistence.entity.MateriaEntity;
import com.bancoestudio.infrastructure.persistence.repository.MateriaJpaRepository;
import com.bancoestudio.infrastructure.persistence.repository.MateriaResumenRow;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Component
public class MateriaPersistenceAdapter implements MateriaRepositoryPort {

    private final MateriaJpaRepository repository;

    public MateriaPersistenceAdapter(MateriaJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Materia guardar(Materia materia) {
        MateriaEntity e = new MateriaEntity();
        e.setId(materia.id());
        e.setFacultadId(materia.facultadId());
        e.setCodigo(materia.codigo());
        e.setNombre(materia.nombre());
        e.setDescripcion(materia.descripcion());
        e.setSemestre(materia.semestre());
        e.setCreatedAt(materia.creadoEn());
        return toDomain(repository.save(e));
    }

    @Override
    public Optional<Materia> buscarPorId(Long id) {
        return repository.findById(id).map(MateriaPersistenceAdapter::toDomain);
    }

    @Override
    public List<Materia> buscarPorIds(Collection<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return repository.findAllById(ids).stream().map(MateriaPersistenceAdapter::toDomain).toList();
    }

    @Override
    public List<MateriaResumen> buscar(Long universidadId, Long facultadId, String texto, int limite) {
        return repository.buscar(universidadId, facultadId, PatronBusqueda.de(texto), PageRequest.of(0, limite)).stream()
                .map(MateriaPersistenceAdapter::toResumen)
                .toList();
    }

    @Override
    public boolean existePorFacultadYCodigo(Long facultadId, String codigo) {
        return repository.existsByFacultadIdAndCodigoIgnoreCase(facultadId, codigo);
    }

    @Override
    public long contar() {
        return repository.count();
    }

    static Materia toDomain(MateriaEntity e) {
        return new Materia(e.getId(), e.getFacultadId(), e.getCodigo(), e.getNombre(), e.getDescripcion(),
                e.getSemestre(), e.getCreatedAt());
    }

    private static MateriaResumen toResumen(MateriaResumenRow r) {
        return new MateriaResumen(r.id(), r.codigo(), r.nombre(), r.descripcion(), r.semestre(), r.facultadId(),
                r.facultadNombre(), r.universidadId(), r.universidadNombre(), r.universidadSigla());
    }
}
