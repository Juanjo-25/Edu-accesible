package com.bancoestudio.domain.port.in;

import com.bancoestudio.domain.model.Facultad;
import com.bancoestudio.domain.model.Materia;
import com.bancoestudio.domain.model.Universidad;

/**
 * Gestión del catálogo (exclusivo del ADMIN_JEFE).
 */
public interface GestionCatalogoUseCase {

    Universidad crearUniversidad(CrearUniversidadCommand command);

    Facultad crearFacultad(CrearFacultadCommand command);

    Materia crearMateria(CrearMateriaCommand command);

    record CrearUniversidadCommand(String nombre, String sigla, String ciudad, String pais,
                                   String logoUrl, boolean destacada) {
    }

    record CrearFacultadCommand(Long universidadId, String nombre) {
    }

    record CrearMateriaCommand(Long facultadId, String codigo, String nombre, String descripcion, Integer semestre) {
    }
}
