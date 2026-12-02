package com.bancoestudio.domain.model;

import com.bancoestudio.domain.exception.ReglaNegocioException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;
import java.util.stream.IntStream;

/**
 * Pregunta de opción múltiple con una única respuesta correcta.
 */
public record PreguntaQuiz(
        String enunciado,
        List<String> opciones,
        int indiceCorrecto,
        String explicacion
) {

    public static final int MIN_OPCIONES = 2;
    public static final int MAX_OPCIONES = 6;

    public PreguntaQuiz {
        if (enunciado == null || enunciado.isBlank()) {
            throw new ReglaNegocioException("La pregunta no tiene enunciado");
        }
        if (opciones == null || opciones.size() < MIN_OPCIONES || opciones.size() > MAX_OPCIONES) {
            throw new ReglaNegocioException("La pregunta debe tener entre " + MIN_OPCIONES + " y " + MAX_OPCIONES + " opciones");
        }
        Set<String> unicas = new HashSet<>();
        for (String opcion : opciones) {
            if (opcion == null || opcion.isBlank()) {
                throw new ReglaNegocioException("La pregunta tiene opciones vacías");
            }
            if (!unicas.add(opcion.trim().toLowerCase(Locale.ROOT))) {
                throw new ReglaNegocioException("La pregunta tiene opciones repetidas");
            }
        }
        if (indiceCorrecto < 0 || indiceCorrecto >= opciones.size()) {
            throw new ReglaNegocioException("El índice de la respuesta correcta está fuera de rango");
        }
        enunciado = enunciado.trim();
        opciones = opciones.stream().map(String::trim).toList();
        explicacion = explicacion == null ? "" : explicacion.trim();
    }

    /** Baraja las opciones conservando cuál es la correcta (evita sesgos del modelo de IA). */
    public PreguntaQuiz conOpcionesBarajadas(Random random) {
        List<Integer> orden = new ArrayList<>(IntStream.range(0, opciones.size()).boxed().toList());
        Collections.shuffle(orden, random);
        List<String> nuevas = orden.stream().map(opciones::get).toList();
        int nuevoIndice = orden.indexOf(indiceCorrecto);
        return new PreguntaQuiz(enunciado, nuevas, nuevoIndice, explicacion);
    }
}
