package com.bancoestudio.domain.port.in;

import com.bancoestudio.domain.model.Dificultad;
import com.bancoestudio.domain.model.Quiz;

public interface QuizUseCase {

    Quiz generarQuiz(GenerarQuizCommand command);

    record GenerarQuizCommand(Long materiaId, int cantidadPreguntas, Dificultad dificultad) {
    }
}
