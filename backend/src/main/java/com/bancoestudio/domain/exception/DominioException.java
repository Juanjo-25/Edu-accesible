package com.bancoestudio.domain.exception;

/**
 * Excepción base del dominio. No depende de ningún framework.
 */
public abstract class DominioException extends RuntimeException {

    protected DominioException(String mensaje) {
        super(mensaje);
    }

    protected DominioException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
