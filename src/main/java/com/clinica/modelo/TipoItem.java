package com.clinica.modelo;

/**
 * Tipos de elementos que se pueden vender. El nombre del valor es el que se
 * guarda en {@code catalogo.json} (campo "tipo") y sirve para decidir qué
 * subclase de {@link ItemVendible} se debe crear al cargar el catálogo.
 * También define el prefijo del código que se asigna a los elementos nuevos.
 */
public enum TipoItem {
    PRODUCTO("PROD", "Producto"),
    SERVICIO_MEDICO("MED", "Servicio médico"),
    SERVICIO_ESTETICO("EST", "Servicio estético");

    private final String prefijo;
    private final String etiqueta;

    TipoItem(String prefijo, String etiqueta) {
        this.prefijo = prefijo;
        this.etiqueta = etiqueta;
    }

    /** Inicio del código de los elementos de este tipo (ej. "PROD" → PROD-009). */
    public String getPrefijo() {
        return prefijo;
    }

    /** Texto para mostrar en listas desplegables. */
    public String getEtiqueta() {
        return etiqueta;
    }
}
