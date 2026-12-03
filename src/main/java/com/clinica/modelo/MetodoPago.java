package com.clinica.modelo;

import com.clinica.excepcion.NegocioException;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Clase base ABSTRACTA de las formas de pago. Segunda jerarquía del proyecto:
 * <pre>
 * MetodoPago
 *   ├── PagoEfectivo
 *   ├── PagoTarjeta
 *   └── PagoTransferencia
 * </pre>
 * Usa el patrón "método plantilla" (Template Method): {@link #procesar(BigDecimal)}
 * es final y siempre sigue los mismos pasos (validar → registrar → confirmar),
 * pero cada subclase decide cómo validar y qué datos guarda. Quien lo usa
 * (VentaServicio, controlador) solo conoce {@code MetodoPago}; no importa si
 * por dentro es efectivo, tarjeta o transferencia: ese es el polimorfismo.
 */
public abstract class MetodoPago {

    private boolean confirmado;
    private BigDecimal montoRecibido = BigDecimal.ZERO;
    private BigDecimal cambio = BigDecimal.ZERO;
    private String referencia = "";

    /** Nombre que aparece en el ticket y en ventas.json. */
    public abstract String getNombre();

    /** Cada forma de pago define sus propias reglas. Lanza {@link NegocioException} si no cumple. */
    protected abstract void validar(BigDecimal total);

    /** Gancho opcional: cada subclase guarda aquí sus datos (cambio, folio...). */
    protected void registrar(BigDecimal total) {
        montoRecibido = total;
    }

    /** Datos extra que se muestran al confirmar y en el ticket (etiqueta → valor). */
    public Map<String, String> getDetalle() {
        return new LinkedHashMap<>();
    }

    /** Método plantilla: valida con las reglas de la subclase y deja el pago confirmado. */
    public final void procesar(BigDecimal total) {
        confirmado = false;
        validar(total);
        registrar(total);
        confirmado = true;
    }

    public boolean estaConfirmado() {
        return confirmado;
    }

    public BigDecimal getMontoRecibido() {
        return montoRecibido;
    }

    public BigDecimal getCambio() {
        return cambio;
    }

    public String getReferencia() {
        return referencia;
    }

    protected void setMontoRecibido(BigDecimal montoRecibido) {
        this.montoRecibido = montoRecibido;
    }

    protected void setCambio(BigDecimal cambio) {
        this.cambio = cambio;
    }

    protected void setReferencia(String referencia) {
        this.referencia = referencia;
    }
}
