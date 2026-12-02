package com.bancoestudio.domain.model;

import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;

/**
 * Formatos de archivo admitidos. Además del Content-Type se verifica la "firma mágica"
 * de los primeros bytes para evitar archivos disfrazados.
 */
public enum FormatoArchivo {

    PDF("application/pdf", ".pdf"),
    PNG("image/png", ".png"),
    JPEG("image/jpeg", ".jpg"),
    WEBP("image/webp", ".webp");

    private final String contentType;
    private final String extension;

    FormatoArchivo(String contentType, String extension) {
        this.contentType = contentType;
        this.extension = extension;
    }

    public String contentType() {
        return contentType;
    }

    public String extension() {
        return extension;
    }

    public boolean esPdf() {
        return this == PDF;
    }

    public boolean esImagen() {
        return this != PDF;
    }

    public static Optional<FormatoArchivo> desdeContentType(String contentType) {
        if (contentType == null) {
            return Optional.empty();
        }
        String normalizado = contentType.toLowerCase(Locale.ROOT).split(";")[0].trim();
        if ("image/jpg".equals(normalizado)) {
            normalizado = "image/jpeg";
        }
        String buscado = normalizado;
        return Arrays.stream(values()).filter(f -> f.contentType.equals(buscado)).findFirst();
    }

    public boolean coincideFirma(byte[] contenido) {
        if (contenido == null || contenido.length < 12) {
            return false;
        }
        return switch (this) {
            case PDF -> contenido[0] == '%' && contenido[1] == 'P' && contenido[2] == 'D' && contenido[3] == 'F';
            case PNG -> (contenido[0] & 0xFF) == 0x89 && contenido[1] == 'P' && contenido[2] == 'N' && contenido[3] == 'G';
            case JPEG -> (contenido[0] & 0xFF) == 0xFF && (contenido[1] & 0xFF) == 0xD8 && (contenido[2] & 0xFF) == 0xFF;
            case WEBP -> contenido[0] == 'R' && contenido[1] == 'I' && contenido[2] == 'F' && contenido[3] == 'F'
                    && contenido[8] == 'W' && contenido[9] == 'E' && contenido[10] == 'B' && contenido[11] == 'P';
        };
    }
}
