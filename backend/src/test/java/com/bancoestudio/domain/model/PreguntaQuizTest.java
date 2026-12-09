package com.bancoestudio.domain.model;

import com.bancoestudio.domain.exception.ReglaNegocioException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PreguntaQuizTest {

    @Test
    void distingueMayusculasDentroDeLasFormulas() {
        assertThatCode(() -> pregunta("\\(\\Delta x\\)", "\\(\\delta x\\)", "\\(X\\)", "\\(x\\)"))
                .doesNotThrowAnyException();
    }

    @Test
    void sigueRechazandoProsaRepetidaConOtrasMayusculas() {
        assertThatThrownBy(() -> pregunta("Verdadero", "verdadero", "Falso", "Depende"))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("repetidas");
    }

    @Test
    void rechazaFormulasIgualesConEspaciosDeMas() {
        assertThatThrownBy(() -> pregunta("Vale \\(x  + 1\\)", "Vale  \\(x + 1\\)", "\\(2\\)", "\\(3\\)"))
                .isInstanceOf(ReglaNegocioException.class);
    }

    private static PreguntaQuiz pregunta(String... opciones) {
        return new PreguntaQuiz("¿Cuál?", List.of(opciones), 0, "Porque sí.");
    }
}
