package com.bancoestudio.infrastructure.ai;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ReparadorLatexTest {

    @Test
    void duplicaLasBarrasQueNoSonEscapesJsonValidos() {
        assertThat(ReparadorLatex.escaparBarrasInvalidas("{\"a\":\"\\(\\alpha\\)\"}"))
                .isEqualTo("{\"a\":\"\\\\(\\\\alpha\\\\)\"}");
    }

    @Test
    void respetaLosEscapesJsonValidos() {
        String json = "{\"a\":\"comillas \\\" barra \\\\ acento \\u00e9 \\frac\"}";
        assertThat(ReparadorLatex.escaparBarrasInvalidas(json)).isEqualTo(json);
    }

    @Test
    void escapaUnicodeIncompletoComoUnderline() {
        assertThat(ReparadorLatex.escaparBarrasInvalidas("\"\\underline{x}\""))
                .isEqualTo("\"\\\\underline{x}\"");
    }

    @Test
    void reconstruyeComandosConvertidosEnCaracteresDeControl() {
        String roto = "\\(\f" + "rac{1}{2} \t" + "imes \b" + "eta + \r" + "ho\\)";
        assertThat(ReparadorLatex.repararTexto(roto)).isEqualTo("\\(\\frac{1}{2} \\times \\beta + \\rho\\)");
    }

    @Test
    void reconstruyeSaltosDeLineaSoloDentroDeFormulas() {
        String roto = "Primera línea\nSegunda: \\(a \neq b\\) y \\[\nabla f\\]";
        assertThat(ReparadorLatex.repararTexto(roto))
                .isEqualTo("Primera línea\nSegunda: \\(a \\neq b\\) y \\[\\nabla f\\]");
    }

    @Test
    void dejaTabulacionesYRetornosQueNoPrecedenUnaLetra() {
        assertThat(ReparadorLatex.repararTexto("a\t1\r\nb")).isEqualTo("a\t1\r\nb");
    }

    @Test
    void textoNuloSigueNulo() {
        assertThat(ReparadorLatex.repararTexto(null)).isNull();
    }
}
