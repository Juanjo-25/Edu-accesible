package com.bancoestudio.domain.port.out;

import com.bancoestudio.domain.model.Materia;
import com.bancoestudio.domain.model.MateriaResumen;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface MateriaRepositoryPort {

    Materia guardar(Materia materia);

    Optional<Materia> buscarPorId(Long id);

    List<Materia> buscarPorIds(Collection<Long> ids);

    /** Filtro en cascada: universidad -> facultad -> texto (nombre o código). Todos opcionales. */
    List<MateriaResumen> buscar(Long universidadId, Long facultadId, String texto, int limite);

    boolean existePorFacultadYCodigo(Long facultadId, String codigo);

    long contar();
}
