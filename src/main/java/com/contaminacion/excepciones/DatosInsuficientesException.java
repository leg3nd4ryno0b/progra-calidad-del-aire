package com.contaminacion.excepciones;

/** Se lanza cuando no hay datos suficientes para predecir, generar alertas o reportes. */
public class DatosInsuficientesException extends ContaminacionException {
    private static final long serialVersionUID = 1L;
    public DatosInsuficientesException(String mensaje) { super(mensaje); }
}
