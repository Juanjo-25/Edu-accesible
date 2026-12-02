package com.bancoestudio.domain.model;

/**
 * Texto extraído (PDFBox) de un material APROBADO; es la fuente del Agente de IA.
 */
public record TextoMaterial(
        Long materialId,
        String titulo,
        String contenido
) {
}
