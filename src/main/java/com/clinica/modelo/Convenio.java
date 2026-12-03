package com.clinica.modelo;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Descuento por convenio (refugios, asociaciones de rescate...). Se define en configuracion.json. */
public class Convenio {

    private String codigo;
    private String nombre;
    private int porcentaje;

    /** Constructor vacío requerido por Gson. */
    public Convenio() {
    }

    public Convenio(String codigo, String nombre, int porcentaje) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.porcentaje = porcentaje;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public int getPorcentaje() {
        return porcentaje;
    }

    /** Texto que se muestra en la lista desplegable, ej. "Convenio con refugio - 10%". */
    public String getEtiqueta() {
        return nombre + " - " + porcentaje + "%";
    }

    public BigDecimal calcularDescuento(BigDecimal subtotal) {
        return subtotal.multiply(BigDecimal.valueOf(porcentaje))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }
}
