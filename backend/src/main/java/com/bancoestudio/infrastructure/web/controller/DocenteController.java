package com.bancoestudio.infrastructure.web.controller;

import com.bancoestudio.domain.port.in.DocenteUseCase;
import com.bancoestudio.infrastructure.web.dto.DocenteDto.DocenteResponse;
import com.bancoestudio.infrastructure.web.dto.DocenteDto.DocentesDeMateriaResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Docentes: autocompletado al subir aportes y agrupación de los materiales de una materia.
 */
@RestController
public class DocenteController {

    private final DocenteUseCase docentes;

    public DocenteController(DocenteUseCase docentes) {
        this.docentes = docentes;
    }

    /** Público: autocompletado de docentes de una universidad (máx. 20). */
    @GetMapping("/api/catalogo/universidades/{universidadId}/docentes")
    public List<DocenteResponse> buscar(@PathVariable Long universidadId,
                                        @RequestParam(name = "q", required = false) String texto) {
        return docentes.buscarDocentes(universidadId, texto).stream().map(DocenteResponse::from).toList();
    }

    /** Público: docentes con materiales publicados en la materia y cuántos tiene cada uno. */
    @GetMapping("/api/materias/{materiaId}/docentes")
    public DocentesDeMateriaResponse deMateria(@PathVariable Long materiaId) {
        return DocentesDeMateriaResponse.from(docentes.listarDocentesDeMateria(materiaId));
    }
}
