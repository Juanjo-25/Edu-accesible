package com.bancoestudio.application.service;

import com.bancoestudio.domain.model.Docente;
import com.bancoestudio.domain.model.Material;
import com.bancoestudio.domain.model.MaterialDetalle;
import com.bancoestudio.domain.model.Materia;
import com.bancoestudio.domain.model.Usuario;
import com.bancoestudio.domain.port.out.DocenteRepositoryPort;
import com.bancoestudio.domain.port.out.MateriaRepositoryPort;
import com.bancoestudio.domain.port.out.UsuarioRepositoryPort;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Completa materiales con el nombre del autor, de la materia y del docente usando consultas por lote (sin N+1).
 */
class EnriquecedorMateriales {

    private final UsuarioRepositoryPort usuarios;
    private final MateriaRepositoryPort materias;
    private final DocenteRepositoryPort docentes;

    EnriquecedorMateriales(UsuarioRepositoryPort usuarios, MateriaRepositoryPort materias,
                           DocenteRepositoryPort docentes) {
        this.usuarios = usuarios;
        this.materias = materias;
        this.docentes = docentes;
    }

    List<MaterialDetalle> enriquecer(List<Material> lista) {
        if (lista.isEmpty()) {
            return List.of();
        }
        Set<Long> autorIds = lista.stream().map(Material::getAutorId).collect(Collectors.toSet());
        Set<Long> materiaIds = lista.stream().map(Material::getMateriaId).collect(Collectors.toSet());
        Set<Long> docenteIds = lista.stream().map(Material::getDocenteId).filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Map<Long, Usuario> autores = usuarios.buscarPorIds(autorIds).stream()
                .collect(Collectors.toMap(Usuario::getId, Function.identity()));
        Map<Long, Materia> materiasPorId = materias.buscarPorIds(materiaIds).stream()
                .collect(Collectors.toMap(Materia::id, Function.identity()));
        Map<Long, Docente> docentesPorId = docenteIds.isEmpty() ? Map.of() : docentes.buscarPorIds(docenteIds).stream()
                .collect(Collectors.toMap(Docente::id, Function.identity()));
        return lista.stream().map(material -> {
            Usuario autor = autores.get(material.getAutorId());
            Materia materia = materiasPorId.get(material.getMateriaId());
            Docente docente = material.getDocenteId() == null ? null : docentesPorId.get(material.getDocenteId());
            return new MaterialDetalle(
                    material,
                    autor == null ? "Usuario eliminado" : autor.getNombre(),
                    materia == null ? "" : materia.nombre(),
                    materia == null ? "" : materia.codigo(),
                    docente == null ? null : docente.nombre());
        }).toList();
    }

    MaterialDetalle enriquecer(Material material) {
        return enriquecer(List.of(material)).get(0);
    }
}
