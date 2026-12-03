package com.clinica.servicio;

import com.clinica.excepcion.NegocioException;
import com.clinica.persistencia.InventarioRepositorio;
import java.util.HashMap;
import java.util.Map;

/**
 * Existencias reales de los productos (las que están guardadas en
 * {@code inventario.json}). El carrito NO las modifica; solo se descuentan
 * cuando la venta se finaliza.
 */
public class InventarioServicio {

    private final InventarioRepositorio repositorio;
    private final Map<String, Integer> existencias;

    public InventarioServicio(InventarioRepositorio repositorio) {
        this.repositorio = repositorio;
        this.existencias = new HashMap<>(repositorio.cargar());
    }

    public int existencias(String codigo) {
        return existencias.getOrDefault(codigo, 0);
    }

    /**
     * Descuenta varias cantidades de un solo golpe. Primero revisa que alcance
     * todo y solo después modifica y guarda, para no dejar el inventario a medias.
     */
    public void descontar(Map<String, Integer> cantidades) {
        for (Map.Entry<String, Integer> e : cantidades.entrySet()) {
            if (existencias(e.getKey()) < e.getValue()) {
                throw new NegocioException("Sin stock", "Ya no hay existencias suficientes de: " + e.getKey());
            }
        }
        cantidades.forEach((codigo, cantidad) -> existencias.merge(codigo, -cantidad, Integer::sum));
        repositorio.guardar(new HashMap<>(existencias));
    }

    /** Fija las existencias de un producto (se usa al dar de alta un producto nuevo). */
    public void establecer(String codigo, int cantidad) {
        if (cantidad < 0) {
            throw new NegocioException("Stock inválido", "El stock no puede ser negativo.");
        }
        existencias.put(codigo, cantidad);
        repositorio.guardar(new HashMap<>(existencias));
    }

    /** Suma existencias a un producto que ya existe. */
    public void agregarExistencias(String codigo, int cantidad) {
        if (cantidad <= 0) {
            throw new NegocioException("Cantidad inválida", "La cantidad a agregar debe ser mayor a cero.");
        }
        existencias.merge(codigo, cantidad, Integer::sum);
        repositorio.guardar(new HashMap<>(existencias));
    }

    /** Borra la entrada de un producto que se dio de baja del catálogo. */
    public void eliminar(String codigo) {
        if (existencias.remove(codigo) != null) {
            repositorio.guardar(new HashMap<>(existencias));
        }
    }
}
