package com.bancoestudio.domain.model;

import com.bancoestudio.domain.exception.ReglaNegocioException;

import java.time.Instant;

/**
 * Objeto de valor: hoja de vida (PDF) que el asesor publica para que los estudiantes conozcan su formación.
 */
public record CvAsesor(String storagePath, String nombreArchivo, long tamanoBytes, Instant actualizadoEn) {

    public static final long TAMANO_MAXIMO_BYTES = 5L * 1024 * 1024;

    public CvAsesor {
        Validaciones.textoObligatorio(storagePath, "storagePath", 500);
        Validaciones.textoObligatorio(nombreArchivo, "nombreArchivo", 255);
        Validaciones.obligatorio(actualizadoEn, "actualizadoEn");
    }

    /** Solo PDF de máximo 5 MB, verificando la firma real del archivo y no solo su Content-Type. */
    public static FormatoArchivo validarArchivo(ArchivoEntrante archivo) {
        if (archivo == null || archivo.tamanoBytes() == 0) {
            throw new ReglaNegocioException("Adjunta tu hoja de vida en PDF");
        }
        if (archivo.tamanoBytes() > TAMANO_MAXIMO_BYTES) {
            throw new ReglaNegocioException("La hoja de vida supera el tamaño máximo de "
                    + (TAMANO_MAXIMO_BYTES / (1024 * 1024)) + " MB");
        }
        FormatoArchivo formato = FormatoArchivo.desdeContentType(archivo.contentType())
                .filter(FormatoArchivo::esPdf)
                .orElseThrow(() -> new ReglaNegocioException("La hoja de vida debe ser un archivo PDF"));
        if (!formato.coincideFirma(archivo.contenido())) {
            throw new ReglaNegocioException("El contenido del archivo no corresponde a un PDF válido");
        }
        return formato;
    }
}
