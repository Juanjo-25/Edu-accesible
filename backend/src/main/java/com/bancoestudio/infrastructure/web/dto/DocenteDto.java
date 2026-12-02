package com.bancoestudio.infrastructure.web.dto;

import com.bancoestudio.domain.model.Docente;
import com.bancoestudio.domain.model.DocenteResumen;
import com.bancoestudio.domain.model.DocentesDeMateria;

import java.util.List;

public final class DocenteDto {

    private DocenteDto() {
    }

    public record DocenteResponse(Long id, String nombre) {
        public static DocenteResponse from(Docente d) {
            return new DocenteResponse(d.id(), d.nombre());
        }
    }

    public record DocenteConMaterialesResponse(Long id, String nombre, long totalMateriales) {
        public static DocenteConMaterialesResponse from(DocenteResumen d) {
            return new DocenteConMaterialesResponse(d.id(), d.nombre(), d.totalMateriales());
        }
    }

    public record DocentesDeMateriaResponse(List<DocenteConMaterialesResponse> docentes, long materialesSinDocente) {
        public static DocentesDeMateriaResponse from(DocentesDeMateria d) {
            return new DocentesDeMateriaResponse(
                    d.docentes().stream().map(DocenteConMaterialesResponse::from).toList(),
                    d.materialesSinDocente());
        }
    }
}
