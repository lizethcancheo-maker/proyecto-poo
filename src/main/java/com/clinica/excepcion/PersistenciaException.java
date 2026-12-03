package com.clinica.excepcion;

/**
 * Error al leer o escribir los archivos JSON (archivo dañado, sin permisos, etc.).
 */
public class PersistenciaException extends RuntimeException {

    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
