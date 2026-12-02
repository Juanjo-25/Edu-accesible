package com.bancoestudio.application.service;

import com.bancoestudio.domain.exception.RecursoNoEncontradoException;
import com.bancoestudio.domain.model.EstadoMaterial;
import com.bancoestudio.domain.model.Material;
import com.bancoestudio.domain.model.MaterialDetalle;
import com.bancoestudio.domain.port.in.ModeracionUseCase;
import com.bancoestudio.domain.port.out.DocenteRepositoryPort;
import com.bancoestudio.domain.port.out.MateriaRepositoryPort;
import com.bancoestudio.domain.port.out.MaterialRepositoryPort;
import com.bancoestudio.domain.port.out.UsuarioRepositoryPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public class ModeracionService implements ModeracionUseCase {

    private static final int LIMITE_BANDEJA = 200;

    private final MaterialRepositoryPort materiales;
    private final EnriquecedorMateriales enriquecedor;

    public ModeracionService(MaterialRepositoryPort materiales, UsuarioRepositoryPort usuarios,
                             MateriaRepositoryPort materias, DocenteRepositoryPort docentes) {
        this.materiales = materiales;
        this.enriquecedor = new EnriquecedorMateriales(usuarios, materias, docentes);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MaterialDetalle> listarPorEstado(EstadoMaterial estado) {
        EstadoMaterial filtro = estado == null ? EstadoMaterial.PENDIENTE : estado;
        return enriquecedor.enriquecer(materiales.listarPorEstado(filtro, LIMITE_BANDEJA));
    }

    @Override
    @Transactional
    public MaterialDetalle aprobar(Long materialId, Long moderadorId) {
        Material material = buscar(materialId);
        material.aprobar(moderadorId);
        return enriquecedor.enriquecer(materiales.guardar(material));
    }

    @Override
    @Transactional
    public MaterialDetalle rechazar(Long materialId, Long moderadorId, String motivo) {
        Material material = buscar(materialId);
        material.rechazar(moderadorId, motivo);
        return enriquecedor.enriquecer(materiales.guardar(material));
    }

    private Material buscar(Long materialId) {
        return materiales.buscarPorId(materialId)
                .orElseThrow(() -> RecursoNoEncontradoException.de("Material", materialId));
    }
}
