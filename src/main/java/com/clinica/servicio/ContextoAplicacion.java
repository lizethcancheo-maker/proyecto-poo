package com.clinica.servicio;

import com.clinica.modelo.ConfiguracionClinica;
import com.clinica.modelo.Convenio;
import com.clinica.modelo.Usuario;
import com.clinica.persistencia.CatalogoRepositorio;
import com.clinica.persistencia.CitaRepositorio;
import com.clinica.persistencia.ConfiguracionRepositorio;
import com.clinica.persistencia.ImagenRepositorio;
import com.clinica.persistencia.InventarioRepositorio;
import com.clinica.persistencia.UsuarioRepositorio;
import com.clinica.persistencia.VentaRepositorio;
import java.nio.file.Path;

/**
 * "Punto de armado" de la aplicación: crea los repositorios, los servicios y
 * los conecta entre sí (inyección de dependencias hecha a mano). Los
 * controladores piden aquí lo que necesitan en lugar de crear objetos por su
 * cuenta, así quedan desacoplados de la persistencia.
 * <p>
 * La carpeta de datos es {@code datos/} junto al proyecto; se puede cambiar
 * con {@code -Dclinica.datos=ruta}.
 */
public class ContextoAplicacion {

    private static ContextoAplicacion instancia;

    private final ConfiguracionClinica configuracion;
    private final AutenticacionServicio autenticacion;
    private final CatalogoServicio catalogo;
    private final InventarioServicio inventario;
    private final CitaServicio citas;
    private final VentaRepositorio ventas;
    private final ImagenRepositorio imagenes;
    private final AdministracionServicio administracion;
    private Usuario usuarioActual;

    /** Usa la carpeta de imágenes del proyecto (o la indicada con {@code -Dclinica.imagenes=ruta}). */
    public ContextoAplicacion(Path carpetaDatos) {
        this(carpetaDatos, Path.of(System.getProperty("clinica.imagenes",
                "src/main/resources/com/clinica/imagenes")));
    }

    public ContextoAplicacion(Path carpetaDatos, Path carpetaImagenes) {
        UsuarioRepositorio usuarioRepo = new UsuarioRepositorio(carpetaDatos);
        CitaRepositorio citaRepo = new CitaRepositorio(carpetaDatos);

        this.configuracion = new ConfiguracionRepositorio(carpetaDatos).cargar();
        this.autenticacion = new AutenticacionServicio(usuarioRepo);
        this.catalogo = new CatalogoServicio(new CatalogoRepositorio(carpetaDatos));
        this.inventario = new InventarioServicio(new InventarioRepositorio(carpetaDatos));
        this.citas = new CitaServicio(citaRepo);
        this.ventas = new VentaRepositorio(carpetaDatos);
        this.imagenes = new ImagenRepositorio(carpetaImagenes);
        this.administracion = new AdministracionServicio(catalogo, inventario, imagenes);

        // Leer una vez cada archivo hace que, si faltan, se creen con sus datos iniciales.
        usuarioRepo.cargar();
        citaRepo.cargar();
        ventas.cargar();
    }

    /** Contexto compartido por toda la aplicación (se crea la primera vez que se pide). */
    public static synchronized ContextoAplicacion obtener() {
        if (instancia == null) {
            instancia = new ContextoAplicacion(Path.of(System.getProperty("clinica.datos", "datos")));
        }
        return instancia;
    }

    /** Una venta nueva y vacía (cada pantalla de venta trabaja con la suya). */
    public VentaServicio nuevaVenta() {
        Convenio sinDescuento = configuracion.getConvenios().stream()
                .filter(c -> c.getPorcentaje() == 0).findFirst()
                .orElse(new Convenio("SIN", "Sin descuento", 0));
        return new VentaServicio(catalogo, inventario, citas, ventas, sinDescuento);
    }

    public AdministracionServicio getAdministracion() {
        return administracion;
    }

    /** Carpeta donde están (y donde se guardan) las imágenes de los productos. */
    public Path getCarpetaImagenes() {
        return imagenes.getCarpeta();
    }

    public AutenticacionServicio getAutenticacion() {
        return autenticacion;
    }

    public CatalogoServicio getCatalogo() {
        return catalogo;
    }

    public ConfiguracionClinica getConfiguracion() {
        return configuracion;
    }

    public Usuario getUsuarioActual() {
        return usuarioActual;
    }

    public void setUsuarioActual(Usuario usuarioActual) {
        this.usuarioActual = usuarioActual;
    }
}
