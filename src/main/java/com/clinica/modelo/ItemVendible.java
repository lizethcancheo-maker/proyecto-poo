package com.clinica.modelo;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * Clase base ABSTRACTA de todo lo que se puede agregar a una venta.
 * <p>
 * Aquí está la HERENCIA principal del proyecto:
 * <pre>
 * ItemVendible
 *   ├── Producto
 *   └── Servicio (abstracta)
 *         ├── ServicioMedico
 *         └── ServicioEstetico
 * </pre>
 * Contiene lo que todos tienen en común (código, nombre, precio, imagen) y
 * declara métodos abstractos o sobrescribibles que cada subclase responde a su
 * manera. Gracias al POLIMORFISMO, el resto del sistema trabaja con
 * {@code ItemVendible} sin preguntar "¿qué tipo eres?" con {@code instanceof}.
 */
public abstract class ItemVendible {

    private final String codigo;
    private final String nombre;
    private final BigDecimal precio;
    private final String imagen;

    protected ItemVendible(String codigo, String nombre, BigDecimal precio, String imagen) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.precio = precio;
        this.imagen = imagen;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    /** Nombre del archivo en la carpeta de imágenes (solo referencia, ej. "t1.png"). */
    public String getImagen() {
        return imagen;
    }

    /** Tipo que se escribe en el JSON; cada subclase devuelve el suyo. */
    public abstract TipoItem getTipo();

    /** Nombre de la categoría tal como se muestra en reportes o ticket. */
    public abstract String getCategoria();

    /** Indica si se descuenta del inventario al venderlo (productos sí, servicios no). */
    public abstract boolean controlaInventario();

    /**
     * Unidad de medida cuando es relevante para el cliente (por ejemplo "kg").
     * Por defecto no hay unidad; {@link Producto} la sobrescribe.
     */
    public String getUnidadMedida() {
        return "";
    }

    /**
     * Cita que este elemento obliga a registrar. Por defecto ninguna;
     * los servicios la sobrescriben. Así la venta sabe qué formulario exigir
     * sin revisar la clase concreta de cada elemento.
     */
    public Optional<TipoCita> getTipoCitaRequerida() {
        return Optional.empty();
    }

    /** Subtotal para una cantidad dada. Las subclases podrían cambiar la regla. */
    public BigDecimal calcularSubtotal(int cantidad) {
        return precio.multiply(BigDecimal.valueOf(cantidad));
    }
}
