package com.clinica.persistencia;

import com.clinica.modelo.ConfiguracionClinica;
import java.nio.file.Path;

/** Médicos, horarios, tamaños y convenios: {@code configuracion.json}. */
public class ConfiguracionRepositorio extends RepositorioJson<ConfiguracionClinica> {

    public ConfiguracionRepositorio(Path carpeta) {
        super(carpeta.resolve("configuracion.json"), ConfiguracionClinica.class);
    }

    @Override
    protected ConfiguracionClinica valorInicial() {
        return DatosIniciales.configuracion();
    }
}
