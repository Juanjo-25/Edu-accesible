package com.bancoestudio.domain.port.out;

import java.util.Optional;

/**
 * Puerto de salida para extraer el texto interno de un documento (PDFBox).
 */
public interface ExtractorTextoPort {

    Optional<String> extraerTexto(byte[] contenido, String contentType);
}
