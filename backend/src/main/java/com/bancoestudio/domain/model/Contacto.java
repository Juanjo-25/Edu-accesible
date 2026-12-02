package com.bancoestudio.domain.model;

import com.bancoestudio.domain.exception.ReglaNegocioException;

import java.net.URI;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Objeto de valor: medio de contacto directo de un asesor (WhatsApp, correo o calendario).
 */
public record Contacto(TipoContacto tipo, String valor) {

    private static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    public Contacto {
        if (tipo == null) {
            throw new ReglaNegocioException("El tipo de contacto es obligatorio (WHATSAPP, EMAIL o CALENDARIO)");
        }
        String limpio = Validaciones.textoObligatorio(valor, "contacto", 300);
        valor = switch (tipo) {
            case WHATSAPP -> normalizarWhatsapp(limpio);
            case EMAIL -> normalizarEmail(limpio);
            case CALENDARIO -> normalizarUrl(limpio);
        };
    }

    /** Enlace directo listo para el botón "Contactar". */
    public String enlace() {
        return switch (tipo) {
            case WHATSAPP -> "https://wa.me/" + valor;
            case EMAIL -> "mailto:" + valor;
            case CALENDARIO -> valor;
        };
    }

    private static String normalizarWhatsapp(String valor) {
        String digitos = valor.replaceAll("\\D", "");
        if (digitos.length() < 10 || digitos.length() > 15) {
            throw new ReglaNegocioException("El WhatsApp debe incluir indicativo de país, p. ej. 573001234567");
        }
        return digitos;
    }

    private static String normalizarEmail(String valor) {
        String email = valor.toLowerCase(Locale.ROOT);
        if (!EMAIL.matcher(email).matches()) {
            throw new ReglaNegocioException("El correo de contacto no es válido");
        }
        return email;
    }

    private static String normalizarUrl(String valor) {
        try {
            URI uri = URI.create(valor);
            String esquema = uri.getScheme();
            if (esquema == null || !(esquema.equalsIgnoreCase("https") || esquema.equalsIgnoreCase("http"))
                    || uri.getHost() == null) {
                throw new IllegalArgumentException();
            }
            return valor;
        } catch (IllegalArgumentException e) {
            throw new ReglaNegocioException("El enlace de calendario debe ser una URL http(s) válida");
        }
    }
}
