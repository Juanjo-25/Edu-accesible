package com.bancoestudio.infrastructure.ai;

import com.bancoestudio.domain.model.NotacionMatematica;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Repara las barras invertidas de LaTeX que el modelo escribe mal dentro del JSON. Hay dos fallas distintas:
 * <ul>
 *   <li>Escapes inválidos, como {@code "\("} o {@code "\alpha"}: el JSON no se puede leer.
 *       Se duplican esas barras antes de parsear.</li>
 *   <li>Escapes válidos pero equivocados: {@code "\frac"} se lee como salto de página + "rac",
 *       {@code "\times"} como tabulación + "imes", {@code "\beta"} como retroceso + "eta",
 *       {@code "\rho"} como retorno de carro + "ho" y {@code "\neq"} como salto de línea + "eq".
 *       El JSON es válido y el error pasaría inadvertido; se reconstruyen después de parsear.</li>
 * </ul>
 */
final class ReparadorLatex {

    private static final String ESCAPES_JSON = "\"\\/bfnrt";
    private static final Pattern SALTO_ANTES_DE_LETRA = Pattern.compile("\n(?=[A-Za-z])");

    private ReparadorLatex() {
    }

    /** Duplica las barras invertidas que no forman un escape JSON válido. */
    static String escaparBarrasInvalidas(String json) {
        StringBuilder resultado = new StringBuilder(json.length() + 16);
        int i = 0;
        while (i < json.length()) {
            char c = json.charAt(i);
            if (c != '\\') {
                resultado.append(c);
                i++;
                continue;
            }
            if (i + 1 < json.length()) {
                char siguiente = json.charAt(i + 1);
                if (ESCAPES_JSON.indexOf(siguiente) >= 0) {
                    resultado.append(c).append(siguiente);
                    i += 2;
                    continue;
                }
                if (siguiente == 'u' && esUnicodeValido(json, i + 2)) {
                    resultado.append(json, i, i + 6);
                    i += 6;
                    continue;
                }
            }
            resultado.append("\\\\");
            i++;
        }
        return resultado.toString();
    }

    /** Devuelve a su forma LaTeX los comandos que el parser JSON convirtió en caracteres de control. */
    static String repararTexto(String texto) {
        if (texto == null) {
            return null;
        }
        StringBuilder resultado = new StringBuilder(texto.length() + 8);
        for (int i = 0; i < texto.length(); i++) {
            char c = texto.charAt(i);
            boolean sigueLetra = i + 1 < texto.length() && esLetraAscii(texto.charAt(i + 1));
            switch (c) {
                case '\f' -> resultado.append("\\f");
                case '\b' -> resultado.append("\\b");
                case '\t' -> resultado.append(sigueLetra ? "\\t" : "\t");
                case '\r' -> resultado.append(sigueLetra ? "\\r" : "\r");
                default -> resultado.append(c);
            }
        }
        // Un salto de línea seguido de letra es normal en la prosa; solo dentro de una fórmula es un \n... roto.
        return NotacionMatematica.transformarFormulas(resultado.toString(),
                formula -> SALTO_ANTES_DE_LETRA.matcher(formula).replaceAll(Matcher.quoteReplacement("\\n")));
    }

    private static boolean esUnicodeValido(String texto, int desde) {
        if (desde + 4 > texto.length()) {
            return false;
        }
        for (int i = desde; i < desde + 4; i++) {
            if (Character.digit(texto.charAt(i), 16) < 0) {
                return false;
            }
        }
        return true;
    }

    private static boolean esLetraAscii(char c) {
        return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z');
    }
}
