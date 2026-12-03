package com.clinica.modelo;

import java.math.BigDecimal;

/**
 * Renglón de una venta: una "foto" del elemento vendido (nombre y precio al
 * momento de la venta) con su cantidad. Se guarda así en {@code ventas.json}
 * para que un cambio futuro de precios no altere ventas pasadas.
 */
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
