package com.bancoestudio.domain.port.out;

import com.bancoestudio.domain.model.EstadoMaterial;
import com.bancoestudio.domain.model.FiltroMateriales;
import com.bancoestudio.domain.model.Material;
import com.bancoestudio.domain.model.TextoMaterial;

import java.util.List;
import java.util.Optional;

public interface MaterialRepositoryPort {

    /** Guarda el material y, si existe, su texto extraído, en una sola transacción. */
    Material guardarConTexto(Material material, String textoExtraido);

    Material guardar(Material material);

    Optional<Material> buscarPorId(Long id);

    /** Filtros opcionales por tipo y docente (ver {@link FiltroMateriales}). */
    List<Material> listarPorMateriaYEstado(Long materiaId, EstadoMaterial estado, FiltroMateriales filtro);

    List<Material> listarPorAutor(Long autorId);

    List<Material> listarPorEstado(EstadoMaterial estado, int limite);

    /** Textos de los materiales APROBADOS más recientes de una materia; docenteId null = todos los docentes. */
    List<TextoMaterial> obtenerTextosAprobados(Long materiaId, Long docenteId, int maximoMateriales);

    long contarPorEstado(EstadoMaterial estado);

    long contarPorMateriaYEstado(Long materiaId, EstadoMaterial estado);

    long contarAprobadosSinDocente(Long materiaId);
}
