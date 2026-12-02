package com.bancoestudio.domain.port.in;

import com.bancoestudio.domain.model.ArchivoEntrante;
import com.bancoestudio.domain.model.MaterialDetalle;
import com.bancoestudio.domain.model.Rol;
import com.bancoestudio.domain.model.TipoMaterial;
import com.bancoestudio.domain.model.UrlDescarga;

import java.util.List;

public interface MaterialUseCase {

    /** Sube un aporte: valida, extrae texto (PDFBox), lo guarda en Storage y queda PENDIENTE. */
    MaterialDetalle subirMaterial(SubirMaterialCommand command);

    List<MaterialDetalle> listarAprobados(Long materiaId, TipoMaterial tipo);

    List<MaterialDetalle> listarMisAportes(Long autorId);

    UrlDescarga obtenerUrlDescarga(Long materialId, Long usuarioId, Rol rol, boolean comoAdjunto);

    record SubirMaterialCommand(Long materiaId, Long autorId, String titulo, String descripcion,
                                TipoMaterial tipo, ArchivoEntrante archivo) {
    }
}
