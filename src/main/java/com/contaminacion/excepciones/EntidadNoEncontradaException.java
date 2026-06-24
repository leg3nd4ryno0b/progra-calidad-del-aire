package com.contaminacion.excepciones;

/** Se lanza cuando se busca una entidad (zona, medición...) que no existe. */
public class EntidadNoEncontradaException extends ContaminacionException {
    private static final long serialVersionUID = 1L;
    public EntidadNoEncontradaException(String mensaje) { super(mensaje); }
}
