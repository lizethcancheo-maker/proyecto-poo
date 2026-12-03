package com.clinica.persistencia;

import com.clinica.modelo.Venta;
import com.google.gson.reflect.TypeToken;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Historial de ventas terminadas: {@code ventas.json}. */
public class VentaRepositorio extends RepositorioJson<List<Venta>> {

    public VentaRepositorio(Path carpeta) {
        super(carpeta.resolve("ventas.json"), new TypeToken<List<Venta>>() { }.getType());
    }

    @Override
    protected List<Venta> valorInicial() {
        return new ArrayList<>();
    }

    /** Agrega una venta al final del historial. */
    public void agregar(Venta venta) {
        List<Venta> ventas = new ArrayList<>(cargar());
        ventas.add(venta);
        guardar(ventas);
    }
}
