package com.bancoestudio.infrastructure.pdf;

import com.bancoestudio.domain.exception.ReglaNegocioException;
import com.bancoestudio.domain.port.out.ExtractorTextoPort;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.encryption.InvalidPasswordException;
import org.apache.pdfbox.text.PDFTextStripper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Optional;

/**
 * Adaptador de salida que extrae el texto interno de los PDFs con Apache PDFBox 3.
 * PDFs escaneados (solo imagen) no tienen texto: se guardan igual, pero no alimentan al Agente de IA.
 */
@Component
public class PdfBoxTextExtractorAdapter implements ExtractorTextoPort {

    private static final Logger log = LoggerFactory.getLogger(PdfBoxTextExtractorAdapter.class);
    private static final int MAXIMO_PAGINAS = 300;
    private static final int MINIMO_CARACTERES_UTILES = 50;

    @Override
    public Optional<String> extraerTexto(byte[] contenido, String contentType) {
        if (!"application/pdf".equalsIgnoreCase(contentType)) {
            return Optional.empty();
        }
        try (PDDocument documento = Loader.loadPDF(contenido)) {
            if (!documento.getCurrentAccessPermission().canExtractContent()) {
                log.info("PDF sin permiso de extracción de contenido; se guarda sin texto");
                return Optional.empty();
            }
            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setSortByPosition(true);
            stripper.setStartPage(1);
            stripper.setEndPage(Math.min(documento.getNumberOfPages(), MAXIMO_PAGINAS));
            String texto = normalizar(stripper.getText(documento));
            if (texto.length() < MINIMO_CARACTERES_UTILES) {
                log.info("PDF sin texto suficiente (posiblemente escaneado): {} caracteres", texto.length());
                return Optional.empty();
            }
            return Optional.of(texto);
        } catch (InvalidPasswordException e) {
            throw new ReglaNegocioException("El PDF está protegido con contraseña. Súbelo sin protección");
        } catch (IOException e) {
            throw new ReglaNegocioException("El archivo no es un PDF válido o está dañado");
        }
    }

    /** Limpia caracteres nulos (PostgreSQL no los admite en TEXT) y espacios redundantes. */
    private static String normalizar(String texto) {
        return texto
                .replace("\u0000", "")
                .replace("\r\n", "\n")
                .replace('\r', '\n')
                .replaceAll("[\\t\\x0B\\f\\u00A0]+", " ")
                .replaceAll(" {2,}", " ")
                .replaceAll("\\n{3,}", "\n\n")
                .trim();
    }
}
