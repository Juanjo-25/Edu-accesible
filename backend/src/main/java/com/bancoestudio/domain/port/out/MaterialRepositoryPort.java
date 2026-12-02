package com.bancoestudio.domain.port.out;

import com.bancoestudio.domain.model.EstadoMaterial;
import com.bancoestudio.domain.model.Material;
import com.bancoestudio.domain.model.TextoMaterial;
import com.bancoestudio.domain.model.TipoMaterial;

import java.util.List;
import java.util.Optional;

public interface MaterialRepositoryPort {

    /** Guarda el material y, si existe, su texto extraído, en una sola transacción. */
    Material guardarConTexto(Material material, String textoExtraido);

    Material guardar(Material material);

    Optional<Material> buscarPorId(Long id);

    /** tipo puede ser null para no filtrar. */
    List<Material> listarPorMateriaYEstado(Long materiaId, EstadoMaterial estado, TipoMaterial tipo);

    List<Material> listarPorAutor(Long autorId);

    List<Material> listarPorEstado(EstadoMaterial estado, int limite);

    /** Textos de los materiales APROBADOS más recientes de una materia. */
    List<TextoMaterial> obtenerTextosAprobados(Long materiaId, int maximoMateriales);

    long contarPorEstado(EstadoMaterial estado);

    long contarPorMateriaYEstado(Long materiaId, EstadoMaterial estado);
}
