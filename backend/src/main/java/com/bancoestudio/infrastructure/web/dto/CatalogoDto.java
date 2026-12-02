package com.bancoestudio.infrastructure.web.dto;

import com.bancoestudio.domain.model.EstadisticasPlataforma;
import com.bancoestudio.domain.model.Facultad;
import com.bancoestudio.domain.model.Materia;
import com.bancoestudio.domain.model.MateriaDetalle;
import com.bancoestudio.domain.model.MateriaResumen;
import com.bancoestudio.domain.model.Universidad;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public final class CatalogoDto {

    private CatalogoDto() {
    }

    public record UniversidadResponse(Long id, String nombre, String sigla, String ciudad, String pais,
                                      String logoUrl, boolean destacada) {
        public static UniversidadResponse from(Universidad u) {
            return new UniversidadResponse(u.id(), u.nombre(), u.sigla(), u.ciudad(), u.pais(), u.logoUrl(),
                    u.destacada());
        }
    }

    public record FacultadResponse(Long id, Long universidadId, String nombre) {
        public static FacultadResponse from(Facultad f) {
            return new FacultadResponse(f.id(), f.universidadId(), f.nombre());
        }
    }

    public record MateriaResponse(Long id, Long facultadId, String codigo, String nombre, String descripcion,
                                  Integer semestre) {
        public static MateriaResponse from(Materia m) {
            return new MateriaResponse(m.id(), m.facultadId(), m.codigo(), m.nombre(), m.descripcion(), m.semestre());
        }
    }

    public record MateriaResumenResponse(Long id, String codigo, String nombre, String descripcion, Integer semestre,
                                         Long facultadId, String facultadNombre, Long universidadId,
                                         String universidadNombre, String universidadSigla) {
        public static MateriaResumenResponse from(MateriaResumen m) {
            return new MateriaResumenResponse(m.id(), m.codigo(), m.nombre(), m.descripcion(), m.semestre(),
                    m.facultadId(), m.facultadNombre(), m.universidadId(), m.universidadNombre(), m.universidadSigla());
        }
    }

    public record MateriaDetalleResponse(Long id, String codigo, String nombre, String descripcion, Integer semestre,
                                         FacultadResponse facultad, UniversidadResponse universidad,
                                         long totalMaterialesAprobados, long totalAsesores) {
        public static MateriaDetalleResponse from(MateriaDetalle d) {
            Materia m = d.materia();
            return new MateriaDetalleResponse(m.id(), m.codigo(), m.nombre(), m.descripcion(), m.semestre(),
                    FacultadResponse.from(d.facultad()), UniversidadResponse.from(d.universidad()),
                    d.totalMaterialesAprobados(), d.totalAsesores());
        }
    }

    public record EstadisticasResponse(long totalMateriales, long totalMaterias, long totalAsesores,
                                       long totalUniversidades, long totalUsuarios) {
        public static EstadisticasResponse from(EstadisticasPlataforma e) {
            return new EstadisticasResponse(e.totalMaterialesAprobados(), e.totalMaterias(), e.totalAsesores(),
                    e.totalUniversidades(), e.totalUsuarios());
        }
    }

    public record CrearUniversidadRequest(
            @NotBlank(message = "El nombre es obligatorio") @Size(max = 200) String nombre,
            @NotBlank(message = "La sigla es obligatoria") @Size(max = 30) String sigla,
            @NotBlank(message = "La ciudad es obligatoria") @Size(max = 120) String ciudad,
            @Size(max = 80) String pais,
            @Size(max = 500) String logoUrl,
            boolean destacada
    ) {
    }

    public record CrearFacultadRequest(
            @NotNull(message = "La universidad es obligatoria") Long universidadId,
            @NotBlank(message = "El nombre es obligatorio") @Size(max = 200) String nombre
    ) {
    }

    public record CrearMateriaRequest(
            @NotNull(message = "La facultad es obligatoria") Long facultadId,
            @NotBlank(message = "El código es obligatorio") @Size(max = 40) String codigo,
            @NotBlank(message = "El nombre es obligatorio") @Size(max = 200) String nombre,
            @Size(max = 2000) String descripcion,
            @Min(value = 1, message = "El semestre mínimo es 1") @Max(value = 12, message = "El semestre máximo es 12")
            Integer semestre
    ) {
    }
}
