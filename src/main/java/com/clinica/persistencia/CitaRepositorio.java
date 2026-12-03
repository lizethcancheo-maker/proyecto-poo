package com.clinica.persistencia;

import com.clinica.modelo.Cita;
import com.google.gson.reflect.TypeToken;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Agenda de citas médicas y de estética: {@code citas.json}. */
public class CitaRepositorio extends RepositorioJson<List<Cita>> {

    public CitaRepositorio(Path carpeta) {
        super(carpeta.resolve("citas.json"), new TypeToken<List<Cita>>() { }.getType());
    }

    @Override
    protected List<Cita> valorInicial() {
        return new ArrayList<>();
    }

    public void agregar(List<Cita> nuevas) {
        List<Cita> citas = new ArrayList<>(cargar());
        citas.addAll(nuevas);
        guardar(citas);
    }
}
