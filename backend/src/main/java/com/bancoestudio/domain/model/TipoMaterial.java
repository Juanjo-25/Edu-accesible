package com.bancoestudio.domain.model;

public enum TipoMaterial {

    TALLERES("Talleres", false),
    EXAMENES("Exámenes", false),
    PARCIALES("Parciales", false),
    LIBROS("Libros", false),
    FORMULAS("Fórmulas", true);

    private final String etiqueta;
    private final boolean admiteImagenes;

    TipoMaterial(String etiqueta, boolean admiteImagenes) {
        this.etiqueta = etiqueta;
        this.admiteImagenes = admiteImagenes;
    }

    public String etiqueta() {
        return etiqueta;
    }

    /** Solo las hojas de FÓRMULAS pueden subirse como imagen; el resto debe ser PDF. */
    public boolean admiteImagenes() {
        return admiteImagenes;
    }
}
