package com.contaminacion.excepciones;

/**
 * Excepción base del dominio. Aplica HERENCIA de excepciones:
 * todas las excepciones propias del sistema descienden de esta.
 */
public class ContaminacionException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ContaminacionException(String mensaje) {
        super(mensaje);
    }

    public ContaminacionException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
