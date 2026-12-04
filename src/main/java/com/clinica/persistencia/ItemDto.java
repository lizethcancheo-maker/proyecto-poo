package com.clinica.persistencia;

import java.math.BigDecimal;

public class ItemDto {

    String codigo;
    String tipo;
    String nombre;
    BigDecimal precio;
    String unidad;
    String imagen;

    /** Constructor vacío requerido por Gson. */
    public ItemDto() {
    }

    public ItemDto(String codigo, String tipo, String nombre, String precio, String unidad, String imagen) {
        this.codigo = codigo;
        this.tipo = tipo;
        this.nombre = nombre;
        this.precio = new BigDecimal(precio);
        this.unidad = unidad;
        this.imagen = imagen;
    }
}
