package com.clinica.modelo;

import com.clinica.excepcion.NegocioException;
import java.math.BigDecimal;
import java.util.Map;

/** Pago en efectivo: el cliente entrega un monto y se calcula el cambio. */
public class PagoEfectivo extends MetodoPago {

    private final BigDecimal entregado;
    private BigDecimal totalCobrado = BigDecimal.ZERO;

    public PagoEfectivo(BigDecimal entregado) {
        this.entregado = entregado;
    }

    @Override
    public String getNombre() {
        return "Efectivo";
    }

    @Override
    protected void validar(BigDecimal total) {
        if (entregado == null || entregado.compareTo(total) < 0) {
            throw new NegocioException("Monto insuficiente", "El dinero entregado es menor al total a pagar.");
        }
    }

    @Override
    protected void registrar(BigDecimal total) {
        totalCobrado = total;
        setMontoRecibido(entregado);
        setCambio(entregado.subtract(total));
    }

    @Override
    public Map<String, String> getDetalle() {
        Map<String, String> detalle = super.getDetalle();
        detalle.put("Total a pagar", formato(totalCobrado));
        detalle.put("Entregado", formato(getMontoRecibido()));
        detalle.put("Cambio", formato(getCambio()));
        return detalle;
    }

    private static String formato(BigDecimal valor) {
        return String.format(java.util.Locale.US, "$%.2f", valor);
    }
}
