package com.bancoestudio.domain.model;

/**
 * Jerarquía estricta de roles de la plataforma (de mayor a menor autoridad):
 * ADMIN_JEFE > SUB_ADMIN > ASESOR > ESTUDIANTE.
 */
public enum Rol {

    ROLE_ESTUDIANTE(1, "Estudiante"),
    ROLE_ASESOR(2, "Asesor"),
    ROLE_SUB_ADMIN(3, "Sub-Administrador"),
    ROLE_ADMIN_JEFE(4, "Administrador Jefe");

    private final int nivel;
    private final String etiqueta;

    Rol(int nivel, String etiqueta) {
        this.nivel = nivel;
        this.etiqueta = etiqueta;
    }

    public int nivel() {
        return nivel;
    }

    public String etiqueta() {
        return etiqueta;
    }

    /** Nombre sin el prefijo ROLE_ (ej. "ADMIN_JEFE"), útil para hasRole(...) en Spring Security. */
    public String sinPrefijo() {
        return name().substring("ROLE_".length());
    }

    public boolean esAlMenos(Rol otro) {
        return this.nivel >= otro.nivel;
    }

    public boolean puedeModerarContenido() {
        return this == ROLE_SUB_ADMIN || this == ROLE_ADMIN_JEFE;
    }

    public boolean esAdminJefe() {
        return this == ROLE_ADMIN_JEFE;
    }
}
