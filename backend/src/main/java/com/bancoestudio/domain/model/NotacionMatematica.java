package com.bancoestudio.domain.model;

import java.util.Locale;
import java.util.function.UnaryOperator;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Texto que mezcla prosa y fórmulas LaTeX, el formato en que el Agente de IA escribe las matemáticas
 * de los quizzes: en línea entre \( y \), y en bloque entre \[ y \]. No se usa $ porque choca con montos de dinero.
 */
public final class NotacionMatematica {

    /** Una fórmula con sus delimitadores. Grupo 1: contenido en línea; grupo 2: contenido en bloque. */
    private static final Pattern FORMULA = Pattern.compile("\\\\\\((.*?)\\\\\\)|\\\\\\[(.*?)\\\\\\]", Pattern.DOTALL);
    private static final Pattern ESPACIOS = Pattern.compile("\\s+");

    private NotacionMatematica() {
    }

    /** Aplica la transformación al contenido de cada fórmula (sin delimitadores) y deja la prosa intacta. */
    public static String transformarFormulas(String texto, UnaryOperator<String> transformacion) {
        Matcher m = FORMULA.matcher(texto);
        StringBuilder resultado = new StringBuilder(texto.length());
        while (m.find()) {
            boolean enLinea = m.group(1) != null;
            String contenido = transformacion.apply(enLinea ? m.group(1) : m.group(2));
            String formula = enLinea ? "\\(" + contenido + "\\)" : "\\[" + contenido + "\\]";
            m.appendReplacement(resultado, Matcher.quoteReplacement(formula));
        }
        m.appendTail(resultado);
        return resultado.toString();
    }

    /**
     * Clave para detectar opciones repetidas: en la prosa ignora mayúsculas y espacios de más, pero dentro de
     * las fórmulas respeta las mayúsculas, porque \Delta y \delta (o X y x) son cosas distintas.
     */
    public static String claveComparacion(String texto) {
        Matcher m = FORMULA.matcher(texto);
        StringBuilder clave = new StringBuilder(texto.length());
        int inicio = 0;
        while (m.find()) {
            clave.append(colapsarEspacios(texto.substring(inicio, m.start())).toLowerCase(Locale.ROOT));
            clave.append(colapsarEspacios(m.group()));
            inicio = m.end();
        }
        clave.append(colapsarEspacios(texto.substring(inicio)).toLowerCase(Locale.ROOT));
        return clave.toString().trim();
    }

    private static String colapsarEspacios(String texto) {
        return ESPACIOS.matcher(texto).replaceAll(" ");
    }
}
