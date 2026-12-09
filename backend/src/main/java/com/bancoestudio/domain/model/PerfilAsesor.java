package com.bancoestudio.domain.model;

import com.bancoestudio.domain.exception.ReglaNegocioException;

import java.time.Instant;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Optional;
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
    private CvAsesor cv;

    public PerfilAsesor(Long usuarioId, String descripcion, Tarifa tarifa, Contacto contacto, Set<Long> materiaIds,
                        boolean activo, Instant creadoEn, Instant actualizadoEn, CvAsesor cv) {
        this.usuarioId = usuarioId;
        this.descripcion = descripcion;
        this.tarifa = tarifa;
        this.contacto = contacto;
        this.materiaIds = materiaIds == null ? new LinkedHashSet<>() : new LinkedHashSet<>(materiaIds);
        this.activo = activo;
        this.creadoEn = creadoEn;
        this.actualizadoEn = actualizadoEn;
        this.cv = cv;
    }

    /** Al aprobar la postulación, el perfil se crea con los datos que envió el estudiante. */
    public static PerfilAsesor desdeSolicitud(SolicitudAsesor solicitud) {
        if (solicitud.getEstado() != EstadoSolicitud.APROBADA) {
            throw new ReglaNegocioException("Solo una solicitud aprobada puede generar un perfil de asesor");
        }
        Instant ahora = Instant.now();
        return new PerfilAsesor(solicitud.getUsuarioId(), solicitud.getDescripcion(), solicitud.getTarifa(),
                solicitud.getContacto(), solicitud.getMateriaIds(), true, ahora, ahora, null);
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

    /**
     * Publica una nueva hoja de vida. No toca actualizadoEn: el CV tiene su propia fecha y así no se
     * reinicia el formulario de tutoría que el asesor pueda tener abierto.
     *
     * @return la hoja de vida anterior (para borrar su archivo) o vacío si no tenía.
     */
    public Optional<CvAsesor> reemplazarCv(CvAsesor nuevo) {
        CvAsesor anterior = this.cv;
        this.cv = Validaciones.obligatorio(nuevo, "cv");
        return Optional.ofNullable(anterior);
    }

    /** @return la hoja de vida retirada o vacío si no tenía. */
    public Optional<CvAsesor> quitarCv() {
        CvAsesor anterior = this.cv;
        this.cv = null;
        return Optional.ofNullable(anterior);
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

    public Optional<CvAsesor> getCv() {
        return Optional.ofNullable(cv);
    }

    /** Visible para los estudiantes: perfil activo de un usuario activo que conserva el rol ASESOR. */
    public boolean esVisiblePara(Usuario duenoDelPerfil) {
        return activo && duenoDelPerfil != null && duenoDelPerfil.getRol() == Rol.ROLE_ASESOR
                && duenoDelPerfil.isActivo();
    }
}
