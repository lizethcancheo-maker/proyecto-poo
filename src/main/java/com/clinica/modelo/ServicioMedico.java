package com.clinica.modelo;

import java.math.BigDecimal;

/** Servicio de la clínica (consulta, vacuna, desparasitación, limpieza dental). */
public class ServicioMedico extends Servicio {

    public ServicioMedico(String codigo, String nombre, BigDecimal precio, String imagen) {
        super(codigo, nombre, precio, imagen);
    }

    @Override
    public TipoItem getTipo() {
        return TipoItem.SERVICIO_MEDICO;
    }

    @Override
    public String getCategoria() {
        return "Servicio médico";
    }

    @Override
    public TipoCita getTipoCita() {
        return TipoCita.MEDICA;
    }
}
