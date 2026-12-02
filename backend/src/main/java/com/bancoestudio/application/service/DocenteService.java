package com.bancoestudio.application.service;

import com.bancoestudio.domain.exception.RecursoNoEncontradoException;
import com.bancoestudio.domain.model.Docente;
import com.bancoestudio.domain.model.DocentesDeMateria;
import com.bancoestudio.domain.port.in.DocenteUseCase;
import com.bancoestudio.domain.port.out.DocenteRepositoryPort;
import com.bancoestudio.domain.port.out.MateriaRepositoryPort;
import com.bancoestudio.domain.port.out.MaterialRepositoryPort;
import com.bancoestudio.domain.port.out.UniversidadRepositoryPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public class DocenteService implements DocenteUseCase {

    private static final int LIMITE_AUTOCOMPLETADO = 20;

    private final DocenteRepositoryPort docentes;
    private final UniversidadRepositoryPort universidades;
    private final MateriaRepositoryPort materias;
    private final MaterialRepositoryPort materiales;

    public DocenteService(DocenteRepositoryPort docentes, UniversidadRepositoryPort universidades,
                          MateriaRepositoryPort materias, MaterialRepositoryPort materiales) {
        this.docentes = docentes;
        this.universidades = universidades;
        this.materias = materias;
        this.materiales = materiales;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Docente> buscarDocentes(Long universidadId, String texto) {
        if (universidades.buscarPorId(universidadId).isEmpty()) {
            throw RecursoNoEncontradoException.de("Universidad", universidadId);
        }
        String filtro = (texto == null || texto.isBlank()) ? null : Docente.normalizar(texto);
        return docentes.buscar(universidadId, filtro, LIMITE_AUTOCOMPLETADO);
    }

    @Override
    @Transactional(readOnly = true)
    public DocentesDeMateria listarDocentesDeMateria(Long materiaId) {
        if (materias.buscarPorId(materiaId).isEmpty()) {
            throw RecursoNoEncontradoException.de("Materia", materiaId);
        }
        return new DocentesDeMateria(docentes.listarConMaterialesAprobados(materiaId),
                materiales.contarAprobadosSinDocente(materiaId));
    }
}
