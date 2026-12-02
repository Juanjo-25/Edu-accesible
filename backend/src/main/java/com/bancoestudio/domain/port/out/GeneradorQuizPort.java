package com.bancoestudio.domain.port.out;

import com.bancoestudio.domain.model.ContextoQuiz;
import com.bancoestudio.domain.model.PreguntaQuiz;

import java.util.List;

/**
 * Puerto de salida hacia el Agente de IA que genera preguntas de opción múltiple.
 */
public interface GeneradorQuizPort {

    List<PreguntaQuiz> generarPreguntas(ContextoQuiz contexto);

    /** Identificador del proveedor/modelo (p. ej. "gemini:gemini-2.5-flash"). */
    String proveedor();
}
