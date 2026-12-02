package com.bancoestudio.infrastructure.web.controller;

import com.bancoestudio.domain.port.in.CatalogoUseCase;
import com.bancoestudio.infrastructure.web.dto.CatalogoDto.FacultadResponse;
import com.bancoestudio.infrastructure.web.dto.CatalogoDto.MateriaDetalleResponse;
import com.bancoestudio.infrastructure.web.dto.CatalogoDto.MateriaResumenResponse;
import com.bancoestudio.infrastructure.web.dto.CatalogoDto.UniversidadResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Catálogo público: Universidad -> Facultad -> Materia.
 */
@RestController
@RequestMapping("/api/catalogo")
public class CatalogoController {

    private final CatalogoUseCase catalogo;

    public CatalogoController(CatalogoUseCase catalogo) {
        this.catalogo = catalogo;
    }

    @GetMapping("/universidades")
    public List<UniversidadResponse> universidades() {
        return catalogo.listarUniversidades().stream().map(UniversidadResponse::from).toList();
    }

    @GetMapping("/universidades/{universidadId}/facultades")
    public List<FacultadResponse> facultades(@PathVariable Long universidadId) {
        return catalogo.listarFacultades(universidadId).stream().map(FacultadResponse::from).toList();
    }

    @GetMapping("/materias")
    public List<MateriaResumenResponse> materias(@RequestParam(required = false) Long universidadId,
                                                 @RequestParam(required = false) Long facultadId,
                                                 @RequestParam(name = "q", required = false) String texto) {
        return catalogo.buscarMaterias(universidadId, facultadId, texto).stream()
                .map(MateriaResumenResponse::from)
                .toList();
    }

    @GetMapping("/materias/{materiaId}")
    public MateriaDetalleResponse materia(@PathVariable Long materiaId) {
        return MateriaDetalleResponse.from(catalogo.obtenerDetalleMateria(materiaId));
    }
}
