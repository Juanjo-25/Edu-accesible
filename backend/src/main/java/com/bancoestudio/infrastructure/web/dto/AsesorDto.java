package com.bancoestudio.infrastructure.web.dto;

import com.bancoestudio.domain.model.AsesorDisponible;
import com.bancoestudio.domain.model.CvAsesor;
import com.bancoestudio.domain.model.EstadoSolicitud;
import com.bancoestudio.domain.model.Moneda;
import com.bancoestudio.domain.model.PerfilAsesor;
import com.bancoestudio.domain.model.SolicitudAsesor;
import com.bancoestudio.domain.model.SolicitudAsesorDetalle;
import com.bancoestudio.domain.model.TipoContacto;
import com.bancoestudio.infrastructure.web.dto.CatalogoDto.MateriaResponse;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Set;

public final class AsesorDto {

    private AsesorDto() {
    }

    public record PostulacionRequest(
            @NotBlank(message = "Describe tu experiencia")
            @Size(min = 30, max = 3000, message = "La descripción debe tener entre 30 y 3000 caracteres")
            String descripcion,
            @NotNull(message = "La tarifa por hora es obligatoria")
            @DecimalMin(value = "0.01", message = "La tarifa debe ser mayor que cero") BigDecimal tarifaHora,
            @NotNull(message = "La moneda es obligatoria (COP o USD)") Moneda moneda,
            @NotNull(message = "El tipo de contacto es obligatorio") TipoContacto tipoContacto,
            @NotBlank(message = "El contacto es obligatorio") @Size(max = 300) String contacto,
            @NotEmpty(message = "Selecciona al menos una materia") Set<Long> materiaIds
    ) {
    }

    public record ActualizarPerfilRequest(
            @NotBlank(message = "Describe tu experiencia")
            @Size(min = 30, max = 3000, message = "La descripción debe tener entre 30 y 3000 caracteres")
            String descripcion,
            @NotNull(message = "La tarifa por hora es obligatoria")
            @DecimalMin(value = "0.01", message = "La tarifa debe ser mayor que cero") BigDecimal tarifaHora,
            @NotNull(message = "La moneda es obligatoria (COP o USD)") Moneda moneda,
            @NotNull(message = "El tipo de contacto es obligatorio") TipoContacto tipoContacto,
            @NotBlank(message = "El contacto es obligatorio") @Size(max = 300) String contacto,
            @NotEmpty(message = "Selecciona al menos una materia") Set<Long> materiaIds,
            Boolean activo
    ) {
    }

    public record AsesorResponse(
            Long usuarioId,
            String nombre,
            String descripcion,
            BigDecimal tarifaHora,
            Moneda moneda,
            TipoContacto tipoContacto,
            String contacto,
            String enlaceContacto,
            boolean activo,
            List<MateriaResponse> materias,
            Instant actualizadoEn,
            /** null si el asesor aún no ha publicado su hoja de vida. */
            CvResponse cv,
            /** null si aún no tiene reseñas. */
            Double calificacionPromedio,
            long totalCalificaciones
    ) {
        public static AsesorResponse from(AsesorDisponible a) {
            PerfilAsesor p = a.perfil();
            return new AsesorResponse(p.getUsuarioId(), a.nombre(), p.getDescripcion(), p.getTarifa().montoPorHora(),
                    p.getTarifa().moneda(), p.getContacto().tipo(), p.getContacto().valor(), p.getContacto().enlace(),
                    p.isActivo(), a.materias().stream().map(MateriaResponse::from).toList(), p.getActualizadoEn(),
                    p.getCv().map(CvResponse::from).orElse(null),
                    a.calificaciones().promedio(), a.calificaciones().total());
        }
    }

    /** Datos públicos de la hoja de vida; la ruta interna del almacenamiento nunca sale del backend. */
    public record CvResponse(String nombreArchivo, long tamanoBytes, Instant actualizadoEn) {
        public static CvResponse from(CvAsesor cv) {
            return new CvResponse(cv.nombreArchivo(), cv.tamanoBytes(), cv.actualizadoEn());
        }
    }

    public record SolicitudAsesorResponse(
            Long id,
            Long usuarioId,
            String usuarioNombre,
            String usuarioEmail,
            String descripcion,
            BigDecimal tarifaHora,
            Moneda moneda,
            TipoContacto tipoContacto,
            String contacto,
            EstadoSolicitud estado,
            String motivoRechazo,
            List<MateriaResponse> materias,
            Instant creadoEn,
            Instant revisadoEn
    ) {
        public static SolicitudAsesorResponse from(SolicitudAsesorDetalle d) {
            SolicitudAsesor s = d.solicitud();
            return new SolicitudAsesorResponse(s.getId(), s.getUsuarioId(), d.usuarioNombre(), d.usuarioEmail(),
                    s.getDescripcion(), s.getTarifa().montoPorHora(), s.getTarifa().moneda(), s.getContacto().tipo(),
                    s.getContacto().valor(), s.getEstado(), s.getMotivoRechazo(),
                    d.materias().stream().map(MateriaResponse::from).toList(), s.getCreadoEn(), s.getRevisadoEn());
        }
    }
}
