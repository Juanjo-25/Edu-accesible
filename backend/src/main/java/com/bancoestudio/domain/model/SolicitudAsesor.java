package com.bancoestudio.domain.model;

import com.bancoestudio.domain.exception.ReglaNegocioException;

import java.time.Instant;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Postulación de un ESTUDIANTE para convertirse en ASESOR. La revisa el ADMIN_JEFE.
 */
public class SolicitudAsesor {

    public static final int MINIMO_DESCRIPCION = 30;
    public static final int MAXIMO_MATERIAS = 10;

    private final Long id;
    private final Long usuarioId;
    private final String descripcion;
    private final Tarifa tarifa;
    private final Contacto contacto;
    private final Set<Long> materiaIds;
    private EstadoSolicitud estado;
    private String motivoRechazo;
    private Long revisadoPor;
    private Instant revisadoEn;
    private final Instant creadoEn;

    public SolicitudAsesor(Long id, Long usuarioId, String descripcion, Tarifa tarifa, Contacto contacto,
                           Set<Long> materiaIds, EstadoSolicitud estado, String motivoRechazo,
                           Long revisadoPor, Instant revisadoEn, Instant creadoEn) {
        this.id = id;
        this.usuarioId = usuarioId;
        this.descripcion = descripcion;
        this.tarifa = tarifa;
        this.contacto = contacto;
        this.materiaIds = materiaIds == null ? new LinkedHashSet<>() : new LinkedHashSet<>(materiaIds);
        this.estado = estado;
        this.motivoRechazo = motivoRechazo;
        this.revisadoPor = revisadoPor;
        this.revisadoEn = revisadoEn;
        this.creadoEn = creadoEn;
    }

    public static SolicitudAsesor nueva(Long usuarioId, String descripcion, Tarifa tarifa, Contacto contacto,
                                        Set<Long> materiaIds) {
        String descripcionValida = Validaciones.textoObligatorio(descripcion, "descripcion", 3000);
        if (descripcionValida.length() < MINIMO_DESCRIPCION) {
            throw new ReglaNegocioException("Describe tu experiencia con al menos " + MINIMO_DESCRIPCION + " caracteres");
        }
        validarMaterias(materiaIds);
        return new SolicitudAsesor(null, Validaciones.obligatorio(usuarioId, "usuarioId"), descripcionValida,
                Validaciones.obligatorio(tarifa, "tarifa"), Validaciones.obligatorio(contacto, "contacto"),
                materiaIds, EstadoSolicitud.PENDIENTE, null, null, null, Instant.now());
    }

    static void validarMaterias(Set<Long> materiaIds) {
        if (materiaIds == null || materiaIds.isEmpty()) {
            throw new ReglaNegocioException("Selecciona al menos una materia");
        }
        if (materiaIds.size() > MAXIMO_MATERIAS) {
            throw new ReglaNegocioException("Puedes seleccionar máximo " + MAXIMO_MATERIAS + " materias");
        }
    }

    public void aprobar(Long adminId) {
        verificarPendiente();
        this.estado = EstadoSolicitud.APROBADA;
        this.revisadoPor = Validaciones.obligatorio(adminId, "adminId");
        this.revisadoEn = Instant.now();
    }

    public void rechazar(Long adminId, String motivo) {
        verificarPendiente();
        this.estado = EstadoSolicitud.RECHAZADA;
        this.motivoRechazo = Validaciones.textoOpcional(motivo, "motivo", 500);
        this.revisadoPor = Validaciones.obligatorio(adminId, "adminId");
        this.revisadoEn = Instant.now();
    }

    private void verificarPendiente() {
        if (estado != EstadoSolicitud.PENDIENTE) {
            throw new ReglaNegocioException("La solicitud ya fue revisada (estado actual: " + estado + ")");
        }
    }

    public Long getId() {
        return id;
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

    public EstadoSolicitud getEstado() {
        return estado;
    }

    public String getMotivoRechazo() {
        return motivoRechazo;
    }

    public Long getRevisadoPor() {
        return revisadoPor;
    }

    public Instant getRevisadoEn() {
        return revisadoEn;
    }

    public Instant getCreadoEn() {
        return creadoEn;
    }
}
