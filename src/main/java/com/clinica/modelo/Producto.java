package com.clinica.modelo;

import java.math.BigDecimal;

/**
 * Artículo físico de la tienda (alimento, collar, juguete...). Es el único tipo
 * que controla existencias en el inventario.
 */
public class Producto extends ItemVendible {

    private final String unidad;

    /**
     * @param unidad "pieza" para artículos que se venden completos o "kg" para
     *               los que se venden por peso
     */
    public Producto(String codigo, String nombre, BigDecimal precio, String imagen, String unidad) {
        super(codigo, nombre, precio, imagen);
        this.unidad = unidad == null ? "pieza" : unidad;
    }

    @Override
    public TipoItem getTipo() {
        return TipoItem.PRODUCTO;
    }

    @Override
    public String getCategoria() {
        return "Producto";
    }

    @Override
    public boolean controlaInventario() {
        return true;
    }

    /** Solo se muestra la unidad cuando es kg (como en la pantalla original). */
    @Override
    public String getUnidadMedida() {
        return "kg".equalsIgnoreCase(unidad) ? "kg" : "";
    }

    /** Unidad tal como se guarda en el JSON. */
    public String getUnidad() {
        return unidad;
    }
}
