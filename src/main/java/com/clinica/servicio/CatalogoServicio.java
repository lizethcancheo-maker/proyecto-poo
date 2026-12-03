package com.clinica.servicio;

import com.clinica.modelo.ItemVendible;
import com.clinica.modelo.TipoItem;
import com.clinica.persistencia.CatalogoRepositorio;
import com.clinica.persistencia.ItemDto;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Consulta de productos y servicios, y alta de elementos nuevos.
 * El catálogo se carga una vez y se mantiene en memoria; cada alta también
 * se escribe en {@code catalogo.json}.
 */
public class CatalogoServicio {

    private final CatalogoRepositorio repositorio;
    private final Map<String, ItemVendible> items = new LinkedHashMap<>();

    public CatalogoServicio(CatalogoRepositorio repositorio) {
        this.repositorio = repositorio;
        repositorio.cargarItems().forEach(i -> items.put(i.getCodigo(), i));
    }

    public Optional<ItemVendible> buscarPorCodigo(String codigo) {
        return Optional.ofNullable(items.get(codigo));
    }

    public Optional<ItemVendible> buscarPorNombre(String nombre) {
        return items.values().stream().filter(i -> i.getNombre().equals(nombre)).findFirst();
    }

    /** Indica si ya existe un elemento con ese nombre (sin distinguir mayúsculas). */
    public boolean existeNombre(String nombre) {
        return items.values().stream().anyMatch(i -> i.getNombre().equalsIgnoreCase(nombre.trim()));
    }

    public List<ItemVendible> listar(TipoItem tipo) {
        return items.values().stream().filter(i -> i.getTipo() == tipo).toList();
    }

    public List<ItemVendible> listarTodo() {
        return Collections.unmodifiableList(List.copyOf(items.values()));
    }

    /** Siguiente código libre del tipo indicado: PROD-009, MED-005, EST-005... */
    public String siguienteCodigo(TipoItem tipo) {
        String prefijo = tipo.getPrefijo() + "-";
        int mayor = 0;
        for (String codigo : items.keySet()) {
            if (codigo.startsWith(prefijo)) {
                try {
                    mayor = Math.max(mayor, Integer.parseInt(codigo.substring(prefijo.length())));
                } catch (NumberFormatException e) {
                    // código con formato distinto: se ignora
                }
            }
        }
        return String.format("%s%03d", prefijo, mayor + 1);
    }

    /** Guarda el registro en catalogo.json y lo agrega al catálogo en memoria. */
    public ItemVendible registrar(ItemDto dto) {
        ItemVendible item = repositorio.crearItem(dto);
        repositorio.agregar(dto);
        items.put(item.getCodigo(), item);
        return item;
    }

    /** Quita el elemento de catalogo.json y del catálogo en memoria. */
    public void eliminar(String codigo) {
        repositorio.eliminar(codigo);
        items.remove(codigo);
    }
}
