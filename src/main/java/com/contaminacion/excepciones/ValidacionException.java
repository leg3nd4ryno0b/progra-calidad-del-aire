package com.contaminacion.excepciones;

/** Se lanza cuando los datos de entrada no cumplen las reglas de negocio. */
public class ValidacionException extends ContaminacionException {
    private static final long serialVersionUID = 1L;
    public ValidacionException(String mensaje) { super(mensaje); }
}
