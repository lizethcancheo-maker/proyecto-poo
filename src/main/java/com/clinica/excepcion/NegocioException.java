package com.clinica.excepcion;

/*
 * Sirve para avisar cuando pasa algo que no se permite en la venta o en el
 * sistema (por ejemplo: carrito vacío, sin stock, falta dinero o falta llenar
 * un dato de la cita).
 *
 * El modelo y los servicios lanzan este aviso sin usar ventanas de JavaFX,
 * y el controlador se encarga de mostrarlo en pantalla.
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
