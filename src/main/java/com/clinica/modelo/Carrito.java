package com.clinica.modelo;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/*
 * Guarda los productos y servicios que se van agregando a la venta actual.
 * Conserva el orden en que se añadieron y hace operaciones sencillas (sumar,
 * restar, calcular subtotal y revisar qué citas se piden).
 *
 * Las reglas de inventario y descuentos no van aquí: se manejan en VentaServicio.
 */
public class Carrito {

    /** Elemento del carrito: la referencia al item (polimórfica) y su cantidad. */
    public static class Entrada {
        private final ItemVendible item;
        private int cantidad;

        private Entrada(ItemVendible item) {
            this.item = item;
        }

        public ItemVendible getItem() {
            return item;
        }

        public int getCantidad() {
            return cantidad;
        }

        public BigDecimal getSubtotal() {
            return item.calcularSubtotal(cantidad);
        }

        /** Convierte la entrada en el renglón que se guardará en la venta. */
        public LineaVenta aLineaVenta() {
            return new LineaVenta(item.getCodigo(), item.getNombre(), item.getCategoria(),
                    item.getPrecio(), cantidad);
        }
    }

    private final Map<String, Entrada> entradas = new LinkedHashMap<>();

    public void agregar(ItemVendible item) {
        entradas.computeIfAbsent(item.getCodigo(), c -> new Entrada(item)).cantidad++;
    }

    /** Quita una unidad; si era la última, elimina el renglón. */
    public void quitarUnidad(String codigo) {
        Entrada entrada = entradas.get(codigo);
        if (entrada == null) {
            return;
        }
        entrada.cantidad--;
        if (entrada.cantidad <= 0) {
            entradas.remove(codigo);
        }
    }

    public int cantidadDe(String codigo) {
        Entrada entrada = entradas.get(codigo);
        return entrada == null ? 0 : entrada.cantidad;
    }

    public boolean estaVacio() {
        return entradas.isEmpty();
    }

    public Collection<Entrada> getEntradas() {
        return Collections.unmodifiableCollection(entradas.values());
    }

    public BigDecimal getSubtotal() {
        return entradas.values().stream()
                .map(Entrada::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /** Tipos de cita que exige lo que hay en el carrito (puede ser ninguno, uno o ambos). */
    public Set<TipoCita> getCitasRequeridas() {
        return entradas.values().stream()
                .map(e -> e.item.getTipoCitaRequerida())
                .flatMap(Optional::stream)
                .collect(Collectors.toSet());
    }

    public List<LineaVenta> aLineasVenta() {
        List<LineaVenta> lineas = new ArrayList<>();
        entradas.values().forEach(e -> lineas.add(e.aLineaVenta()));
        return lineas;
    }

    public void vaciar() {
        entradas.clear();
    }
}
