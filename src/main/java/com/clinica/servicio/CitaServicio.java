package com.clinica.servicio;

import com.clinica.excepcion.NegocioException;
import com.clinica.modelo.Cita;
import com.clinica.persistencia.CitaRepositorio;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Reglas de la agenda: datos completos y que no se empalmen dos citas. */
public class CitaServicio {

    private final CitaRepositorio repositorio;

    public CitaServicio(CitaRepositorio repositorio) {
        this.repositorio = repositorio;
    }

    /**
     * Revisa una lista de citas nuevas sin guardarlas todavía.
     * Detecta empalmes contra la agenda guardada y entre las propias citas nuevas.
     */
    public void validar(List<Cita> nuevas) {
        String hoy = LocalDate.now().toString();
        Set<String> ocupadas = new HashSet<>();
        for (Cita existente : repositorio.cargar()) {
            ocupadas.add(existente.claveAgenda());
        }
        for (Cita cita : nuevas) {
            cita.validar();
            cita.asignarRegistro(null, hoy, null);
            if (!ocupadas.add(cita.claveAgenda())) {
                throw new NegocioException("Horario ocupado",
                        "Ya existe una cita para hoy en el horario " + cita.getHorario()
                                + (cita.getMedico().isEmpty() ? "" : " con " + cita.getMedico())
                                + ". Elige otro horario.");
            }
        }
    }

    /** Asigna folio a cada cita y la guarda en {@code citas.json}. */
    public void registrar(List<Cita> nuevas, String folioVenta) {
        int consecutivo = repositorio.cargar().size();
        String hoy = LocalDate.now().toString();
        List<Cita> guardar = new ArrayList<>();
        for (Cita cita : nuevas) {
            consecutivo++;
            cita.asignarRegistro(String.format("C-%05d", consecutivo), hoy, folioVenta);
            guardar.add(cita);
        }
        repositorio.agregar(guardar);
    }
}
