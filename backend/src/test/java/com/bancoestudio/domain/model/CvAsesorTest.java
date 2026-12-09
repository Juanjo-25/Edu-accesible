package com.bancoestudio.domain.model;

import com.bancoestudio.domain.exception.ReglaNegocioException;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CvAsesorTest {

    static final byte[] PDF = "%PDF-1.7 hoja de vida".getBytes(StandardCharsets.US_ASCII);

    @Test
    void aceptaUnPdfReal() {
        assertThat(CvAsesor.validarArchivo(new ArchivoEntrante("Mi CV.pdf", "application/pdf", PDF)))
                .isEqualTo(FormatoArchivo.PDF);
    }

    @Test
    void rechazaImagenesAunqueSeanFormatosAdmitidosParaMateriales() {
        byte[] png = new byte[]{(byte) 0x89, 'P', 'N', 'G', 0, 0, 0, 0, 0, 0, 0, 0};
        assertThatThrownBy(() -> CvAsesor.validarArchivo(new ArchivoEntrante("cv.png", "image/png", png)))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("PDF");
    }

    @Test
    void rechazaArchivosDisfrazadosDePdf() {
        byte[] falso = "no soy un pdf de verdad".getBytes(StandardCharsets.US_ASCII);
        assertThatThrownBy(() -> CvAsesor.validarArchivo(new ArchivoEntrante("cv.pdf", "application/pdf", falso)))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("no corresponde");
    }

    @Test
    void rechazaArchivosVaciosOMayoresDeCincoMegas() {
        assertThatThrownBy(() -> CvAsesor.validarArchivo(new ArchivoEntrante("cv.pdf", "application/pdf", new byte[0])))
                .isInstanceOf(ReglaNegocioException.class);
        byte[] grande = Arrays.copyOf(PDF, (int) CvAsesor.TAMANO_MAXIMO_BYTES + 1);
        assertThatThrownBy(() -> CvAsesor.validarArchivo(new ArchivoEntrante("cv.pdf", "application/pdf", grande)))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("5 MB");
    }

    @Test
    void reemplazarDevuelveElCvAnteriorSinTocarLaFechaDelPerfil() {
        Instant fechaPerfil = Instant.parse("2026-01-01T00:00:00Z");
        CvAsesor primero = new CvAsesor("asesores/1/cv/a.pdf", "a.pdf", 10, Instant.now());
        PerfilAsesor perfil = new PerfilAsesor(1L, "d".repeat(40), new Tarifa(java.math.BigDecimal.TEN, Moneda.COP),
                new Contacto(TipoContacto.EMAIL, "a@b.co"), java.util.Set.of(1L), true, fechaPerfil, fechaPerfil,
                primero);

        CvAsesor segundo = new CvAsesor("asesores/1/cv/b.pdf", "b.pdf", 20, Instant.now());
        assertThat(perfil.reemplazarCv(segundo)).contains(primero);
        assertThat(perfil.getCv()).contains(segundo);
        assertThat(perfil.getActualizadoEn()).isEqualTo(fechaPerfil);

        assertThat(perfil.quitarCv()).contains(segundo);
        assertThat(perfil.getCv()).isEmpty();
        assertThat(perfil.quitarCv()).isEmpty();
    }
}
