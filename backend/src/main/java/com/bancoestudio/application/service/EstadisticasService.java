package com.bancoestudio.application.service;

import com.bancoestudio.domain.model.EstadisticasPlataforma;
import com.bancoestudio.domain.model.EstadoMaterial;
import com.bancoestudio.domain.port.in.EstadisticasUseCase;
import com.bancoestudio.domain.port.out.MateriaRepositoryPort;
import com.bancoestudio.domain.port.out.MaterialRepositoryPort;
import com.bancoestudio.domain.port.out.PerfilAsesorRepositoryPort;
import com.bancoestudio.domain.port.out.UniversidadRepositoryPort;
import com.bancoestudio.domain.port.out.UsuarioRepositoryPort;
import org.springframework.transaction.annotation.Transactional;

public class EstadisticasService implements EstadisticasUseCase {

    private final MaterialRepositoryPort materiales;
    private final MateriaRepositoryPort materias;
    private final PerfilAsesorRepositoryPort perfiles;
    private final UniversidadRepositoryPort universidades;
    private final UsuarioRepositoryPort usuarios;

    public EstadisticasService(MaterialRepositoryPort materiales, MateriaRepositoryPort materias,
                               PerfilAsesorRepositoryPort perfiles, UniversidadRepositoryPort universidades,
                               UsuarioRepositoryPort usuarios) {
        this.materiales = materiales;
        this.materias = materias;
        this.perfiles = perfiles;
        this.universidades = universidades;
        this.usuarios = usuarios;
    }

    @Override
    @Transactional(readOnly = true)
    public EstadisticasPlataforma obtenerEstadisticas() {
        return new EstadisticasPlataforma(
                materiales.contarPorEstado(EstadoMaterial.APROBADO),
                materias.contar(),
                perfiles.contarActivos(),
                universidades.contar(),
                usuarios.contar());
    }
}
