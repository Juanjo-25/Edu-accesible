package com.bancoestudio.domain.port.out;

import com.bancoestudio.domain.model.Docente;
import com.bancoestudio.domain.model.DocenteResumen;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface DocenteRepositoryPort {

    Docente guardar(Docente docente);

    Optional<Docente> buscarPorId(Long id);

    List<Docente> buscarPorIds(Collection<Long> ids);

    Optional<Docente> buscarPorNombreNormalizado(Long universidadId, String nombreNormalizado);

    /** Autocompletado: docentes de la universidad cuyo nombre contiene el texto (null = todos). */
    List<Docente> buscar(Long universidadId, String texto, int limite);

    /** Docentes con materiales APROBADOS en la materia, con su conteo. */
    List<DocenteResumen> listarConMaterialesAprobados(Long materiaId);
}
