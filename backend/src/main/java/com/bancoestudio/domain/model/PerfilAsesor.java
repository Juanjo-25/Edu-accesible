package com.bancoestudio.domain.model;

import com.bancoestudio.domain.exception.ReglaNegocioException;

import java.time.Instant;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Perfil público de tutoría de un ASESOR verificado.
 */
public class PerfilAsesor {

    private final Long usuarioId;
    private String descripcion;
    private Tarifa tarifa;
    private Contacto contacto;
    private Set<Long> materiaIds;
    private boolean activo;
    private final Instant creadoEn;
    private Instant actualizadoEn;

    public PerfilAsesor(Long usuarioId, String descripcion, Tarifa tarifa, Contacto contacto, Set<Long> materiaIds,
                        boolean activo, Instant creadoEn, Instant actualizadoEn) {
        this.usuarioId = usuarioId;
        this.descripcion = descripcion;
        this.tarifa = tarifa;
        this.contacto = contacto;
        this.materiaIds = materiaIds == null ? new LinkedHashSet<>() : new LinkedHashSet<>(materiaIds);
        this.activo = activo;
        this.creadoEn = creadoEn;
        this.actualizadoEn = actualizadoEn;
    }

    /** Al aprobar la postulación, el perfil se crea con los datos que envió el estudiante. */
    public static PerfilAsesor desdeSolicitud(SolicitudAsesor solicitud) {
        if (solicitud.getEstado() != EstadoSolicitud.APROBADA) {
            throw new ReglaNegocioException("Solo una solicitud aprobada puede generar un perfil de asesor");
        }
        Instant ahora = Instant.now();
        return new PerfilAsesor(solicitud.getUsuarioId(), solicitud.getDescripcion(), solicitud.getTarifa(),
                solicitud.getContacto(), solicitud.getMateriaIds(), true, ahora, ahora);
    }

    public void actualizar(String descripcion, Tarifa tarifa, Contacto contacto, Set<Long> materiaIds, boolean activo) {
        String descripcionValida = Validaciones.textoObligatorio(descripcion, "descripcion", 3000);
        if (descripcionValida.length() < SolicitudAsesor.MINIMO_DESCRIPCION) {
            throw new ReglaNegocioException("La descripción debe tener al menos "
                    + SolicitudAsesor.MINIMO_DESCRIPCION + " caracteres");
        }
        SolicitudAsesor.validarMaterias(materiaIds);
        this.descripcion = descripcionValida;
        this.tarifa = Validaciones.obligatorio(tarifa, "tarifa");
        this.contacto = Validaciones.obligatorio(contacto, "contacto");
        this.materiaIds = new LinkedHashSet<>(materiaIds);
        this.activo = activo;
        this.actualizadoEn = Instant.now();
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public Tarifa getTarifa() {
        return tarifa;
    }

    public Contacto getContacto() {
        return contacto;
    }

    public Set<Long> getMateriaIds() {
        return Collections.unmodifiableSet(materiaIds);
    }

    public boolean isActivo() {
        return activo;
    }

    public Instant getCreadoEn() {
        return creadoEn;
    }

    public Instant getActualizadoEn() {
        return actualizadoEn;
    }
}
