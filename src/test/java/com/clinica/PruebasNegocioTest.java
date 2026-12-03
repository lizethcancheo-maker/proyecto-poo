package com.clinica;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.clinica.excepcion.NegocioException;
import com.clinica.modelo.Cita;
import com.clinica.modelo.ItemVendible;
import com.clinica.modelo.PagoEfectivo;
import com.clinica.modelo.PagoTarjeta;
import com.clinica.modelo.PagoTransferencia;
import com.clinica.modelo.Producto;
import com.clinica.modelo.Servicio;
import com.clinica.modelo.ServicioMedico;
import com.clinica.modelo.TipoCita;
import com.clinica.modelo.Usuario;
import com.clinica.modelo.Venta;
import com.clinica.servicio.ContextoAplicacion;
import com.clinica.servicio.VentaServicio;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Pruebas de las reglas de negocio con archivos JSON en una carpeta temporal. */
class PruebasNegocioTest {

    private ContextoAplicacion nuevoContexto() throws IOException {
        return new ContextoAplicacion(Files.createTempDirectory("clinica-test"));
    }

    private static BigDecimal d(String valor) {
        return new BigDecimal(valor);
    }

    @Test
    void seCreanLosJsonIniciales() throws IOException {
        Path carpeta = Files.createTempDirectory("clinica-test");
        new ContextoAplicacion(carpeta);
        for (String nombre : List.of("catalogo.json", "inventario.json", "usuarios.json", "configuracion.json")) {
            assertTrue(Files.exists(carpeta.resolve(nombre)), "Falta " + nombre);
        }
    }

    @Test
    void loginCorrectoEIncorrecto() throws IOException {
        ContextoAplicacion ctx = nuevoContexto();
        Usuario u = ctx.getAutenticacion().autenticar("admin", "1234");
        assertEquals("Administrador", u.getNombre());
        assertThrows(NegocioException.class, () -> ctx.getAutenticacion().autenticar("admin", "mal"));
        assertThrows(NegocioException.class, () -> ctx.getAutenticacion().autenticar("otro", "1234"));
    }

    @Test
    void catalogoCreaLaSubclaseCorrecta() throws IOException {
        ContextoAplicacion ctx = nuevoContexto();
        ItemVendible producto = ctx.getCatalogo().buscarPorCodigo("PROD-001").orElseThrow();
        ItemVendible servicio = ctx.getCatalogo().buscarPorCodigo("MED-001").orElseThrow();
        assertTrue(producto instanceof Producto);
        assertTrue(servicio instanceof ServicioMedico && servicio instanceof Servicio);
        // Polimorfismo: misma llamada, respuestas distintas según la subclase
        assertTrue(producto.controlaInventario());
        assertFalse(servicio.controlaInventario());
        assertTrue(producto.getTipoCitaRequerida().isEmpty());
        assertEquals(TipoCita.MEDICA, servicio.getTipoCitaRequerida().orElseThrow());
        assertEquals("kg", ctx.getCatalogo().buscarPorCodigo("PROD-002").orElseThrow().getUnidadMedida());
    }

    @Test
    void totalesYDescuentoPorConvenio() throws IOException {
        ContextoAplicacion ctx = nuevoContexto();
        VentaServicio venta = ctx.nuevaVenta();
        venta.agregar("PROD-001");           // 899.00
        venta.agregar("PROD-003");           // 75.00
        venta.agregar("PROD-003");           // 75.00
        assertEquals(d("1049.00"), venta.subtotal());
        assertEquals(d("1049.00"), venta.total());

        venta.seleccionarConvenio(ctx.getConfiguracion().getConvenios().get(1)); // 10 %
        assertEquals(d("104.90"), venta.descuento());
        assertEquals(d("944.10"), venta.total());
    }

    @Test
    void stockSeApartaEnElCarritoYSeRecuperaAlQuitar() throws IOException {
        ContextoAplicacion ctx = nuevoContexto();
        VentaServicio venta = ctx.nuevaVenta();
        assertEquals(3, venta.stockDisponible("PROD-007"));
        venta.agregar("PROD-007");
        venta.agregar("PROD-007");
        venta.agregar("PROD-007");
        assertEquals(0, venta.stockDisponible("PROD-007"));
        NegocioException e = assertThrows(NegocioException.class, () -> venta.agregar("PROD-007"));
        assertEquals("Sin stock", e.getTitulo());
        venta.quitar("PROD-007");
        assertEquals(1, venta.stockDisponible("PROD-007"));
    }

    @Test
    void pagoEnEfectivoCalculaCambioYRechazaMontoInsuficiente() throws IOException {
        VentaServicio venta = nuevoContexto().nuevaVenta();
        venta.agregar("PROD-004");           // 50.00
        assertThrows(NegocioException.class, () -> venta.seleccionarPago(new PagoEfectivo(d("49.99"))));
        PagoEfectivo pago = new PagoEfectivo(d("100.00"));
        venta.seleccionarPago(pago);
        assertEquals(d("50.00"), pago.getCambio());
        assertTrue(pago.getDetalle().containsKey("Cambio"));
    }

    @Test
    void transferenciaExigeFolio() throws IOException {
        VentaServicio venta = nuevoContexto().nuevaVenta();
        venta.agregar("PROD-004");
        assertThrows(NegocioException.class, () -> venta.seleccionarPago(new PagoTransferencia("  ")));
        venta.seleccionarPago(new PagoTransferencia("ABC123"));
        assertEquals("ABC123", venta.getPago().getReferencia());
    }

    @Test
    void finalizarVentaGuardaVentaYDescuentaInventarioEnJson() throws IOException {
        Path carpeta = Files.createTempDirectory("clinica-test");
        ContextoAplicacion ctx = new ContextoAplicacion(carpeta);
        VentaServicio venta = ctx.nuevaVenta();
        venta.agregar("PROD-001");
        venta.agregar("PROD-001");
        venta.seleccionarPago(new PagoTarjeta(true));

        Venta terminada = venta.finalizarVenta(ctx.getUsuarioActual() != null ? ctx.getUsuarioActual()
                : ctx.getAutenticacion().autenticar("admin", "1234"), List.of());

        assertEquals("V-00001", terminada.getFolio());
        assertEquals(d("1798.00"), terminada.getTotal());
        assertTrue(venta.estaVacia());

        // Un contexto nuevo (como al reabrir el programa) lee el stock ya descontado
        VentaServicio otra = new ContextoAplicacion(carpeta).nuevaVenta();
        assertEquals(10, otra.stockDisponible("PROD-001"));
        String ventasJson = Files.readString(carpeta.resolve("ventas.json"));
        assertTrue(ventasJson.contains("V-00001") && ventasJson.contains("Tarjeta débito/crédito"));
    }

    @Test
    void sinPagoNoSeFinalizaLaVenta() throws IOException {
        ContextoAplicacion ctx = nuevoContexto();
        VentaServicio venta = ctx.nuevaVenta();
        venta.agregar("PROD-004");
        Usuario u = ctx.getAutenticacion().autenticar("admin", "1234");
        assertThrows(NegocioException.class, () -> venta.finalizarVenta(u, List.of()));
    }

    @Test
    void cambiarDescuentoInvalidaUnPagoEnEfectivoInsuficiente() throws IOException {
        ContextoAplicacion ctx = nuevoContexto();
        VentaServicio venta = ctx.nuevaVenta();
        venta.agregar("PROD-001");           // 899.00
        venta.seleccionarConvenio(ctx.getConfiguracion().getConvenios().get(2)); // 15 % -> 764.15
        venta.seleccionarPago(new PagoEfectivo(d("764.15")));
        venta.seleccionarConvenio(ctx.getConfiguracion().getConvenios().get(0)); // sin descuento -> 899.00
        Usuario u = ctx.getAutenticacion().autenticar("admin", "1234");
        NegocioException e = assertThrows(NegocioException.class, () -> venta.finalizarVenta(u, List.of()));
        assertEquals("Pago desactualizado", e.getTitulo());
    }

    @Test
    void serviciosExigenCitaCompletaYSeGuardaEnAgenda() throws IOException {
        Path carpeta = Files.createTempDirectory("clinica-test");
        ContextoAplicacion ctx = new ContextoAplicacion(carpeta);
        Usuario u = ctx.getAutenticacion().autenticar("admin", "1234");
        VentaServicio venta = ctx.nuevaVenta();
        venta.agregar("MED-001");
        venta.seleccionarPago(new PagoTarjeta(true));
        assertEquals(java.util.Set.of(TipoCita.MEDICA), venta.citasRequeridas());

        // Sin cita capturada
        assertThrows(NegocioException.class, () -> venta.finalizarVenta(u, List.of()));
        // Cita incompleta (falta médico)
        Cita incompleta = new Cita(TipoCita.MEDICA, "Ana", "Luna", null, null, "09:00 - 10:00");
        assertThrows(NegocioException.class, () -> venta.finalizarVenta(u, List.of(incompleta)));

        Cita buena = new Cita(TipoCita.MEDICA, "Ana", "Luna", "Dra. Ana Torres", null, "09:00 - 10:00");
        venta.finalizarVenta(u, List.of(buena));
        assertTrue(Files.readString(carpeta.resolve("citas.json")).contains("Luna"));

        // Mismo médico y horario el mismo día: se empalma
        VentaServicio segunda = ctx.nuevaVenta();
        segunda.agregar("MED-002");
        segunda.seleccionarPago(new PagoTarjeta(true));
        Cita empalmada = new Cita(TipoCita.MEDICA, "Beto", "Rex", "Dra. Ana Torres", null, "09:00 - 10:00");
        NegocioException e = assertThrows(NegocioException.class, () -> segunda.finalizarVenta(u, List.of(empalmada)));
        assertEquals("Horario ocupado", e.getTitulo());
        // Con otro médico sí se puede
        Cita otroMedico = new Cita(TipoCita.MEDICA, "Beto", "Rex", "Dr. Luis Herrera", null, "09:00 - 10:00");
        segunda.finalizarVenta(u, List.of(otroMedico));
    }
}
