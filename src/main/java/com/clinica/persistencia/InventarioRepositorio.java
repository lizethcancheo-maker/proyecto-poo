package com.clinica.persistencia;

import com.google.gson.reflect.TypeToken;
import java.nio.file.Path;
import java.util.Map;

/** Existencias de cada producto: {@code inventario.json} con la forma {"PROD-001": 12, ...}. */
public class InventarioRepositorio extends RepositorioJson<Map<String, Integer>> {

    public InventarioRepositorio(Path carpeta) {
        super(carpeta.resolve("inventario.json"), new TypeToken<Map<String, Integer>>() { }.getType());
    }

    @Override
    protected Map<String, Integer> valorInicial() {
        return DatosIniciales.inventario();
    }
}
