package com.bancoestudio.infrastructure.web.controller;

import com.bancoestudio.domain.port.in.EstadisticasUseCase;
import com.bancoestudio.infrastructure.web.dto.CatalogoDto.EstadisticasResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class EstadisticasController {

    private final EstadisticasUseCase estadisticas;

    public EstadisticasController(EstadisticasUseCase estadisticas) {
        this.estadisticas = estadisticas;
    }

    /** Métricas en tiempo real para la Home. */
    @GetMapping("/api/estadisticas")
    public EstadisticasResponse obtener() {
        return EstadisticasResponse.from(estadisticas.obtenerEstadisticas());
    }
}
