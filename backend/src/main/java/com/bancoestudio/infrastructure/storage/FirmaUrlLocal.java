package com.bancoestudio.infrastructure.storage;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.Base64;

/**
 * Firma HMAC-SHA256 para URLs temporales del almacenamiento local (equivalente a las URLs firmadas de Supabase).
 */
final class FirmaUrlLocal {

    private final byte[] secreto;

    FirmaUrlLocal(String secreto) {
        this.secreto = secreto.getBytes(StandardCharsets.UTF_8);
    }

    String firmar(String ruta, long expiraEpochSegundos, boolean adjunto) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secreto, "HmacSHA256"));
            String datos = ruta + "|" + expiraEpochSegundos + "|" + adjunto;
            return Base64.getUrlEncoder().withoutPadding()
                    .encodeToString(mac.doFinal(datos.getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("No se pudo firmar la URL local", e);
        }
    }

    boolean esValida(String ruta, long expiraEpochSegundos, boolean adjunto, String firma) {
        if (firma == null) {
            return false;
        }
        byte[] esperada = firmar(ruta, expiraEpochSegundos, adjunto).getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(esperada, firma.getBytes(StandardCharsets.UTF_8));
    }
}
