package com.clinica.modelo;

import java.math.BigDecimal;


public class LineaVenta {

    private String codigo;
    private String nombre;
    private String categoria;
    private BigDecimal precioUnitario;
    private int cantidad;

    /** Constructor vacío requerido por Gson al leer el JSON. */
    public LineaVenta() {
    }

    public LineaVenta(String codigo, String nombre, String categoria, BigDecimal precioUnitario, int cantidad) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.categoria = categoria;
        this.precioUnitario = precioUnitario;
        this.cantidad = cantidad;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCategoria() {
        return categoria;
    }

    public BigDecimal getPrecioUnitario() {
        return precioUnitario;
    }

    public int getCantidad() {
        return cantidad;
    }

    public BigDecimal getSubtotal() {
        return precioUnitario.multiply(BigDecimal.valueOf(cantidad));
    }
}
