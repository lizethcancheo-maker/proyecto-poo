package com.clinica.modelo;

import java.math.BigDecimal;

/** Servicio de estética (baño, corte, corte de uñas). */
public class ServicioEstetico extends Servicio {

    public ServicioEstetico(String codigo, String nombre, BigDecimal precio, String imagen) {
        super(codigo, nombre, precio, imagen);
    }

    @Override
    public TipoItem getTipo() {
        return TipoItem.SERVICIO_ESTETICO;
    }

    @Override
    public String getCategoria() {
        return "Estética";
    }

    @Override
    public TipoCita getTipoCita() {
        return TipoCita.ESTETICA;
    }
}
