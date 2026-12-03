package com.clinica.modelo;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Venta ya terminada. Es el registro que se guarda en {@code ventas.json}.
 * Solo contiene datos (y getters); no calcula nada porque los cálculos ya se
 * hicieron en {@code VentaServicio} antes de crearla.
 */
public class Venta {

    private String folio;
    private String fechaHora;
    private String atendio;
    private List<LineaVenta> lineas = new ArrayList<>();
    private String convenio;
    private int porcentajeDescuento;
    private BigDecimal subtotal;
    private BigDecimal descuento;
    private BigDecimal total;
    private String metodoPago;
    private BigDecimal montoRecibido;
    private BigDecimal cambio;
    private String referencia;

    /** Constructor vacío requerido por Gson. */
    public Venta() {
    }

    public Venta(String folio, String fechaHora, String atendio, List<LineaVenta> lineas,
                 Convenio convenio, BigDecimal subtotal, BigDecimal descuento, BigDecimal total,
                 MetodoPago pago) {
        this.folio = folio;
        this.fechaHora = fechaHora;
        this.atendio = atendio;
        this.lineas = new ArrayList<>(lineas);
        this.convenio = convenio.getNombre();
        this.porcentajeDescuento = convenio.getPorcentaje();
        this.subtotal = subtotal;
        this.descuento = descuento;
        this.total = total;
        this.metodoPago = pago.getNombre();
        this.montoRecibido = pago.getMontoRecibido();
        this.cambio = pago.getCambio();
        this.referencia = pago.getReferencia();
    }

    public String getFolio() {
        return folio;
    }

    public String getFechaHora() {
        return fechaHora;
    }

    public String getAtendio() {
        return atendio;
    }

    public List<LineaVenta> getLineas() {
        return lineas;
    }

    public String getConvenio() {
        return convenio;
    }

    public int getPorcentajeDescuento() {
        return porcentajeDescuento;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public BigDecimal getDescuento() {
        return descuento;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public String getMetodoPago() {
        return metodoPago;
    }

    public BigDecimal getMontoRecibido() {
        return montoRecibido;
    }

    public BigDecimal getCambio() {
        return cambio;
    }

    public String getReferencia() {
        return referencia;
    }
}
