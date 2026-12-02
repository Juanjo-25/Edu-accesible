package com.bancoestudio.infrastructure.web.controller;

import com.bancoestudio.domain.port.in.QuizUseCase;
import com.bancoestudio.domain.port.in.QuizUseCase.GenerarQuizCommand;
import com.bancoestudio.infrastructure.web.dto.QuizDto.GenerarQuizRequest;
import com.bancoestudio.infrastructure.web.dto.QuizDto.QuizResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class QuizController {

    private final QuizUseCase quiz;

    public QuizController(QuizUseCase quiz) {
        this.quiz = quiz;
    }

    /** Genera un cuestionario con el Agente de IA a partir de los materiales APROBADOS de la materia. */
    @PostMapping("/api/materias/{materiaId}/quiz")
    public QuizResponse generar(@PathVariable Long materiaId, @Valid @RequestBody GenerarQuizRequest request) {
        return QuizResponse.from(quiz.generarQuiz(
                new GenerarQuizCommand(materiaId, request.cantidadPreguntas(), request.dificultad(),
                        request.docenteId())));
    }
}
