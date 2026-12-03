package com.clinica.servicio;

import com.clinica.excepcion.NegocioException;
import com.clinica.modelo.Carrito;
import com.clinica.modelo.Cita;
import com.clinica.modelo.Convenio;
import com.clinica.modelo.ItemVendible;
import com.clinica.modelo.MetodoPago;
import com.clinica.modelo.TipoCita;
import com.clinica.modelo.Usuario;
import com.clinica.modelo.Venta;
import com.clinica.persistencia.VentaRepositorio;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Corazón de la lógica del punto de venta. Mantiene la venta EN CURSO
 * (carrito, convenio y método de pago) y aplica todas las reglas:
 * stock, descuentos, totales, validación de pago y citas, y el guardado final.
 * <p>
 * El controlador solo llama a estos métodos y pinta el resultado; no hace
 * cuentas ni decide reglas.
 */
public class VentaServicio {

    private final CatalogoServicio catalogo;
    private final InventarioServicio inventario;
    private final CitaServicio citas;
    private final VentaRepositorio ventas;
    private final Convenio convenioPredeterminado;

    private final Carrito carrito = new Carrito();
    private Convenio convenio;
    private MetodoPago pago;

    public VentaServicio(CatalogoServicio catalogo, InventarioServicio inventario, CitaServicio citas,
                         VentaRepositorio ventas, Convenio convenioPredeterminado) {
        this.catalogo = catalogo;
        this.inventario = inventario;
        this.citas = citas;
        this.ventas = ventas;
        this.convenioPredeterminado = convenioPredeterminado;
        this.convenio = convenioPredeterminado;
    }

    // ---------- Carrito ----------

    /** Agrega una unidad. Si es un producto, revisa que todavía haya existencias. */
    public void agregar(String codigo) {
        ItemVendible item = catalogo.buscarPorCodigo(codigo)
                .orElseThrow(() -> new NegocioException("Elemento no encontrado", "No existe el código " + codigo));
        if (item.controlaInventario() && stockDisponible(codigo) <= 0) {
            throw new NegocioException("Sin stock", "Ya no hay existencias disponibles de: " + item.getNombre());
        }
        carrito.agregar(item);
    }

    public void quitar(String codigo) {
        carrito.quitarUnidad(codigo);
    }

    /** Existencias guardadas menos lo que ya está apartado en el carrito. */
    public int stockDisponible(String codigo) {
        return inventario.existencias(codigo) - carrito.cantidadDe(codigo);
    }

    public Carrito getCarrito() {
        return carrito;
    }

    public boolean estaVacia() {
        return carrito.estaVacio();
    }

    // ---------- Descuento y totales ----------

    public void seleccionarConvenio(Convenio nuevo) {
        this.convenio = nuevo == null ? convenioPredeterminado : nuevo;
    }

    public Convenio getConvenio() {
        return convenio;
    }

    public BigDecimal subtotal() {
        return carrito.getSubtotal();
    }

    public BigDecimal descuento() {
        return convenio.calcularDescuento(subtotal());
    }

    public BigDecimal total() {
        return subtotal().subtract(descuento());
    }

    // ---------- Pago ----------

    /**
     * Valida y deja seleccionado el método de pago. La validación es
     * POLIMÓRFICA: cada {@link MetodoPago} aplica sus propias reglas.
     */
    public void seleccionarPago(MetodoPago nuevoPago) {
        exigirVentaConProductos("Agrega al menos un producto o servicio antes de elegir el método de pago.");
        nuevoPago.procesar(total());
        this.pago = nuevoPago;
    }

    public MetodoPago getPago() {
        return pago;
    }

    // ---------- Citas ----------

    /** Citas que debe capturar el cajero según lo que hay en el carrito. */
    public Set<TipoCita> citasRequeridas() {
        return carrito.getCitasRequeridas();
    }

    // ---------- Cierre de venta ----------

    /**
     * Termina la venta: revisa todo, descuenta inventario, guarda citas y venta,
     * y deja el servicio listo para una venta nueva.
     *
     * @param atendio      usuario que cobra
     * @param citasNuevas  citas capturadas (una por cada tipo requerido)
     * @return la venta guardada
     */
    public Venta finalizarVenta(Usuario atendio, List<Cita> citasNuevas) {
        exigirVentaConProductos("Agrega al menos un producto o servicio antes de generar el ticket.");

        if (pago == null) {
            throw new NegocioException("Método de pago requerido",
                    "Selecciona y completa un método de pago antes de finalizar la venta.");
        }
        revalidarPago();
        validarCitasCompletas(citasNuevas);

        Map<String, Integer> aDescontar = new HashMap<>();
        for (Carrito.Entrada e : carrito.getEntradas()) {
            if (e.getItem().controlaInventario()) {
                aDescontar.put(e.getItem().getCodigo(), e.getCantidad());
            }
        }

        citas.validar(citasNuevas);
        inventario.descontar(aDescontar);

        LocalDateTime ahora = LocalDateTime.now();
        String folio = String.format("V-%05d", ventas.cargar().size() + 1);
        Venta venta = new Venta(folio, ahora.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                atendio.getNombre(), carrito.aLineasVenta(), convenio,
                subtotal(), descuento(), total(), pago);

        citas.registrar(citasNuevas, folio);
        ventas.agregar(venta);

        reiniciar();
        return venta;
    }

    /** Descarta la venta en curso sin guardar nada. */
    public void reiniciar() {
        carrito.vaciar();
        convenio = convenioPredeterminado;
        pago = null;
    }

    // ---------- Apoyo interno ----------

    private void exigirVentaConProductos(String mensaje) {
        if (carrito.estaVacio()) {
            throw new NegocioException("Venta vacía", mensaje);
        }
    }

    /** Si cambió el total después de elegir el pago (otro descuento, otro producto), se vuelve a validar. */
    private void revalidarPago() {
        try {
            pago.procesar(total());
        } catch (NegocioException e) {
            pago = null;
            throw new NegocioException("Pago desactualizado",
                    e.getMessage() + " El total cambió: vuelve a elegir el método de pago.");
        }
    }

    private void validarCitasCompletas(List<Cita> capturadas) {
        List<TipoCita> tiposCapturados = new ArrayList<>();
        capturadas.forEach(c -> tiposCapturados.add(c.getTipo()));
        for (TipoCita requerida : citasRequeridas()) {
            if (!tiposCapturados.contains(requerida)) {
                throw new NegocioException("Datos de la cita", "Falta capturar la cita de "
                        + (requerida == TipoCita.MEDICA ? "servicios médicos." : "estética."));
            }
        }
    }
}
