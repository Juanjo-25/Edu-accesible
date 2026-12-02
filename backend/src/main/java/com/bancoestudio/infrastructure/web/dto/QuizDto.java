package com.bancoestudio.infrastructure.web.dto;

import com.bancoestudio.domain.model.Dificultad;
import com.bancoestudio.domain.model.PreguntaQuiz;
import com.bancoestudio.domain.model.Quiz;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.List;
import java.util.stream.IntStream;

public final class QuizDto {

    private QuizDto() {
    }

    public record GenerarQuizRequest(
            @NotNull(message = "Indica la cantidad de preguntas")
            @Min(value = Quiz.MIN_PREGUNTAS, message = "Mínimo " + Quiz.MIN_PREGUNTAS + " preguntas")
            @Max(value = Quiz.MAX_PREGUNTAS, message = "Máximo " + Quiz.MAX_PREGUNTAS + " preguntas")
            Integer cantidadPreguntas,
            Dificultad dificultad,
            Long docenteId
    ) {
    }

    public record PreguntaResponse(int numero, String enunciado, List<String> opciones, int indiceCorrecto,
                                   String explicacion) {
    }

    public record QuizResponse(
            Long materiaId,
            String materiaNombre,
            Dificultad dificultad,
            String proveedor,
            int totalPreguntas,
            List<PreguntaResponse> preguntas,
            List<Long> materialesFuente,
            Instant generadoEn
    ) {
        public static QuizResponse from(Quiz q) {
            List<PreguntaQuiz> lista = q.preguntas();
            List<PreguntaResponse> preguntas = IntStream.range(0, lista.size())
                    .mapToObj(i -> new PreguntaResponse(i + 1, lista.get(i).enunciado(), lista.get(i).opciones(),
                            lista.get(i).indiceCorrecto(), lista.get(i).explicacion()))
                    .toList();
            return new QuizResponse(q.materiaId(), q.materiaNombre(), q.dificultad(), q.proveedor(), preguntas.size(),
                    preguntas, q.materialesFuente(), q.generadoEn());
        }
    }
}
