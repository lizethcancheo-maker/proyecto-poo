package com.clinica.servicio;

import com.clinica.excepcion.NegocioException;
import com.clinica.modelo.Carrito;
import com.clinica.modelo.ItemVendible;
import com.clinica.modelo.TipoItem;
import com.clinica.persistencia.ImagenRepositorio;
import com.clinica.persistencia.ItemDto;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.List;

/**
 * Reglas de la sección "Administrar": dar de alta productos o servicios
 * nuevos (con su imagen y stock inicial) y reponer existencias.
 * Valida todo ANTES de escribir algo, para no dejar los JSON a medias.
 */
public class AdministracionServicio {

    /** Unidades de venta permitidas para un producto. */
    public static final List<String> UNIDADES = List.of("pieza", "kg");

    private final CatalogoServicio catalogo;
    private final InventarioServicio inventario;
    private final ImagenRepositorio imagenes;

    public AdministracionServicio(CatalogoServicio catalogo, InventarioServicio inventario,
                                  ImagenRepositorio imagenes) {
        this.catalogo = catalogo;
        this.inventario = inventario;
        this.imagenes = imagenes;
    }

    /**
     * Da de alta un producto o servicio.
     *
     * @param unidad        "pieza" o "kg" (solo se usa en productos)
     * @param stockInicial  existencias iniciales (solo se usa en productos)
     * @param imagenOrigen  imagen elegida por el usuario; puede ser null
     * @return el elemento ya guardado en catalogo.json
     */
    public ItemVendible registrarItem(TipoItem tipo, String nombre, BigDecimal precio, String unidad,
                                      int stockInicial, Path imagenOrigen) {
        String nombreLimpio = nombre == null ? "" : nombre.trim();
        if (tipo == null) {
            throw new NegocioException("Dato faltante", "Selecciona el tipo de producto o servicio.");
        }
        if (nombreLimpio.isEmpty()) {
            throw new NegocioException("Dato faltante", "Escribe el nombre.");
        }
        if (catalogo.existeNombre(nombreLimpio)) {
            throw new NegocioException("Nombre repetido", "Ya existe un elemento llamado \"" + nombreLimpio + "\".");
        }
        if (precio == null || precio.signum() <= 0) {
            throw new NegocioException("Precio inválido", "El precio debe ser mayor a cero.");
        }
        boolean esProducto = tipo == TipoItem.PRODUCTO;
        if (esProducto && (unidad == null || !UNIDADES.contains(unidad))) {
            throw new NegocioException("Dato faltante", "Selecciona la unidad de venta (pieza o kg).");
        }
        if (esProducto && stockInicial < 0) {
            throw new NegocioException("Stock inválido", "El stock inicial no puede ser negativo.");
        }

        String codigo = catalogo.siguienteCodigo(tipo);
        String archivoImagen = imagenOrigen == null ? null : imagenes.guardar(imagenOrigen, codigo);

        ItemDto dto = new ItemDto(codigo, tipo.name(), nombreLimpio, precio.toPlainString(),
                esProducto ? unidad : null, archivoImagen);
        ItemVendible item = catalogo.registrar(dto);
        if (esProducto) {
            inventario.establecer(codigo, stockInicial);
        }
        return item;
    }

    /** Suma existencias a un producto del catálogo. */
    public void reponerStock(String codigo, int cantidad) {
        ItemVendible item = catalogo.buscarPorCodigo(codigo)
                .orElseThrow(() -> new NegocioException("Producto no encontrado", "No existe el código " + codigo));
        if (!item.controlaInventario()) {
            throw new NegocioException("Sin inventario", "Los servicios no manejan existencias.");
        }
        inventario.agregarExistencias(codigo, cantidad);
    }

    /**
     * Revisa que un elemento se pueda dar de baja SIN borrar nada todavía.
     * El controlador la usa antes de pedir confirmación al usuario.
     *
     * @param carritoEnCurso carrito de la venta que está abierta (puede ser null)
     * @return el elemento que se eliminaría
     */
    public ItemVendible validarEliminacion(String codigo, Carrito carritoEnCurso) {
        if (codigo == null || codigo.isBlank()) {
            throw new NegocioException("Dato faltante", "Selecciona el producto o servicio a eliminar.");
        }
        ItemVendible item = catalogo.buscarPorCodigo(codigo)
                .orElseThrow(() -> new NegocioException("Elemento no encontrado", "No existe el código " + codigo));
        if (carritoEnCurso != null && carritoEnCurso.cantidadDe(codigo) > 0) {
            throw new NegocioException("Elemento en la venta",
                    "\"" + item.getNombre() + "\" está en la venta en curso. "
                            + "Quítalo del resumen de la venta antes de eliminarlo del catálogo.");
        }
        return item;
    }

    /**
     * Da de baja un producto o servicio: lo quita de catalogo.json y, si es
     * producto, también de inventario.json. El historial (ventas.json y
     * citas.json) se conserva intacto porque cada venta guarda su propia
     * "foto" de nombre y precio en {@code LineaVenta}.
     *
     * @return el elemento eliminado
     */
    public ItemVendible eliminarItem(String codigo, Carrito carritoEnCurso) {
        ItemVendible item = validarEliminacion(codigo, carritoEnCurso);
        catalogo.eliminar(codigo);
        if (item.controlaInventario()) {
            inventario.eliminar(codigo);
        }
        return item;
    }
}
