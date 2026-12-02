package com.bancoestudio.infrastructure.web.dto;

import com.bancoestudio.domain.model.EstadoMaterial;
import com.bancoestudio.domain.model.Material;
import com.bancoestudio.domain.model.MaterialDetalle;
import com.bancoestudio.domain.model.TipoMaterial;
import com.bancoestudio.domain.model.UrlDescarga;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public final class MaterialDto {

    private MaterialDto() {
    }

    public record MaterialResponse(
            Long id,
            Long materiaId,
            String materiaNombre,
            String materiaCodigo,
            String titulo,
            String descripcion,
            TipoMaterial tipo,
            EstadoMaterial estado,
            String nombreArchivo,
            String contentType,
            long tamanoBytes,
            boolean tieneTexto,
            Long autorId,
            String autorNombre,
            Long docenteId,
            String docenteNombre,
            String motivoRechazo,
            Instant creadoEn,
            Instant moderadoEn
    ) {
        public static MaterialResponse from(MaterialDetalle d) {
            Material m = d.material();
            return new MaterialResponse(m.getId(), m.getMateriaId(), d.materiaNombre(), d.materiaCodigo(),
                    m.getTitulo(), m.getDescripcion(), m.getTipo(), m.getEstado(), m.getNombreArchivo(),
                    m.getContentType(), m.getTamanoBytes(), m.isTieneTexto(), m.getAutorId(), d.autorNombre(),
                    m.getDocenteId(), d.docenteNombre(), m.getMotivoRechazo(), m.getCreadoEn(), m.getModeradoEn());
        }
    }

    public record UrlDescargaResponse(String url, Instant expiraEn) {
        public static UrlDescargaResponse from(UrlDescarga u) {
            return new UrlDescargaResponse(u.url(), u.expiraEn());
        }
    }

    public record MotivoRequest(@Size(max = 500, message = "El motivo admite máximo 500 caracteres") String motivo) {
    }
}
