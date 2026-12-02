package com.bancoestudio.application.service;

import com.bancoestudio.domain.exception.RecursoNoEncontradoException;
import com.bancoestudio.domain.exception.ReglaNegocioException;
import com.bancoestudio.domain.exception.ServicioExternoException;
import com.bancoestudio.domain.model.ContextoQuiz;
import com.bancoestudio.domain.model.Dificultad;
import com.bancoestudio.domain.model.Materia;
import com.bancoestudio.domain.model.PreguntaQuiz;
import com.bancoestudio.domain.model.Quiz;
import com.bancoestudio.domain.model.TextoMaterial;
import com.bancoestudio.domain.port.in.QuizUseCase;
import com.bancoestudio.domain.port.out.GeneradorQuizPort;
import com.bancoestudio.domain.port.out.MateriaRepositoryPort;
import com.bancoestudio.domain.port.out.MaterialRepositoryPort;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.List;
import java.util.Random;

/**
 * Orquesta el Agente de IA: reúne el texto de los materiales APROBADOS de la materia,
 * lo acota al presupuesto de contexto y pide preguntas de opción múltiple.
 * Sin @Transactional: la llamada al modelo puede tardar y no debe retener conexiones.
 */
public class QuizService implements QuizUseCase {

    private static final int MAXIMO_MATERIALES_FUENTE = 8;

    private final MateriaRepositoryPort materias;
    private final MaterialRepositoryPort materiales;
    private final GeneradorQuizPort generador;
    private final int maximoCaracteresContexto;
    private final Random random = new SecureRandom();

    public QuizService(MateriaRepositoryPort materias, MaterialRepositoryPort materiales,
                       GeneradorQuizPort generador, int maximoCaracteresContexto) {
        this.materias = materias;
        this.materiales = materiales;
        this.generador = generador;
        this.maximoCaracteresContexto = maximoCaracteresContexto;
    }

    @Override
    public Quiz generarQuiz(GenerarQuizCommand command) {
        Quiz.validarCantidad(command.cantidadPreguntas());
        Dificultad dificultad = command.dificultad() == null ? Dificultad.MEDIA : command.dificultad();
        Materia materia = materias.buscarPorId(command.materiaId())
                .orElseThrow(() -> RecursoNoEncontradoException.de("Materia", command.materiaId()));

        List<TextoMaterial> textos = materiales.obtenerTextosAprobados(materia.id(), command.docenteId(),
                MAXIMO_MATERIALES_FUENTE);
        if (textos.isEmpty()) {
            throw new ReglaNegocioException(command.docenteId() == null
                    ? "La materia aún no tiene materiales publicados con texto legible. "
                    + "Sube un PDF y espera a que un moderador lo apruebe para generar el quiz."
                    : "Este docente aún no tiene materiales publicados con texto legible en la materia. "
                    + "Elige \"Todos los docentes\" o sube un PDF de este docente.");
        }

        String contexto = construirContexto(textos);
        List<PreguntaQuiz> generadas = generador.generarPreguntas(
                new ContextoQuiz(materia.nombre(), contexto, command.cantidadPreguntas(), dificultad));
        if (generadas == null || generadas.isEmpty()) {
            throw new ServicioExternoException("El Agente de IA no devolvió preguntas válidas. Intenta de nuevo.");
        }

        List<PreguntaQuiz> preguntas = generadas.stream()
                .limit(command.cantidadPreguntas())
                .map(p -> p.conOpcionesBarajadas(random))
                .toList();

        return new Quiz(materia.id(), materia.nombre(), dificultad, generador.proveedor(), preguntas,
                textos.stream().map(TextoMaterial::materialId).toList(), Instant.now());
    }

    /** Reparte el presupuesto de caracteres de forma equitativa entre los materiales. */
    private String construirContexto(List<TextoMaterial> textos) {
        int presupuestoPorMaterial = Math.max(1000, maximoCaracteresContexto / textos.size());
        StringBuilder contexto = new StringBuilder();
        for (TextoMaterial texto : textos) {
            String contenido = texto.contenido();
            if (contenido.length() > presupuestoPorMaterial) {
                contenido = contenido.substring(0, presupuestoPorMaterial);
            }
            contexto.append("### Material: ").append(texto.titulo()).append('\n')
                    .append(contenido).append("\n\n");
            if (contexto.length() >= maximoCaracteresContexto) {
                break;
            }
        }
        return contexto.length() > maximoCaracteresContexto
                ? contexto.substring(0, maximoCaracteresContexto)
                : contexto.toString();
    }
}
