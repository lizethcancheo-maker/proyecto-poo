package com.clinica;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.clinica.excepcion.NegocioException;
import com.clinica.modelo.Carrito;
import com.clinica.modelo.Cita;
import com.clinica.modelo.ItemVendible;
import com.clinica.modelo.PagoTarjeta;
import com.clinica.modelo.TipoCita;
import com.clinica.modelo.TipoItem;
import com.clinica.modelo.Usuario;
import com.clinica.servicio.AdministracionServicio;
import com.clinica.servicio.ContextoAplicacion;
import com.clinica.servicio.VentaServicio;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Pruebas de la sección Administrar (alta de productos, imágenes y existencias). */
class PruebasAdministracionTest {

    private Path datos;
    private Path imagenes;
    private Path origen;

    private AdministracionServicio preparar() throws IOException {
        datos = Files.createTempDirectory("clinica-datos");
        imagenes = Files.createTempDirectory("clinica-imagenes");
        origen = Files.createTempFile("foto", ".PNG");
        Files.writeString(origen, "imagen-de-prueba");
        return new ContextoAplicacion(datos, imagenes).getAdministracion();
    }

    @Test
    void productoNuevoSeGuardaEnJsonConStockEImagen() throws IOException {
        AdministracionServicio admin = preparar();
        ItemVendible item = admin.registrarItem(TipoItem.PRODUCTO, "Cama para perro",
                new BigDecimal("350.00"), "pieza", 4, origen);

        assertEquals("PROD-009", item.getCodigo());
        assertEquals("prod-009.png", item.getImagen());
        assertTrue(Files.exists(imagenes.resolve("prod-009.png")));
        assertTrue(Files.readString(datos.resolve("catalogo.json")).contains("Cama para perro"));

        // Un contexto nuevo (como al reabrir el programa) ya ve el producto y su stock
        ContextoAplicacion reabierto = new ContextoAplicacion(datos, imagenes);
        assertTrue(reabierto.getCatalogo().buscarPorCodigo("PROD-009").isPresent());
        assertEquals(4, reabierto.nuevaVenta().stockDisponible("PROD-009"));
    }

    @Test
    void servicioNuevoNoLlevaStockYRecibeSuCodigo() throws IOException {
        AdministracionServicio admin = preparar();
        ItemVendible item = admin.registrarItem(TipoItem.SERVICIO_MEDICO, "Radiografía",
                new BigDecimal("700"), null, 0, null);
        assertEquals("MED-005", item.getCodigo());
        assertTrue(!item.controlaInventario());
    }

    @Test
    void productoNuevoSePuedeVenderYAgotar() throws IOException {
        Path d = Files.createTempDirectory("clinica-datos");
        ContextoAplicacion ctx = new ContextoAplicacion(d, Files.createTempDirectory("img"));
        ctx.getAdministracion().registrarItem(TipoItem.PRODUCTO, "Pelota", new BigDecimal("40"), "pieza", 1, null);
        VentaServicio venta = ctx.nuevaVenta();
        venta.agregar("PROD-009");
        assertThrows(NegocioException.class, () -> venta.agregar("PROD-009"));
    }

    @Test
    void validacionesDelAlta() throws IOException {
        AdministracionServicio admin = preparar();
        BigDecimal precio = new BigDecimal("10");
        assertThrows(NegocioException.class, () -> admin.registrarItem(TipoItem.PRODUCTO, " ", precio, "pieza", 1, null));
        assertThrows(NegocioException.class, () -> admin.registrarItem(TipoItem.PRODUCTO, "Collar ajustable", precio, "pieza", 1, null));
        assertThrows(NegocioException.class, () -> admin.registrarItem(TipoItem.PRODUCTO, "X", BigDecimal.ZERO, "pieza", 1, null));
        assertThrows(NegocioException.class, () -> admin.registrarItem(TipoItem.PRODUCTO, "X", precio, null, 1, null));
        assertThrows(NegocioException.class, () -> admin.registrarItem(TipoItem.PRODUCTO, "X", precio, "pieza", -1, null));
        Path texto = Files.createTempFile("nota", ".txt");
        assertThrows(NegocioException.class, () -> admin.registrarItem(TipoItem.PRODUCTO, "X", precio, "pieza", 1, texto));
    }

    @Test
    void reponerStockSumaYSePersiste() throws IOException {
        AdministracionServicio admin = preparar();
        admin.reponerStock("PROD-007", 5);       // tenía 3
        assertEquals(8, new ContextoAplicacion(datos, imagenes).nuevaVenta().stockDisponible("PROD-007"));
        assertThrows(NegocioException.class, () -> admin.reponerStock("PROD-007", 0));
        assertThrows(NegocioException.class, () -> admin.reponerStock("MED-001", 2));
    }

    // ---------- Eliminar productos y servicios ----------

    @Test
    void eliminarProductoLoQuitaDeCatalogoEInventario() throws IOException {
        AdministracionServicio admin = preparar();
        assertTrue(Files.readString(datos.resolve("inventario.json")).contains("\"PROD-003\""));

        ItemVendible eliminado = admin.eliminarItem("PROD-003", new Carrito());

        assertEquals("Collar ajustable", eliminado.getNombre());
        assertFalse(Files.readString(datos.resolve("catalogo.json")).contains("\"PROD-003\""));
        assertFalse(Files.readString(datos.resolve("inventario.json")).contains("\"PROD-003\""));
        // Los demás elementos siguen igual
        assertTrue(Files.readString(datos.resolve("catalogo.json")).contains("\"PROD-004\""));
        assertTrue(Files.readString(datos.resolve("inventario.json")).contains("\"PROD-004\""));

        // Un contexto nuevo (como al reabrir el programa) ya no lo ve ni lo puede vender
        ContextoAplicacion reabierto = new ContextoAplicacion(datos, imagenes);
        assertTrue(reabierto.getCatalogo().buscarPorCodigo("PROD-003").isEmpty());
        assertEquals(15, reabierto.getCatalogo().listarTodo().size());
        assertEquals(6, reabierto.nuevaVenta().stockDisponible("PROD-004"));
        NegocioException e = assertThrows(NegocioException.class, () -> reabierto.nuevaVenta().agregar("PROD-003"));
        assertEquals("Elemento no encontrado", e.getTitulo());
    }

    @Test
    void eliminarServicioLoQuitaDelCatalogoSinTocarInventario() throws IOException {
        AdministracionServicio admin = preparar();
        String inventarioAntes = Files.readString(datos.resolve("inventario.json"));

        admin.eliminarItem("EST-002", new Carrito());

        assertFalse(Files.readString(datos.resolve("catalogo.json")).contains("\"EST-002\""));
        assertEquals(inventarioAntes, Files.readString(datos.resolve("inventario.json")));
        assertTrue(new ContextoAplicacion(datos, imagenes).getCatalogo().buscarPorCodigo("EST-002").isEmpty());
    }

    @Test
    void elementoAgregadoDesdeAdministrarTambienSePuedeEliminar() throws IOException {
        AdministracionServicio admin = preparar();
        admin.registrarItem(TipoItem.PRODUCTO, "Pelota", new BigDecimal("40"), "pieza", 3, null);
        admin.eliminarItem("PROD-009", new Carrito());

        assertFalse(Files.readString(datos.resolve("catalogo.json")).contains("Pelota"));
        assertFalse(Files.readString(datos.resolve("inventario.json")).contains("\"PROD-009\""));
        assertThrows(NegocioException.class, () -> admin.eliminarItem("PROD-009", new Carrito()));
        assertThrows(NegocioException.class, () -> admin.eliminarItem(null, new Carrito()));
    }

    @Test
    void noSePuedeEliminarSiEstaEnElCarrito() throws IOException {
        Path d = Files.createTempDirectory("clinica-datos");
        ContextoAplicacion ctx = new ContextoAplicacion(d, Files.createTempDirectory("img"));
        VentaServicio venta = ctx.nuevaVenta();
        venta.agregar("PROD-001");
        venta.agregar("MED-001");

        NegocioException e = assertThrows(NegocioException.class,
                () -> ctx.getAdministracion().eliminarItem("PROD-001", venta.getCarrito()));
        assertEquals("Elemento en la venta", e.getTitulo());
        assertThrows(NegocioException.class,
                () -> ctx.getAdministracion().eliminarItem("MED-001", venta.getCarrito()));
        // No se borró nada
        assertTrue(Files.readString(d.resolve("catalogo.json")).contains("\"PROD-001\""));
        assertTrue(Files.readString(d.resolve("inventario.json")).contains("\"PROD-001\""));

        // Al quitarlo del carrito ya se puede eliminar
        venta.quitar("PROD-001");
        ctx.getAdministracion().eliminarItem("PROD-001", venta.getCarrito());
        assertTrue(ctx.getCatalogo().buscarPorCodigo("PROD-001").isEmpty());
    }

    @Test
    void eliminarNoRompeElHistorialDeVentasNiCitas() throws IOException {
        Path d = Files.createTempDirectory("clinica-datos");
        Path img = Files.createTempDirectory("img");
        ContextoAplicacion ctx = new ContextoAplicacion(d, img);
        Usuario u = ctx.getAutenticacion().autenticar("admin", "1234");

        VentaServicio venta = ctx.nuevaVenta();
        venta.agregar("PROD-006");
        venta.agregar("MED-001");
        venta.seleccionarPago(new PagoTarjeta(true));
        venta.finalizarVenta(u, List.of(
                new Cita(TipoCita.MEDICA, "Ana", "Luna", "Dra. Ana Torres", null, "09:00 - 10:00")));

        String ventasAntes = Files.readString(d.resolve("ventas.json"));
        String citasAntes = Files.readString(d.resolve("citas.json"));

        ctx.getAdministracion().eliminarItem("PROD-006", venta.getCarrito());
        ctx.getAdministracion().eliminarItem("MED-001", venta.getCarrito());

        // El historial queda exactamente igual
        assertEquals(ventasAntes, Files.readString(d.resolve("ventas.json")));
        assertEquals(citasAntes, Files.readString(d.resolve("citas.json")));
        assertTrue(ventasAntes.contains("Shampoo dermatológico") && ventasAntes.contains("Consulta General"));

        // Al reabrir, el historial se sigue leyendo y se pueden registrar ventas nuevas
        ContextoAplicacion reabierto = new ContextoAplicacion(d, img);
        VentaServicio otra = reabierto.nuevaVenta();
        otra.agregar("PROD-004");
        otra.seleccionarPago(new PagoTarjeta(true));
        assertEquals("V-00002", otra.finalizarVenta(u, List.of()).getFolio());
        assertTrue(Files.readString(d.resolve("ventas.json")).contains("Shampoo dermatológico"));
    }
}
