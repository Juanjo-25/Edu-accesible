package com.bancoestudio.application.service;

import com.bancoestudio.domain.exception.RecursoNoEncontradoException;
import com.bancoestudio.domain.model.Materia;
import com.bancoestudio.domain.port.out.MateriaRepositoryPort;

import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Traduce identificadores de materias a entidades, verificando que todas existan.
 */
class ResolutorMaterias {

    private final MateriaRepositoryPort materias;

    ResolutorMaterias(MateriaRepositoryPort materias) {
        this.materias = materias;
    }

    /** Lanza 404 si alguna materia no existe. */
    List<Materia> resolverExistentes(Set<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        List<Materia> encontradas = materias.buscarPorIds(ids);
        if (encontradas.size() != ids.size()) {
            Set<Long> faltantes = new HashSet<>(ids);
            encontradas.forEach(m -> faltantes.remove(m.id()));
            throw new RecursoNoEncontradoException("Las materias con id " + faltantes + " no existen");
        }
        return ordenar(encontradas);
    }

    /** Carga por lote las materias de varios conjuntos de ids, indexadas por id. */
    Map<Long, Materia> mapa(Collection<Set<Long>> conjuntos) {
        Set<Long> todos = conjuntos.stream().flatMap(Set::stream).collect(Collectors.toSet());
        if (todos.isEmpty()) {
            return Map.of();
        }
        return materias.buscarPorIds(todos).stream().collect(Collectors.toMap(Materia::id, Function.identity()));
    }

    static List<Materia> seleccionar(Set<Long> ids, Map<Long, Materia> mapa) {
        return ordenar(ids.stream().map(mapa::get).filter(java.util.Objects::nonNull).toList());
    }

    private static List<Materia> ordenar(List<Materia> lista) {
        return lista.stream().sorted(Comparator.comparing(Materia::nombre)).toList();
    }
}
