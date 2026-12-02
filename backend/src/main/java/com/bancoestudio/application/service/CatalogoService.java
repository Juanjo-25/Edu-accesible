package com.bancoestudio.application.service;

import com.bancoestudio.domain.exception.ConflictoException;
import com.bancoestudio.domain.exception.RecursoNoEncontradoException;
import com.bancoestudio.domain.model.EstadoMaterial;
import com.bancoestudio.domain.model.Facultad;
import com.bancoestudio.domain.model.Materia;
import com.bancoestudio.domain.model.MateriaDetalle;
import com.bancoestudio.domain.model.MateriaResumen;
import com.bancoestudio.domain.model.Universidad;
import com.bancoestudio.domain.port.in.CatalogoUseCase;
import com.bancoestudio.domain.port.in.GestionCatalogoUseCase;
import com.bancoestudio.domain.port.out.FacultadRepositoryPort;
import com.bancoestudio.domain.port.out.MateriaRepositoryPort;
import com.bancoestudio.domain.port.out.MaterialRepositoryPort;
import com.bancoestudio.domain.port.out.PerfilAsesorRepositoryPort;
import com.bancoestudio.domain.port.out.UniversidadRepositoryPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public class CatalogoService implements CatalogoUseCase, GestionCatalogoUseCase {

    private static final int LIMITE_MATERIAS = 200;

    private final UniversidadRepositoryPort universidades;
    private final FacultadRepositoryPort facultades;
    private final MateriaRepositoryPort materias;
    private final MaterialRepositoryPort materiales;
    private final PerfilAsesorRepositoryPort perfiles;

    public CatalogoService(UniversidadRepositoryPort universidades, FacultadRepositoryPort facultades,
                           MateriaRepositoryPort materias, MaterialRepositoryPort materiales,
                           PerfilAsesorRepositoryPort perfiles) {
        this.universidades = universidades;
        this.facultades = facultades;
        this.materias = materias;
        this.materiales = materiales;
        this.perfiles = perfiles;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Universidad> listarUniversidades() {
        return universidades.listarTodas();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Facultad> listarFacultades(Long universidadId) {
        if (universidades.buscarPorId(universidadId).isEmpty()) {
            throw RecursoNoEncontradoException.de("Universidad", universidadId);
        }
        return facultades.listarPorUniversidad(universidadId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MateriaResumen> buscarMaterias(Long universidadId, Long facultadId, String texto) {
        String filtro = (texto == null || texto.isBlank()) ? null : texto.trim();
        return materias.buscar(universidadId, facultadId, filtro, LIMITE_MATERIAS);
    }

    @Override
    @Transactional(readOnly = true)
    public MateriaDetalle obtenerDetalleMateria(Long materiaId) {
        Materia materia = materias.buscarPorId(materiaId)
                .orElseThrow(() -> RecursoNoEncontradoException.de("Materia", materiaId));
        Facultad facultad = facultades.buscarPorId(materia.facultadId())
                .orElseThrow(() -> RecursoNoEncontradoException.de("Facultad", materia.facultadId()));
        Universidad universidad = universidades.buscarPorId(facultad.universidadId())
                .orElseThrow(() -> RecursoNoEncontradoException.de("Universidad", facultad.universidadId()));
        long totalMateriales = materiales.contarPorMateriaYEstado(materiaId, EstadoMaterial.APROBADO);
        long totalAsesores = perfiles.contarActivosPorMateria(materiaId);
        return new MateriaDetalle(materia, facultad, universidad, totalMateriales, totalAsesores);
    }

    @Override
    @Transactional
    public Universidad crearUniversidad(CrearUniversidadCommand command) {
        Universidad nueva = Universidad.nueva(command.nombre(), command.sigla(), command.ciudad(),
                command.pais(), command.logoUrl(), command.destacada());
        if (universidades.existePorSigla(nueva.sigla())) {
            throw new ConflictoException("Ya existe una universidad con la sigla " + nueva.sigla());
        }
        if (universidades.existePorNombre(nueva.nombre())) {
            throw new ConflictoException("Ya existe una universidad llamada " + nueva.nombre());
        }
        return universidades.guardar(nueva);
    }

    @Override
    @Transactional
    public Facultad crearFacultad(CrearFacultadCommand command) {
        Facultad nueva = Facultad.nueva(command.universidadId(), command.nombre());
        if (universidades.buscarPorId(nueva.universidadId()).isEmpty()) {
            throw RecursoNoEncontradoException.de("Universidad", nueva.universidadId());
        }
        if (facultades.existePorUniversidadYNombre(nueva.universidadId(), nueva.nombre())) {
            throw new ConflictoException("La universidad ya tiene una facultad llamada " + nueva.nombre());
        }
        return facultades.guardar(nueva);
    }

    @Override
    @Transactional
    public Materia crearMateria(CrearMateriaCommand command) {
        Materia nueva = Materia.nueva(command.facultadId(), command.codigo(), command.nombre(),
                command.descripcion(), command.semestre());
        if (facultades.buscarPorId(nueva.facultadId()).isEmpty()) {
            throw RecursoNoEncontradoException.de("Facultad", nueva.facultadId());
        }
        if (materias.existePorFacultadYCodigo(nueva.facultadId(), nueva.codigo())) {
            throw new ConflictoException("La facultad ya tiene una materia con el código " + nueva.codigo());
        }
        return materias.guardar(nueva);
    }
}
