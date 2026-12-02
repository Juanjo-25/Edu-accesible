package com.bancoestudio.domain.port.in;

import com.bancoestudio.domain.model.Docente;
import com.bancoestudio.domain.model.DocentesDeMateria;

import java.util.List;

/**
 * Consultas públicas de docentes: autocompletado al subir aportes y agrupación de materiales por docente.
 */
public interface DocenteUseCase {

    List<Docente> buscarDocentes(Long universidadId, String texto);

    DocentesDeMateria listarDocentesDeMateria(Long materiaId);
}
