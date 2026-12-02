package com.bancoestudio.domain.model;

import com.bancoestudio.domain.exception.ReglaNegocioException;

import java.time.Instant;
import java.util.Locale;

public record Materia(
        Long id,
        Long facultadId,
        String codigo,
        String nombre,
        String descripcion,
        Integer semestre,
        Instant creadoEn
) {

    public static Materia nueva(Long facultadId, String codigo, String nombre, String descripcion, Integer semestre) {
        if (semestre != null && (semestre < 1 || semestre > 12)) {
            throw new ReglaNegocioException("El semestre debe estar entre 1 y 12");
        }
        return new Materia(
                null,
                Validaciones.obligatorio(facultadId, "facultadId"),
                Validaciones.textoObligatorio(codigo, "codigo", 40).toUpperCase(Locale.ROOT),
                Validaciones.textoObligatorio(nombre, "nombre", 200),
                Validaciones.textoOpcional(descripcion, "descripcion", 2000),
                semestre,
                Instant.now());
    }
}
