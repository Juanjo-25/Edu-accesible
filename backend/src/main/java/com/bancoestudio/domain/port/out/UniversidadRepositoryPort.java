package com.bancoestudio.domain.port.out;

import com.bancoestudio.domain.model.Universidad;

import java.util.List;
import java.util.Optional;

public interface UniversidadRepositoryPort {

    Universidad guardar(Universidad universidad);

    Optional<Universidad> buscarPorId(Long id);

    List<Universidad> listarTodas();

    boolean existePorSigla(String sigla);

    boolean existePorNombre(String nombre);

    long contar();
}
