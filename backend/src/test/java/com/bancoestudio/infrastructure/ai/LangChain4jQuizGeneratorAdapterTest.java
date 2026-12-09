package com.bancoestudio.infrastructure.ai;

import com.bancoestudio.domain.model.ContextoQuiz;
import com.bancoestudio.domain.model.Dificultad;
import com.bancoestudio.domain.model.PreguntaQuiz;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.model.chat.Capability;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.request.ChatRequest;
import dev.langchain4j.model.chat.response.ChatResponse;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class LangChain4jQuizGeneratorAdapterTest {

    private static final ContextoQuiz CONTEXTO = new ContextoQuiz("Cálculo", "material", 1, Dificultad.MEDIA);

    @Test
    void reparaLatexMalEscapadoPorElModelo() {
        // Barras simples donde el JSON exige dobles: \f, \t, \b, \r y \n son escapes válidos
        // y el parser los convertiría en caracteres de control sin avisar.
        String json = """
                {"preguntas":[{
                  "enunciado":"¿Cuánto vale \\\\(\\frac{1}{2} \\times 4\\\\)?",
                  "opciones":["\\\\(2\\\\)","\\\\(\\beta\\\\)","\\\\(\\rho\\\\)","\\\\(a \\neq b\\\\)"],
                  "indiceCorrecto":0,
                  "explicacion":"Porque \\\\(\\frac{4}{2} = 2\\\\)."
                }]}
                """;

        PreguntaQuiz pregunta = generarCon(json).get(0);

        assertThat(pregunta.enunciado()).isEqualTo("¿Cuánto vale \\(\\frac{1}{2} \\times 4\\)?");
        assertThat(pregunta.opciones()).containsExactly("\\(2\\)", "\\(\\beta\\)", "\\(\\rho\\)", "\\(a \\neq b\\)");
        assertThat(pregunta.explicacion()).isEqualTo("Porque \\(\\frac{4}{2} = 2\\).");
    }

    @Test
    void leeJsonConEscapesInvalidosEnVezDeFallar() {
        String json = """
                {"preguntas":[{
                  "enunciado":"¿Qué representa \\(\\alpha\\)?",
                  "opciones":["Un ángulo","Una masa","Un tiempo","Una carga"],
                  "indiceCorrecto":0,
                  "explicacion":"\\(\\alpha\\) es el ángulo del material."
                }]}
                """;

        PreguntaQuiz pregunta = generarCon(json).get(0);

        assertThat(pregunta.enunciado()).isEqualTo("¿Qué representa \\(\\alpha\\)?");
        assertThat(pregunta.explicacion()).isEqualTo("\\(\\alpha\\) es el ángulo del material.");
    }

    @Test
    void dejaIntactoElLatexBienEscapado() {
        String json = """
                {"preguntas":[{
                  "enunciado":"Si \\\\(f(x) = x^2\\\\), ¿cuánto vale \\\\(f'(3)\\\\)?",
                  "opciones":["\\\\(6\\\\)","\\\\(9\\\\)","\\\\(3\\\\)","\\\\(\\\\frac{3}{2}\\\\)"],
                  "indiceCorrecto":0,
                  "explicacion":"\\\\(f'(x) = 2x\\\\)."
                }]}
                """;

        PreguntaQuiz pregunta = generarCon(json).get(0);

        assertThat(pregunta.enunciado()).isEqualTo("Si \\(f(x) = x^2\\), ¿cuánto vale \\(f'(3)\\)?");
        assertThat(pregunta.opciones()).contains("\\(\\frac{3}{2}\\)");
    }

    private static List<PreguntaQuiz> generarCon(String json) {
        ChatModel modelo = new ChatModel() {
            @Override
            public ChatResponse doChat(ChatRequest request) {
                return ChatResponse.builder().aiMessage(AiMessage.from(json)).build();
            }

            @Override
            public Set<Capability> supportedCapabilities() {
                return Set.of(Capability.RESPONSE_FORMAT_JSON_SCHEMA);
            }
        };
        return new LangChain4jQuizGeneratorAdapter(modelo, new ObjectMapper(), "prueba").generarPreguntas(CONTEXTO);
    }
}
