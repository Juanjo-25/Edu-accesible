package com.bancoestudio.domain.model;

/**
 * Archivo recibido desde un adaptador de entrada (multipart), sin acoplarse a Spring.
 */
public record ArchivoEntrante(
        String nombreOriginal,
        String contentType,
        byte[] contenido
) {

    public long tamanoBytes() {
        return contenido == null ? 0 : contenido.length;
    }

    /** Nombre seguro para rutas de almacenamiento: solo [a-zA-Z0-9._-]. */
    public String nombreSeguro(FormatoArchivo formato) {
        String base = nombreOriginal == null ? "archivo" : nombreOriginal;
        int punto = base.lastIndexOf('.');
        if (punto > 0) {
            base = base.substring(0, punto);
        }
        String normalizado = java.text.Normalizer.normalize(base, java.text.Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .replaceAll("[^A-Za-z0-9._-]+", "-")
                .replaceAll("-{2,}", "-")
                .replaceAll("(^[-.]+)|([-.]+$)", "")
                .toLowerCase(java.util.Locale.ROOT);
        if (normalizado.isBlank()) {
            normalizado = "archivo";
        }
        if (normalizado.length() > 80) {
            normalizado = normalizado.substring(0, 80);
        }
        return normalizado + formato.extension();
    }
}
