package com.clinica.modelo;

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
