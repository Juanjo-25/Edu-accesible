package com.bancoestudio.infrastructure.persistence.adapter;

import com.bancoestudio.domain.model.EstadoMaterial;
import com.bancoestudio.domain.model.Material;
import com.bancoestudio.domain.model.TextoMaterial;
import com.bancoestudio.domain.model.FiltroMateriales;
import com.bancoestudio.domain.port.out.MaterialRepositoryPort;
import com.bancoestudio.infrastructure.persistence.entity.MaterialEntity;
import com.bancoestudio.infrastructure.persistence.entity.MaterialTextoEntity;
import com.bancoestudio.infrastructure.persistence.repository.MaterialJpaRepository;
import com.bancoestudio.infrastructure.persistence.repository.MaterialTextoJpaRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Component
public class MaterialPersistenceAdapter implements MaterialRepositoryPort {

    private final MaterialJpaRepository materialRepository;
    private final MaterialTextoJpaRepository textoRepository;

    public MaterialPersistenceAdapter(MaterialJpaRepository materialRepository,
                                      MaterialTextoJpaRepository textoRepository) {
        this.materialRepository = materialRepository;
        this.textoRepository = textoRepository;
    }

    @Override
    @Transactional
    public Material guardarConTexto(Material material, String textoExtraido) {
        MaterialEntity guardado = materialRepository.save(toEntity(material));
        if (textoExtraido != null && !textoExtraido.isBlank()) {
            MaterialTextoEntity texto = new MaterialTextoEntity();
            texto.setMaterialId(guardado.getId());
            texto.setContenido(textoExtraido);
            texto.setCaracteres(textoExtraido.length());
            texto.setCreatedAt(Instant.now());
            textoRepository.save(texto);
        }
        return toDomain(guardado);
    }

    @Override
    public Material guardar(Material material) {
        return toDomain(materialRepository.save(toEntity(material)));
    }

    @Override
    public Optional<Material> buscarPorId(Long id) {
        return materialRepository.findById(id).map(MaterialPersistenceAdapter::toDomain);
    }

    @Override
    public List<Material> listarPorMateriaYEstado(Long materiaId, EstadoMaterial estado, FiltroMateriales filtro) {
        return materialRepository.buscarPorMateria(materiaId, estado, filtro.tipo(), filtro.docenteId(),
                        filtro.sinDocente()).stream()
                .map(MaterialPersistenceAdapter::toDomain)
                .toList();
    }

    @Override
    public List<Material> listarPorAutor(Long autorId) {
        return materialRepository.findByAutorIdOrderByCreatedAtDesc(autorId).stream()
                .map(MaterialPersistenceAdapter::toDomain)
                .toList();
    }

    @Override
    public List<Material> listarPorEstado(EstadoMaterial estado, int limite) {
        return materialRepository.findByEstadoOrderByCreatedAtAsc(estado, PageRequest.of(0, limite)).stream()
                .map(MaterialPersistenceAdapter::toDomain)
                .toList();
    }

    @Override
    public List<TextoMaterial> obtenerTextosAprobados(Long materiaId, Long docenteId, int maximoMateriales) {
        return materialRepository.buscarTextos(materiaId, EstadoMaterial.APROBADO, docenteId,
                        PageRequest.of(0, maximoMateriales))
                .stream()
                .map(r -> new TextoMaterial(r.materialId(), r.titulo(), r.contenido()))
                .toList();
    }

    @Override
    public long contarPorEstado(EstadoMaterial estado) {
        return materialRepository.countByEstado(estado);
    }

    @Override
    public long contarPorMateriaYEstado(Long materiaId, EstadoMaterial estado) {
        return materialRepository.countByMateriaIdAndEstado(materiaId, estado);
    }

    @Override
    public long contarAprobadosSinDocente(Long materiaId) {
        return materialRepository.countByMateriaIdAndEstadoAndDocenteIdIsNull(materiaId, EstadoMaterial.APROBADO);
    }

    static Material toDomain(MaterialEntity e) {
        return new Material(e.getId(), e.getMateriaId(), e.getAutorId(), e.getDocenteId(), e.getTitulo(),
                e.getDescripcion(), e.getTipo(), e.getEstado(), e.getStoragePath(), e.getNombreArchivo(),
                e.getContentType(), e.getTamanoBytes(), e.isTieneTexto(), e.getMotivoRechazo(), e.getModeradorId(),
                e.getModeradoAt(), e.getCreatedAt());
    }

    static MaterialEntity toEntity(Material m) {
        MaterialEntity e = new MaterialEntity();
        e.setId(m.getId());
        e.setMateriaId(m.getMateriaId());
        e.setAutorId(m.getAutorId());
        e.setDocenteId(m.getDocenteId());
        e.setTitulo(m.getTitulo());
        e.setDescripcion(m.getDescripcion());
        e.setTipo(m.getTipo());
        e.setEstado(m.getEstado());
        e.setStoragePath(m.getStoragePath());
        e.setNombreArchivo(m.getNombreArchivo());
        e.setContentType(m.getContentType());
        e.setTamanoBytes(m.getTamanoBytes());
        e.setTieneTexto(m.isTieneTexto());
        e.setMotivoRechazo(m.getMotivoRechazo());
        e.setModeradorId(m.getModeradorId());
        e.setModeradoAt(m.getModeradoEn());
        e.setCreatedAt(m.getCreadoEn());
        return e;
    }
}
