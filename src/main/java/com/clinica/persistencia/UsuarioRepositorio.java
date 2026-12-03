package com.clinica.persistencia;

import com.clinica.modelo.Usuario;
import com.google.gson.reflect.TypeToken;
import java.nio.file.Path;
import java.util.List;

/** Usuarios del sistema: {@code usuarios.json}. */
public class UsuarioRepositorio extends RepositorioJson<List<Usuario>> {

    public UsuarioRepositorio(Path carpeta) {
        super(carpeta.resolve("usuarios.json"), new TypeToken<List<Usuario>>() { }.getType());
    }

    @Override
    protected List<Usuario> valorInicial() {
        return DatosIniciales.usuarios();
    }
}
