package com.bancoestudio.infrastructure.persistence.entity;

import com.bancoestudio.domain.model.Moneda;
import com.bancoestudio.domain.model.TipoContacto;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "perfiles_asesor")
public class PerfilAsesorEntity {

    /** Comparte la llave primaria con usuarios (relación 1 a 1). */
    @Id
    @Column(name = "usuario_id")
    private Long usuarioId;

    @Column(nullable = false, columnDefinition = "text")
    private String descripcion;

    @Column(name = "tarifa_hora", nullable = false, precision = 12, scale = 2)
    private BigDecimal tarifaHora;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 3)
    private Moneda moneda;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_contacto", nullable = false, length = 20)
    private TipoContacto tipoContacto;

    @Column(nullable = false, length = 300)
    private String contacto;

    @Column(nullable = false)
    private boolean activo;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Column(name = "cv_storage_path", length = 500)
    private String cvStoragePath;

    @Column(name = "cv_nombre_archivo", length = 255)
    private String cvNombreArchivo;

    @Column(name = "cv_tamano_bytes")
    private Long cvTamanoBytes;

    @Column(name = "cv_updated_at")
    private Instant cvUpdatedAt;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "perfil_asesor_materias", joinColumns = @JoinColumn(name = "usuario_id"))
    @Column(name = "materia_id", nullable = false)
    private Set<Long> materiaIds = new LinkedHashSet<>();

    public Long getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(Long usuarioId) {
        this.usuarioId = usuarioId;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public BigDecimal getTarifaHora() {
        return tarifaHora;
    }

    public void setTarifaHora(BigDecimal tarifaHora) {
        this.tarifaHora = tarifaHora;
    }

    public Moneda getMoneda() {
        return moneda;
    }

    public void setMoneda(Moneda moneda) {
        this.moneda = moneda;
    }

    public TipoContacto getTipoContacto() {
        return tipoContacto;
    }

    public void setTipoContacto(TipoContacto tipoContacto) {
        this.tipoContacto = tipoContacto;
    }

    public String getContacto() {
        return contacto;
    }

    public void setContacto(String contacto) {
        this.contacto = contacto;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getCvStoragePath() {
        return cvStoragePath;
    }

    public void setCvStoragePath(String cvStoragePath) {
        this.cvStoragePath = cvStoragePath;
    }

    public String getCvNombreArchivo() {
        return cvNombreArchivo;
    }

    public void setCvNombreArchivo(String cvNombreArchivo) {
        this.cvNombreArchivo = cvNombreArchivo;
    }

    public Long getCvTamanoBytes() {
        return cvTamanoBytes;
    }

    public void setCvTamanoBytes(Long cvTamanoBytes) {
        this.cvTamanoBytes = cvTamanoBytes;
    }

    public Instant getCvUpdatedAt() {
        return cvUpdatedAt;
    }

    public void setCvUpdatedAt(Instant cvUpdatedAt) {
        this.cvUpdatedAt = cvUpdatedAt;
    }

    public Set<Long> getMateriaIds() {
        return materiaIds;
    }

    public void setMateriaIds(Set<Long> materiaIds) {
        this.materiaIds = materiaIds;
    }
}
