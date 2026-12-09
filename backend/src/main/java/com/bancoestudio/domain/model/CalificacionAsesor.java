package com.bancoestudio.domain.model;

import com.bancoestudio.domain.exception.ReglaNegocioException;

import java.time.Instant;
import java.util.Objects;

/**
 * Reseña de un estudiante sobre un asesor: de 1 a 5 estrellas y un comentario opcional.
 * Cada estudiante tiene como máximo una por asesor; si vuelve a calificar, se actualiza la existente.
 */
public class CalificacionAsesor {

    public static final int PUNTUACION_MINIMA = 1;
    public static final int PUNTUACION_MAXIMA = 5;
    public static final int MAXIMO_COMENTARIO = 1000;

    private final Long id;
    private final Long asesorId;
    private final Long estudianteId;
    private int puntuacion;
    private String comentario;
    private final Instant creadoEn;
    private Instant actualizadoEn;

    public CalificacionAsesor(Long id, Long asesorId, Long estudianteId, int puntuacion, String comentario,
                              Instant creadoEn, Instant actualizadoEn) {
        this.id = id;
        this.asesorId = asesorId;
        this.estudianteId = estudianteId;
        this.puntuacion = puntuacion;
        this.comentario = comentario;
        this.creadoEn = creadoEn;
        this.actualizadoEn = actualizadoEn;
    }

    public static CalificacionAsesor nueva(Long asesorId, Long estudianteId, Integer puntuacion, String comentario) {
        Validaciones.obligatorio(asesorId, "asesorId");
        Validaciones.obligatorio(estudianteId, "estudianteId");
        if (Objects.equals(asesorId, estudianteId)) {
            throw new ReglaNegocioException("No puedes calificar tu propio perfil de asesor");
        }
        Instant ahora = Instant.now();
        return new CalificacionAsesor(null, asesorId, estudianteId, validarPuntuacion(puntuacion),
                validarComentario(comentario), ahora, ahora);
    }

    public void actualizar(Integer puntuacion, String comentario) {
        this.puntuacion = validarPuntuacion(puntuacion);
        this.comentario = validarComentario(comentario);
        this.actualizadoEn = Instant.now();
    }

    private static int validarPuntuacion(Integer puntuacion) {
        if (puntuacion == null || puntuacion < PUNTUACION_MINIMA || puntuacion > PUNTUACION_MAXIMA) {
            throw new ReglaNegocioException("La calificación debe estar entre " + PUNTUACION_MINIMA + " y "
                    + PUNTUACION_MAXIMA + " estrellas");
        }
        return puntuacion;
    }

    private static String validarComentario(String comentario) {
        return Validaciones.textoOpcional(comentario, "comentario", MAXIMO_COMENTARIO);
    }

    public Long getId() {
        return id;
    }

    public Long getAsesorId() {
        return asesorId;
    }

    public Long getEstudianteId() {
        return estudianteId;
    }

    public int getPuntuacion() {
        return puntuacion;
    }

    public String getComentario() {
        return comentario;
    }

    public Instant getCreadoEn() {
        return creadoEn;
    }

    public Instant getActualizadoEn() {
        return actualizadoEn;
    }
}
