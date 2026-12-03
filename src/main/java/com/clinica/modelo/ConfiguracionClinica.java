package com.clinica.modelo;

import java.util.ArrayList;
import java.util.List;

/**
 * Datos configurables de la clínica que alimentan las listas desplegables
 * (médicos, horarios, tamaños) y los convenios de descuento.
 * Se guarda en {@code configuracion.json}.
 */
public class ConfiguracionClinica {

    private List<String> medicos = new ArrayList<>();
    private List<String> horarios = new ArrayList<>();
    private List<String> tamanos = new ArrayList<>();
    private List<Convenio> convenios = new ArrayList<>();

    public List<String> getMedicos() {
        return medicos;
    }

    public List<String> getHorarios() {
        return horarios;
    }

    public List<String> getTamanos() {
        return tamanos;
    }

    public List<Convenio> getConvenios() {
        return convenios;
    }
}
