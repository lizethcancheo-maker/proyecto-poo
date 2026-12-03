package com.clinica.modelo;

import com.clinica.excepcion.NegocioException;

/**
 * Cita que se captura en los formularios de "Servicios Médicos" o "Estética".
 * Se guarda en {@code citas.json} cuando la venta se finaliza.
 */
public class Cita {

    private String id;
    private String fecha;
    private TipoCita tipo;
    private String cliente;
    private String mascota;
    private String medico;
    private String tamanoMascota;
    private String horario;
    private String folioVenta;

    /** Constructor vacío requerido por Gson. */
    public Cita() {
    }

    /**
     * Crea una cita a partir de lo escrito en el formulario.
     *
     * @param medico        solo aplica a citas médicas (null en estética)
     * @param tamanoMascota solo aplica a citas de estética (null en médicas)
     */
    public Cita(TipoCita tipo, String cliente, String mascota, String medico, String tamanoMascota, String horario) {
        this.tipo = tipo;
        this.cliente = limpiar(cliente);
        this.mascota = limpiar(mascota);
        this.medico = limpiar(medico);
        this.tamanoMascota = limpiar(tamanoMascota);
        this.horario = limpiar(horario);
    }

    private static String limpiar(String texto) {
        return texto == null ? "" : texto.trim();
    }

    /** Revisa que no falte ningún dato obligatorio de la cita. */
    public void validar() {
        String formulario = tipo == TipoCita.MEDICA ? "servicios médicos" : "estética";
        if (cliente.isEmpty() || mascota.isEmpty()) {
            throw new NegocioException("Datos de la cita",
                    "Captura el nombre del cliente y de la mascota en el formulario de " + formulario + ".");
        }
        if (tipo == TipoCita.MEDICA && medico.isEmpty()) {
            throw new NegocioException("Datos de la cita", "Selecciona el médico para la cita.");
        }
        if (tipo == TipoCita.ESTETICA && tamanoMascota.isEmpty()) {
            throw new NegocioException("Datos de la cita", "Selecciona el tamaño de la mascota.");
        }
        if (horario.isEmpty()) {
            throw new NegocioException("Datos de la cita", "Selecciona el horario de la cita.");
        }
    }

    /**
     * Clave que identifica el "espacio de agenda" ocupado. Dos citas con la
     * misma clave se empalman: mismo día y horario con el mismo médico, o mismo
     * día y horario en estética (se asume una sola estación de estética).
     */
    public String claveAgenda() {
        return tipo + "|" + fecha + "|" + (tipo == TipoCita.MEDICA ? medico : "") + "|" + horario;
    }

    public void asignarRegistro(String id, String fecha, String folioVenta) {
        this.id = id;
        this.fecha = fecha;
        this.folioVenta = folioVenta;
    }

    public String getId() {
        return id;
    }

    public String getFecha() {
        return fecha;
    }

    public TipoCita getTipo() {
        return tipo;
    }

    public String getCliente() {
        return cliente;
    }

    public String getMascota() {
        return mascota;
    }

    public String getMedico() {
        return medico;
    }

    public String getTamanoMascota() {
        return tamanoMascota;
    }

    public String getHorario() {
        return horario;
    }

    public String getFolioVenta() {
        return folioVenta;
    }
}
