package com.bancoestudio.domain.exception;

/**
 * Falla de un proveedor externo (almacenamiento, IA). Los adaptadores de salida la lanzan
 * para que la aplicación no conozca los detalles técnicos del proveedor.
 */
public class ServicioExternoException extends DominioException {

    public ServicioExternoException(String mensaje) {
        super(mensaje);
    }

    public ServicioExternoException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
