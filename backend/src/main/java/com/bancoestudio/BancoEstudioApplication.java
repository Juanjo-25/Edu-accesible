package com.bancoestudio;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * Se excluye UserDetailsServiceAutoConfiguration: la autenticación es 100% JWT contra la tabla usuarios,
 * por lo que no se necesita el usuario en memoria con contraseña generada que Spring Boot crea por defecto.
 */
@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
@ConfigurationPropertiesScan
public class BancoEstudioApplication {

    public static void main(String[] args) {
        SpringApplication.run(BancoEstudioApplication.class, args);
    }
}
