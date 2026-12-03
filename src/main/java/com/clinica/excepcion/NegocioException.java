package com.clinica.excepcion;

/**
 * Error de regla de negocio (venta vacía, sin stock, monto insuficiente, etc.).
 * <p>
 * Es una excepción "sin revisar" (RuntimeException) para no llenar el código de
 * {@code throws}. Lleva un título corto y un mensaje para que el CONTROLADOR
 * pueda mostrarlos tal cual en una alerta; así el modelo y los servicios nunca
 * dependen de JavaFX.
 */
public class NegocioException extends RuntimeException {

    private final String titulo;

    public NegocioException(String titulo, String mensaje) {
        super(mensaje);
        this.titulo = titulo;
    }

    /** Título corto pensado para el encabezado de una alerta. */
    public String getTitulo() {
        return titulo;
    }
}
