package com.bancoestudio.domain.port.in;

import com.bancoestudio.domain.model.Facultad;
import com.bancoestudio.domain.model.MateriaDetalle;
import com.bancoestudio.domain.model.MateriaResumen;
import com.bancoestudio.domain.model.Universidad;

import java.util.List;

/**
 * Consultas públicas del catálogo académico.
 */
public interface CatalogoUseCase {

    List<Universidad> listarUniversidades();

    List<Facultad> listarFacultades(Long universidadId);

    List<MateriaResumen> buscarMaterias(Long universidadId, Long facultadId, String texto);

    MateriaDetalle obtenerDetalleMateria(Long materiaId);
}
