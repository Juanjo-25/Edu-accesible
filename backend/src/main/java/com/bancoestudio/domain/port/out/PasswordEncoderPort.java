package com.bancoestudio.domain.port.out;

public interface PasswordEncoderPort {

    String encriptar(String contrasenaPlana);

    boolean coincide(String contrasenaPlana, String hash);
}
