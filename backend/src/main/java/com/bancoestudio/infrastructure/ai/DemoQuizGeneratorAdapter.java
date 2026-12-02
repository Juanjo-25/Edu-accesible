package com.bancoestudio.infrastructure.ai;

import com.bancoestudio.domain.model.ContextoQuiz;
import com.bancoestudio.domain.model.PreguntaQuiz;
import com.bancoestudio.domain.port.out.GeneradorQuizPort;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Generador sin IA para desarrollo y pruebas (AI_PROVIDER=demo): crea preguntas de "completar el enunciado"
 * a partir de frases reales del material aprobado. Permite probar todo el flujo sin API keys.
 */
public class DemoQuizGeneratorAdapter implements GeneradorQuizPort {

    private static final Pattern PALABRA = Pattern.compile("\\p{L}{5,}");
    private static final Set<String> VACIAS = Set.of(
            "sobre", "entre", "desde", "hasta", "donde", "cuando", "porque", "aunque", "tiene", "tienen", "puede",
            "pueden", "debe", "deben", "siempre", "nunca", "también", "tambien", "cuales", "cuyos", "estos",
            "estas", "aquel", "otros", "otras", "mismo", "misma", "ejemplo", "decimos", "función", "funcion");

    private final Random random = new Random();

    @Override
    public List<PreguntaQuiz> generarPreguntas(ContextoQuiz contexto) {
        List<String> frases = extraerFrases(contexto.textoMateriales());
        List<String> vocabulario = extraerVocabulario(contexto.textoMateriales());
        Collections.shuffle(frases, random);

        List<PreguntaQuiz> preguntas = new ArrayList<>();
        for (String frase : frases) {
            if (preguntas.size() >= contexto.cantidadPreguntas()) {
                break;
            }
            crearPregunta(frase, vocabulario).ifPresent(preguntas::add);
        }
        return preguntas;
    }

    @Override
    public String proveedor() {
        return "demo";
    }

    private java.util.Optional<PreguntaQuiz> crearPregunta(String frase, List<String> vocabulario) {
        List<String> candidatas = new ArrayList<>();
        Matcher m = PALABRA.matcher(frase);
        while (m.find()) {
            String palabra = m.group();
            if (!VACIAS.contains(normalizar(palabra)) && !Character.isUpperCase(palabra.charAt(0))) {
                candidatas.add(palabra);
            }
        }
        if (candidatas.isEmpty()) {
            return java.util.Optional.empty();
        }
        candidatas.sort(Comparator.comparingInt(String::length).reversed());
        String respuesta = candidatas.get(0);

        Set<String> opciones = new LinkedHashSet<>();
        opciones.add(respuesta);
        List<String> distractores = new ArrayList<>(vocabulario);
        Collections.shuffle(distractores, random);
        for (String d : distractores) {
            if (opciones.size() == 4) {
                break;
            }
            if (!normalizar(d).equals(normalizar(respuesta)) && !frase.contains(d)) {
                opciones.add(d);
            }
        }
        if (opciones.size() < 4) {
            return java.util.Optional.empty();
        }
        String enunciado = "Completa el enunciado según el material: \""
                + frase.replaceFirst(Pattern.quote(respuesta), "_____") + "\"";
        return java.util.Optional.of(new PreguntaQuiz(enunciado, new ArrayList<>(opciones), 0,
                "Según el material: \"" + frase + "\""));
    }

    private static List<String> extraerFrases(String texto) {
        List<String> frases = new ArrayList<>();
        for (String linea : texto.split("(?<=[.!?])\\s+|\\n+")) {
            String frase = linea.replaceAll("^\\s*\\d+\\.\\s*", "").trim();
            int palabras = frase.split("\\s+").length;
            if (frase.length() >= 40 && frase.length() <= 260 && palabras >= 7 && !frase.startsWith("###")) {
                frases.add(frase);
            }
        }
        return frases;
    }

    private static List<String> extraerVocabulario(String texto) {
        Set<String> palabras = new LinkedHashSet<>();
        Matcher m = PALABRA.matcher(texto);
        while (m.find()) {
            String palabra = m.group();
            if (!VACIAS.contains(normalizar(palabra)) && !Character.isUpperCase(palabra.charAt(0))) {
                palabras.add(palabra);
            }
        }
        return new ArrayList<>(palabras);
    }

    private static String normalizar(String palabra) {
        return Normalizer.normalize(palabra.toLowerCase(Locale.ROOT), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
    }
}
