package com.bancoestudio.domain.port.out;

import com.bancoestudio.domain.model.Facultad;

import java.util.List;
import java.util.Optional;

public interface FacultadRepositoryPort {

    Facultad guardar(Facultad facultad);

    Optional<Facultad> buscarPorId(Long id);

    List<Facultad> listarPorUniversidad(Long universidadId);

    boolean existePorUniversidadYNombre(Long universidadId, String nombre);
}
