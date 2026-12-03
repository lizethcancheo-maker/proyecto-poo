package com.clinica.vista;

import com.clinica.modelo.LineaVenta;
import com.clinica.modelo.MetodoPago;
import com.clinica.modelo.Venta;
import java.math.BigDecimal;
import java.util.Map;

/** Convierte una {@link Venta} (datos) en el texto del comprobante (presentación). */
public final class TicketVista {

    private TicketVista() {
    }

    public static String formatearTicket(Venta venta) {
        StringBuilder t = new StringBuilder();
        t.append("TICKET DE VENTA\n");
        t.append("Folio: ").append(venta.getFolio()).append('\n');
        t.append("Fecha: ").append(venta.getFechaHora().replace('T', ' ').substring(0, 16)).append('\n');
        t.append("Atendió: ").append(venta.getAtendio()).append('\n');
        t.append("------------------------------\n");
        for (LineaVenta l : venta.getLineas()) {
            t.append(String.format("%s (x%d): %s%n", l.getNombre(), l.getCantidad(), Formato.dinero(l.getSubtotal())));
        }
        t.append("------------------------------\n");
        t.append(String.format("Subtotal:  %s%n", Formato.dinero(venta.getSubtotal())));
        t.append(String.format("Descuento: %s%n", Formato.dinero(venta.getDescuento())));
        t.append(String.format("Total:     %s%n", Formato.dinero(venta.getTotal())));
        t.append("Método de pago: ").append(venta.getMetodoPago()).append('\n');
        if (venta.getCambio().compareTo(BigDecimal.ZERO) > 0) {
            t.append(String.format("Cambio:    %s%n", Formato.dinero(venta.getCambio())));
        }
        if (!venta.getReferencia().isEmpty()) {
            t.append("Referencia/Folio: ").append(venta.getReferencia()).append('\n');
        }
        return t.toString();
    }

    /** Mensaje de confirmación al elegir el pago; usa {@code getDetalle()} sin saber qué tipo de pago es. */
    public static String formatearConfirmacionPago(MetodoPago pago) {
        StringBuilder t = new StringBuilder("Pago confirmado: ").append(pago.getNombre());
        for (Map.Entry<String, String> linea : pago.getDetalle().entrySet()) {
            t.append('\n').append(linea.getKey()).append(": ").append(linea.getValue());
        }
        return t.toString();
    }
}
