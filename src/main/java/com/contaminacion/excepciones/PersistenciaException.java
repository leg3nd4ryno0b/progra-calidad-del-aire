package com.contaminacion.excepciones;

/** Se lanza ante errores de lectura/escritura en los archivos de datos. */
public class PersistenciaException extends ContaminacionException {
    private static final long serialVersionUID = 1L;
    public PersistenciaException(String mensaje, Throwable causa) { super(mensaje, causa); }
}
