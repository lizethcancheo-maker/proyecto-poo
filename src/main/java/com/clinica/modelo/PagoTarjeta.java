package com.clinica.modelo;

import com.clinica.excepcion.NegocioException;
import java.math.BigDecimal;

/** Pago con tarjeta: el cajero confirma que la terminal aprobó el cobro. */
public class PagoTarjeta extends MetodoPago {

    private final boolean aprobado;

    public PagoTarjeta(boolean aprobado) {
        this.aprobado = aprobado;
    }

    @Override
    public String getNombre() {
        return "Tarjeta débito/crédito";
    }

    @Override
    protected void validar(BigDecimal total) {
        if (!aprobado) {
            throw new NegocioException("Pago con tarjeta", "El pago con tarjeta no fue confirmado.");
        }
    }
    // registrar(): usa el comportamiento por defecto (se cobra exactamente el total, sin cambio).
}
