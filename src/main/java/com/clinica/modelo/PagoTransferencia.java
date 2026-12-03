package com.clinica.modelo;

import com.clinica.excepcion.NegocioException;
import java.math.BigDecimal;
import java.util.Map;

/** Pago por transferencia electrónica: se exige el folio o referencia del movimiento. */
public class PagoTransferencia extends MetodoPago {

    private final String folio;

    public PagoTransferencia(String folio) {
        this.folio = folio == null ? "" : folio.trim();
    }

    @Override
    public String getNombre() {
        return "Transferencia electrónica";
    }

    @Override
    protected void validar(BigDecimal total) {
        if (folio.isEmpty()) {
            throw new NegocioException("Dato faltante",
                    "Debes ingresar una referencia o folio para confirmar la transferencia.");
        }
    }

    @Override
    protected void registrar(BigDecimal total) {
        super.registrar(total);
        setReferencia(folio);
    }

    @Override
    public Map<String, String> getDetalle() {
        Map<String, String> detalle = super.getDetalle();
        detalle.put("Folio/Referencia", folio);
        return detalle;
    }
}
