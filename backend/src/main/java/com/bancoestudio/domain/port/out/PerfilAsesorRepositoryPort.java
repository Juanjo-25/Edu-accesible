package com.bancoestudio.domain.port.out;

import com.bancoestudio.domain.model.PerfilAsesor;

import java.util.List;
import java.util.Optional;

public interface PerfilAsesorRepositoryPort {

    PerfilAsesor guardar(PerfilAsesor perfil);

    Optional<PerfilAsesor> buscarPorUsuarioId(Long usuarioId);

    boolean existePorUsuarioId(Long usuarioId);

    List<PerfilAsesor> listarActivosPorMateria(Long materiaId);

    long contarActivos();

    long contarActivosPorMateria(Long materiaId);
}
