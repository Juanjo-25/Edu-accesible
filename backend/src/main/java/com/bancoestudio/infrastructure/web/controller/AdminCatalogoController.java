package com.bancoestudio.infrastructure.web.controller;

import com.bancoestudio.domain.port.in.GestionCatalogoUseCase;
import com.bancoestudio.domain.port.in.GestionCatalogoUseCase.CrearFacultadCommand;
import com.bancoestudio.domain.port.in.GestionCatalogoUseCase.CrearMateriaCommand;
import com.bancoestudio.domain.port.in.GestionCatalogoUseCase.CrearUniversidadCommand;
import com.bancoestudio.infrastructure.web.dto.CatalogoDto.CrearFacultadRequest;
import com.bancoestudio.infrastructure.web.dto.CatalogoDto.CrearMateriaRequest;
import com.bancoestudio.infrastructure.web.dto.CatalogoDto.CrearUniversidadRequest;
import com.bancoestudio.infrastructure.web.dto.CatalogoDto.FacultadResponse;
import com.bancoestudio.infrastructure.web.dto.CatalogoDto.MateriaResponse;
import com.bancoestudio.infrastructure.web.dto.CatalogoDto.UniversidadResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Creación rápida de universidades, facultades y materias (ADMIN_JEFE).
 */
@RestController
@RequestMapping("/api/admin")
public class AdminCatalogoController {

    private final GestionCatalogoUseCase gestionCatalogo;

    public AdminCatalogoController(GestionCatalogoUseCase gestionCatalogo) {
        this.gestionCatalogo = gestionCatalogo;
    }

    @PostMapping("/universidades")
    @ResponseStatus(HttpStatus.CREATED)
    public UniversidadResponse crearUniversidad(@Valid @RequestBody CrearUniversidadRequest r) {
        return UniversidadResponse.from(gestionCatalogo.crearUniversidad(new CrearUniversidadCommand(
                r.nombre(), r.sigla(), r.ciudad(), r.pais(), r.logoUrl(), r.destacada())));
    }

    @PostMapping("/facultades")
    @ResponseStatus(HttpStatus.CREATED)
    public FacultadResponse crearFacultad(@Valid @RequestBody CrearFacultadRequest r) {
        return FacultadResponse.from(gestionCatalogo.crearFacultad(new CrearFacultadCommand(r.universidadId(), r.nombre())));
    }

    @PostMapping("/materias")
    @ResponseStatus(HttpStatus.CREATED)
    public MateriaResponse crearMateria(@Valid @RequestBody CrearMateriaRequest r) {
        return MateriaResponse.from(gestionCatalogo.crearMateria(new CrearMateriaCommand(
                r.facultadId(), r.codigo(), r.nombre(), r.descripcion(), r.semestre())));
    }
}
