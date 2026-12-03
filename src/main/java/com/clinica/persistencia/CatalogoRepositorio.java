package com.clinica.persistencia;

import com.clinica.excepcion.PersistenciaException;
import com.clinica.modelo.ItemVendible;
import com.clinica.modelo.Producto;
import com.clinica.modelo.ServicioEstetico;
import com.clinica.modelo.ServicioMedico;
import com.clinica.modelo.TipoItem;
import com.google.gson.reflect.TypeToken;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Lee {@code catalogo.json} y convierte cada registro en el objeto correcto
 * (Producto, ServicioMedico o ServicioEstetico). El método {@link #crearItem}
 * funciona como una pequeña "fábrica": el JSON dice el tipo y aquí se decide
 * qué subclase construir.
 */
public class CatalogoRepositorio extends RepositorioJson<List<ItemDto>> {

    public CatalogoRepositorio(Path carpeta) {
        super(carpeta.resolve("catalogo.json"), new TypeToken<List<ItemDto>>() { }.getType());
    }

    @Override
    protected List<ItemDto> valorInicial() {
        return DatosIniciales.catalogo();
    }

    /** Devuelve todo el catálogo como objetos del modelo, en el orden del archivo. */
    public List<ItemVendible> cargarItems() {
        List<ItemVendible> items = new ArrayList<>();
        for (ItemDto dto : cargar()) {
            items.add(crearItem(dto));
        }
        return items;
    }

    /** Convierte un registro del JSON en el objeto del modelo que le corresponde. */
    public ItemVendible crearItem(ItemDto dto) {
        try {
            return switch (TipoItem.valueOf(dto.tipo)) {
                case PRODUCTO -> new Producto(dto.codigo, dto.nombre, dto.precio, dto.imagen, dto.unidad);
                case SERVICIO_MEDICO -> new ServicioMedico(dto.codigo, dto.nombre, dto.precio, dto.imagen);
                case SERVICIO_ESTETICO -> new ServicioEstetico(dto.codigo, dto.nombre, dto.precio, dto.imagen);
            };
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new PersistenciaException("Registro inválido en catalogo.json (código " + dto.codigo + ")", e);
        }
    }

    /** Agrega un registro nuevo al final de {@code catalogo.json}. */
    public void agregar(ItemDto dto) {
        List<ItemDto> registros = new ArrayList<>(cargar());
        registros.add(dto);
        guardar(registros);
    }

    /**
     * Quita de {@code catalogo.json} el registro con el código indicado.
     * Solo toca este archivo: ventas.json y citas.json no se modifican.
     *
     * @return true si el registro existía y se eliminó
     */
    public boolean eliminar(String codigo) {
        List<ItemDto> registros = new ArrayList<>(cargar());
        boolean eliminado = registros.removeIf(r -> codigo.equals(r.codigo));
        if (eliminado) {
            guardar(registros);
        }
        return eliminado;
    }
}
