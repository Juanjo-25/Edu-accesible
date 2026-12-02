package com.bancoestudio.domain.model;

import com.bancoestudio.domain.exception.ReglaNegocioException;

import java.time.Instant;
import java.util.Objects;

/**
 * Material académico aportado por un usuario. Entra como PENDIENTE y solo un moderador
 * (SUB_ADMIN o ADMIN_JEFE) puede aprobarlo o rechazarlo. Solo el contenido APROBADO es
 * público y legible por el Agente de IA.
 */
public class Material {

    private final Long id;
    private final Long materiaId;
    private final Long autorId;
    private final Long docenteId;
    private final String titulo;
    private final String descripcion;
    private final TipoMaterial tipo;
    private EstadoMaterial estado;
    private final String storagePath;
    private final String nombreArchivo;
    private final String contentType;
    private final long tamanoBytes;
    private final boolean tieneTexto;
    private String motivoRechazo;
    private Long moderadorId;
    private Instant moderadoEn;
    private final Instant creadoEn;

    public Material(Long id, Long materiaId, Long autorId, Long docenteId, String titulo, String descripcion,
                    TipoMaterial tipo, EstadoMaterial estado, String storagePath, String nombreArchivo,
                    String contentType, long tamanoBytes, boolean tieneTexto, String motivoRechazo, Long moderadorId,
                    Instant moderadoEn, Instant creadoEn) {
        this.id = id;
        this.materiaId = materiaId;
        this.autorId = autorId;
        this.docenteId = docenteId;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.tipo = tipo;
        this.estado = estado;
        this.storagePath = storagePath;
        this.nombreArchivo = nombreArchivo;
        this.contentType = contentType;
        this.tamanoBytes = tamanoBytes;
        this.tieneTexto = tieneTexto;
        this.motivoRechazo = motivoRechazo;
        this.moderadorId = moderadorId;
        this.moderadoEn = moderadoEn;
        this.creadoEn = creadoEn;
    }

    /** Todo aporte nuevo debe indicar el docente que dictó el material. */
    public static Material nuevoAporte(Long materiaId, Long autorId, Long docenteId, String titulo, String descripcion,
                                       TipoMaterial tipo, String storagePath, String nombreArchivo,
                                       FormatoArchivo formato, long tamanoBytes, boolean tieneTexto) {
        if (docenteId == null) {
            throw new ReglaNegocioException("Indica el docente que dictó este material");
        }
        return new Material(
                null,
                Validaciones.obligatorio(materiaId, "materiaId"),
                Validaciones.obligatorio(autorId, "autorId"),
                docenteId,
                Validaciones.textoObligatorio(titulo, "titulo", 200),
                Validaciones.textoOpcional(descripcion, "descripcion", 2000),
                Validaciones.obligatorio(tipo, "tipo"),
                EstadoMaterial.PENDIENTE,
                Validaciones.textoObligatorio(storagePath, "storagePath", 500),
                Validaciones.textoObligatorio(nombreArchivo, "nombreArchivo", 255),
                formato.contentType(),
                tamanoBytes,
                tieneTexto,
                null,
                null,
                null,
                Instant.now());
    }

    /**
     * Valida el archivo antes de subirlo: formato admitido, firma real, tamaño y
     * coherencia con el tipo de material.
     */
    public static FormatoArchivo validarArchivo(TipoMaterial tipo, ArchivoEntrante archivo, long tamanoMaximoBytes) {
        Validaciones.obligatorio(tipo, "tipo");
        if (archivo == null || archivo.tamanoBytes() == 0) {
            throw new ReglaNegocioException("Debes adjuntar un archivo");
        }
        if (archivo.tamanoBytes() > tamanoMaximoBytes) {
            throw new ReglaNegocioException("El archivo supera el tamaño máximo de "
                    + (tamanoMaximoBytes / (1024 * 1024)) + " MB");
        }
        FormatoArchivo formato = FormatoArchivo.desdeContentType(archivo.contentType())
                .orElseThrow(() -> new ReglaNegocioException("Formato no permitido. Usa PDF (o PNG/JPG/WEBP para fórmulas)"));
        if (formato.esImagen() && !tipo.admiteImagenes()) {
            throw new ReglaNegocioException("Los materiales de tipo " + tipo.etiqueta() + " deben subirse en PDF");
        }
        if (!formato.coincideFirma(archivo.contenido())) {
            throw new ReglaNegocioException("El contenido del archivo no corresponde a un " + formato.name() + " válido");
        }
        return formato;
    }

    public void aprobar(Long moderadorId) {
        verificarPendiente();
        this.estado = EstadoMaterial.APROBADO;
        this.motivoRechazo = null;
        this.moderadorId = Validaciones.obligatorio(moderadorId, "moderadorId");
        this.moderadoEn = Instant.now();
    }

    public void rechazar(Long moderadorId, String motivo) {
        verificarPendiente();
        this.estado = EstadoMaterial.RECHAZADO;
        this.motivoRechazo = Validaciones.textoOpcional(motivo, "motivo", 500);
        this.moderadorId = Validaciones.obligatorio(moderadorId, "moderadorId");
        this.moderadoEn = Instant.now();
    }

    private void verificarPendiente() {
        if (estado != EstadoMaterial.PENDIENTE) {
            throw new ReglaNegocioException("El material ya fue moderado (estado actual: " + estado + ")");
        }
    }

    public boolean estaAprobado() {
        return estado == EstadoMaterial.APROBADO;
    }

    /** Aprobado: cualquiera autenticado. Pendiente/Rechazado: solo su autor o un moderador. */
    public boolean esVisiblePara(Long usuarioId, Rol rol) {
        return estaAprobado()
                || Objects.equals(autorId, usuarioId)
                || (rol != null && rol.puedeModerarContenido());
    }

    public Long getId() {
        return id;
    }

    public Long getMateriaId() {
        return materiaId;
    }

    public Long getAutorId() {
        return autorId;
    }

    /** Puede ser null en materiales anteriores a la separación por docentes. */
    public Long getDocenteId() {
        return docenteId;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public TipoMaterial getTipo() {
        return tipo;
    }

    public EstadoMaterial getEstado() {
        return estado;
    }

    public String getStoragePath() {
        return storagePath;
    }

    public String getNombreArchivo() {
        return nombreArchivo;
    }

    public String getContentType() {
        return contentType;
    }

    public long getTamanoBytes() {
        return tamanoBytes;
    }

    public boolean isTieneTexto() {
        return tieneTexto;
    }

    public String getMotivoRechazo() {
        return motivoRechazo;
    }

    public Long getModeradorId() {
        return moderadorId;
    }

    public Instant getModeradoEn() {
        return moderadoEn;
    }

    public Instant getCreadoEn() {
        return creadoEn;
    }
}
