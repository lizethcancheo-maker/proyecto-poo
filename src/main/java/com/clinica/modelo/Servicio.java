package com.clinica.modelo;

import java.math.BigDecimal;

/**
 * Clase abstracta intermedia para todos los servicios. Un servicio nunca tiene
 * existencias, por eso {@link #controlaInventario()} se resuelve aquí una sola
 * vez para todas las subclases.
 */
public abstract class Servicio extends ItemVendible {

    protected Servicio(String codigo, String nombre, BigDecimal precio, String imagen) {
        super(codigo, nombre, precio, imagen);
    }

    @Override
    public boolean controlaInventario() {
        return false;
    }

    /** Todo servicio exige una cita; cada subclase indica de qué tipo. */
    public abstract TipoCita getTipoCita();

    @Override
    public java.util.Optional<TipoCita> getTipoCitaRequerida() {
        return java.util.Optional.of(getTipoCita());
    }
}
