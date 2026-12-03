package com.clinica.controlador;

import com.clinica.excepcion.NegocioException;
import com.clinica.modelo.Carrito;
import com.clinica.modelo.Cita;
import com.clinica.modelo.ConfiguracionClinica;
import com.clinica.modelo.Convenio;
import com.clinica.modelo.ItemVendible;
import com.clinica.modelo.MetodoPago;
import com.clinica.modelo.PagoEfectivo;
import com.clinica.modelo.PagoTarjeta;
import com.clinica.modelo.PagoTransferencia;
import com.clinica.modelo.TipoCita;
import com.clinica.modelo.TipoItem;
import com.clinica.modelo.Venta;
import com.clinica.servicio.AdministracionServicio;
import com.clinica.servicio.CatalogoServicio;
import com.clinica.servicio.ContextoAplicacion;
import com.clinica.servicio.VentaServicio;
import com.clinica.vista.Dialogos;
import com.clinica.vista.FilaVentaVista;
import com.clinica.vista.Formato;
import com.clinica.vista.ImagenesVista;
import com.clinica.vista.TarjetasVista;
import com.clinica.vista.TicketVista;
import java.io.File;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;

/**
 * CONTROLADOR de la pantalla Principal.fxml (punto de venta).
 * <p>
 * Es el "intermediario" del patrón MVC:
 * <ul>
 *   <li>Recibe los eventos de la VISTA (clics en "+", "-", métodos de pago, etc.).</li>
 *   <li>Traduce lo que escribió el usuario a datos y se los pasa al MODELO a
 *       través de {@link VentaServicio}.</li>
 *   <li>Cuando el servicio responde (o lanza {@link NegocioException}) actualiza
 *       las etiquetas y listas de la vista.</li>
 * </ul>
 * Aquí NO hay precios, inventario, descuentos ni escritura de archivos: todo
 * eso lo resuelven los servicios y el catálogo JSON.
 */
public class PrincipalControl {

    // ---------- Elementos de la vista (ids definidos en Principal.fxml) ----------
    @FXML private TilePane contenedorProductos;
    @FXML private VBox contenedorServiciosMedicos;
    @FXML private VBox contenedorEstetica;
    @FXML private VBox listaProductosVenta;
    @FXML private Label lblTotal;
    @FXML private Label lblDescuento;
    @FXML private Label lblStock1;
    @FXML private Label lblStock2;
    @FXML private Label lblStock3;
    @FXML private Label lblStock4;
    @FXML private Label lblStock5;
    @FXML private Label lblStock6;
    @FXML private Label lblStock7;
    @FXML private Label lblStock8;
    @FXML private ComboBox<String> cmbDescuento;
    @FXML private TextField txtBuscar;
    @FXML private Button btnAdministrar;
    @FXML private TilePane tileServiciosMedicos;
    @FXML private TilePane tileEstetica;

    // Sección Administrar
    @FXML private VBox contenedorAdministracion;
    @FXML private ImageView imgVistaPrevia;
    @FXML private Label lblArchivoImagen;
    @FXML private ComboBox<String> cmbTipoNuevo;
    @FXML private TextField txtNombreNuevo;
    @FXML private TextField txtPrecioNuevo;
    @FXML private ComboBox<String> cmbUnidadNuevo;
    @FXML private TextField txtStockNuevo;
    @FXML private ComboBox<String> cmbProductoStock;
    @FXML private TextField txtCantidadStock;
    @FXML private ComboBox<String> cmbItemEliminar;

    // Formulario de servicios médicos
    @FXML private TextField txtClienteMedico;
    @FXML private TextField txtMascotaMedico;
    @FXML private ComboBox<String> cmbMedico;
    @FXML private ComboBox<String> cmbHorarioMedico;

    // Formulario de estética
    @FXML private TextField txtClienteEstetica;
    @FXML private TextField txtMascotaEstetica;
    @FXML private ComboBox<String> cmbTamano;
    @FXML private ComboBox<String> cmbHorarioEstetica;

    // ---------- Conexión con el modelo ----------
    private final ContextoAplicacion contexto = ContextoAplicacion.obtener();
    private final CatalogoServicio catalogo = contexto.getCatalogo();
    private final ConfiguracionClinica configuracion = contexto.getConfiguracion();
    private final VentaServicio venta = contexto.nuevaVenta();
    private final AdministracionServicio administracion = contexto.getAdministracion();

    /** Imagen elegida en la sección Administrar (null si no se eligió ninguna). */
    private Path imagenSeleccionada;
    /** Texto de la lista "Tipo" → tipo de elemento que representa. */
    private final Map<String, TipoItem> tiposPorEtiqueta = new LinkedHashMap<>();

    /** Código del producto → etiqueta de stock que lo muestra en pantalla. */
    private final Map<String, Label> etiquetasStock = new LinkedHashMap<>();
    /** Texto de la lista de descuentos → convenio que representa. */
    private final Map<String, Convenio> conveniosPorEtiqueta = new LinkedHashMap<>();
    /** Texto de la lista "Eliminar" (nombre y código) → código del elemento. */
    private final Map<String, String> codigosPorEtiquetaEliminar = new LinkedHashMap<>();

    // =====================================================================
    // Inicialización
    // =====================================================================

    @FXML
    private void initialize() {
        etiquetasStock.put("PROD-001", lblStock1);
        etiquetasStock.put("PROD-002", lblStock2);
        etiquetasStock.put("PROD-003", lblStock3);
        etiquetasStock.put("PROD-004", lblStock4);
        etiquetasStock.put("PROD-005", lblStock5);
        etiquetasStock.put("PROD-006", lblStock6);
        etiquetasStock.put("PROD-007", lblStock7);
        etiquetasStock.put("PROD-008", lblStock8);

        // Tarjetas del FXML de elementos que se eliminaron en una sesión anterior
        TarjetasVista.quitarTarjetasSinCatalogo(catalogo, contenedorProductos,
                contenedorServiciosMedicos, contenedorEstetica);
        etiquetasStock.keySet().removeIf(codigo -> catalogo.buscarPorCodigo(codigo).isEmpty());

        // Los elementos que ya tienen tarjeta en el FXML solo actualizan su precio;
        // los que se agregaron desde "Administrar" reciben una tarjeta creada por código.
        java.util.Set<String> conTarjeta = TarjetasVista.nombresExistentes(contenedorProductos,
                contenedorServiciosMedicos, contenedorEstetica);
        TarjetasVista.sincronizarPrecios(catalogo, contenedorProductos,
                contenedorServiciosMedicos, contenedorEstetica);
        for (ItemVendible item : catalogo.listarTodo()) {
            if (!conTarjeta.contains(item.getNombre())) {
                agregarTarjeta(item);
            }
        }
        prepararAdministracion();
        txtBuscar.textProperty().addListener((obs, anterior, nuevo) ->
                TarjetasVista.filtrar(nuevo, contenedorProductos, contenedorServiciosMedicos, contenedorEstetica));

        cmbMedico.getItems().setAll(configuracion.getMedicos());
        cmbHorarioMedico.getItems().setAll(configuracion.getHorarios());
        cmbTamano.getItems().setAll(configuracion.getTamanos());
        cmbHorarioEstetica.getItems().setAll(configuracion.getHorarios());

        for (Convenio convenio : configuracion.getConvenios()) {
            conveniosPorEtiqueta.put(convenio.getEtiqueta(), convenio);
        }
        cmbDescuento.getItems().setAll(conveniosPorEtiqueta.keySet());
        cmbDescuento.setValue(venta.getConvenio().getEtiqueta());
        cmbDescuento.setOnAction(e -> {
            venta.seleccionarConvenio(conveniosPorEtiqueta.get(cmbDescuento.getValue()));
            refrescarVenta();
        });

        mostrarProductos();
        refrescarVenta();
    }

    // =====================================================================
    // Cambio de sección (pestañas del catálogo)
    // =====================================================================

    @FXML
    private void mostrarProductos() {
        mostrarSeccion(contenedorProductos);
    }

    @FXML
    private void mostrarServiciosMedicos() {
        mostrarSeccion(contenedorServiciosMedicos);
    }

    @FXML
    private void mostrarEstetica() {
        mostrarSeccion(contenedorEstetica);
    }

    @FXML
    private void mostrarAdministracion() {
        mostrarSeccion(contenedorAdministracion);
    }

    /** Muestra solo la sección indicada y oculta las demás. */
    private void mostrarSeccion(javafx.scene.Node visible) {
        for (javafx.scene.Node seccion : List.of(contenedorProductos, contenedorServiciosMedicos,
                contenedorEstetica, contenedorAdministracion)) {
            seccion.setVisible(seccion == visible);
        }
    }

    // =====================================================================
    // Botones "+" de cada tarjeta: solo indican QUÉ código se quiere agregar
    // =====================================================================

    @FXML private void agregarAlimentoPremium() { agregar("PROD-001"); }
    @FXML private void agregarAlimentoGranel() { agregar("PROD-002"); }
    @FXML private void agregarCollarAjustable() { agregar("PROD-003"); }
    @FXML private void agregarJugueteHueso() { agregar("PROD-004"); }
    @FXML private void agregarTransportadoraPortatil() { agregar("PROD-005"); }
    @FXML private void agregarShampooDermatologico() { agregar("PROD-006"); }
    @FXML private void agregarTorreRascadora() { agregar("PROD-007"); }
    @FXML private void agregarRuedaEjercicio() { agregar("PROD-008"); }

    @FXML private void agregarConsultaGeneral() { agregar("MED-001"); }
    @FXML private void agregarAplicacionVacuna() { agregar("MED-002"); }
    @FXML private void agregarDesparacitacion() { agregar("MED-003"); }
    @FXML private void agregarLimpiezaDental() { agregar("MED-004"); }

    @FXML private void agregarBanoYCorte() { agregar("EST-001"); }
    @FXML private void agregarBano() { agregar("EST-002"); }
    @FXML private void agregarCorte() { agregar("EST-003"); }
    @FXML private void agregarCorteUnas() { agregar("EST-004"); }

    private void agregar(String codigo) {
        try {
            venta.agregar(codigo);
            refrescarVenta();
        } catch (NegocioException e) {
            Dialogos.informacion(e.getTitulo(), e.getMessage());
        }
    }

    private void quitar(String codigo) {
        venta.quitar(codigo);
        refrescarVenta();
    }

    // =====================================================================
    // Métodos de pago: la vista pide los datos, el modelo los valida
    // =====================================================================

    @FXML
    private void seleccionarEfectivo() {
        if (!hayVenta()) {
            return;
        }
        Dialogos.pedirTexto("Pago en efectivo",
                "Total a pagar: " + Formato.dinero(venta.total()),
                "Monto entregado por el cliente:", Formato.numero(venta.total()))
                .ifPresent(texto -> {
                    try {
                        registrarPago(new PagoEfectivo(Formato.leerMonto(texto)));
                    } catch (NumberFormatException e) {
                        Dialogos.informacion("Valor inválido", "Ingresa un monto numérico válido.");
                    }
                });
    }

    @FXML
    private void seleccionarTarjeta() {
        if (!hayVenta()) {
            return;
        }
        boolean aprobado = Dialogos.confirmar("Pago con tarjeta",
                "Total a pagar: " + Formato.dinero(venta.total()),
                "¿Confirmar que el pago con tarjeta fue realizado?");
        if (aprobado) {
            registrarPago(new PagoTarjeta(true));
        }
    }

    @FXML
    private void seleccionarTransferencia() {
        if (!hayVenta()) {
            return;
        }
        Dialogos.pedirTexto("Transferencia electrónica",
                "Total a pagar: " + Formato.dinero(venta.total()),
                "Ingresa la referencia o folio de la transferencia:", "")
                .ifPresent(folio -> registrarPago(new PagoTransferencia(folio)));
    }

    /** Recibe cualquier {@link MetodoPago}; no le importa cuál sea (polimorfismo). */
    private void registrarPago(MetodoPago pago) {
        try {
            venta.seleccionarPago(pago);
            Dialogos.informacion("Pago - " + pago.getNombre(), TicketVista.formatearConfirmacionPago(pago));
        } catch (NegocioException e) {
            Dialogos.informacion(e.getTitulo(), e.getMessage());
        }
    }

    private boolean hayVenta() {
        if (venta.estaVacia()) {
            Dialogos.informacion("Venta vacía",
                    "Agrega al menos un producto o servicio antes de elegir el método de pago.");
            return false;
        }
        return true;
    }

    // =====================================================================
    // Generar ticket = finalizar la venta
    // =====================================================================

    @FXML
    private void generarTicket() {
        try {
            Venta terminada = venta.finalizarVenta(contexto.getUsuarioActual(), leerCitasRequeridas());

            Dialogos.informacion("Ticket", TicketVista.formatearTicket(terminada));
            limpiarFormularios();
            cmbDescuento.setValue(venta.getConvenio().getEtiqueta());
            refrescarVenta();
        } catch (NegocioException e) {
            Dialogos.informacion(e.getTitulo(), e.getMessage());
            refrescarVenta();
        }
    }

    /** Lee solo los formularios que la venta exige (según lo que hay en el carrito). */
    private List<Cita> leerCitasRequeridas() {
        List<Cita> citas = new ArrayList<>();
        for (TipoCita tipo : venta.citasRequeridas()) {
            if (tipo == TipoCita.MEDICA) {
                citas.add(new Cita(tipo, txtClienteMedico.getText(), txtMascotaMedico.getText(),
                        cmbMedico.getValue(), null, cmbHorarioMedico.getValue()));
            } else {
                citas.add(new Cita(tipo, txtClienteEstetica.getText(), txtMascotaEstetica.getText(),
                        null, cmbTamano.getValue(), cmbHorarioEstetica.getValue()));
            }
        }
        return citas;
    }

    private void limpiarFormularios() {
        txtClienteMedico.clear();
        txtMascotaMedico.clear();
        cmbMedico.setValue(null);
        cmbHorarioMedico.setValue(null);
        txtClienteEstetica.clear();
        txtMascotaEstetica.clear();
        cmbTamano.setValue(null);
        cmbHorarioEstetica.setValue(null);
    }

    // =====================================================================
    // Sección "Administrar": alta de productos/servicios y reposición de stock
    // =====================================================================

    /** Llena las listas de la sección y oculta la pestaña a quien no sea administrador. */
    private void prepararAdministracion() {
        boolean esAdmin = contexto.getUsuarioActual() != null
                && "ADMIN".equalsIgnoreCase(contexto.getUsuarioActual().getRol());
        btnAdministrar.setVisible(esAdmin);
        btnAdministrar.setManaged(esAdmin);

        for (TipoItem tipo : TipoItem.values()) {
            tiposPorEtiqueta.put(tipo.getEtiqueta(), tipo);
        }
        cmbTipoNuevo.getItems().setAll(tiposPorEtiqueta.keySet());
        cmbTipoNuevo.setValue(TipoItem.PRODUCTO.getEtiqueta());
        cmbUnidadNuevo.getItems().setAll(AdministracionServicio.UNIDADES);
        cmbUnidadNuevo.setValue(AdministracionServicio.UNIDADES.get(0));
        // Los servicios no tienen unidad ni stock: se desactivan esos campos
        cmbTipoNuevo.setOnAction(e -> {
            boolean producto = tiposPorEtiqueta.get(cmbTipoNuevo.getValue()) == TipoItem.PRODUCTO;
            cmbUnidadNuevo.setDisable(!producto);
            txtStockNuevo.setDisable(!producto);
        });
        actualizarListaProductos();
    }

    private void actualizarListaProductos() {
        cmbProductoStock.getItems().clear();
        for (ItemVendible item : catalogo.listar(TipoItem.PRODUCTO)) {
            cmbProductoStock.getItems().add(item.getNombre());
        }
        actualizarListaEliminar();
    }

    /** Llena la lista de "Eliminar" con todo el catálogo: "Nombre (CÓDIGO)". */
    private void actualizarListaEliminar() {
        codigosPorEtiquetaEliminar.clear();
        for (ItemVendible item : catalogo.listarTodo()) {
            codigosPorEtiquetaEliminar.put(item.getNombre() + " (" + item.getCodigo() + ")", item.getCodigo());
        }
        cmbItemEliminar.getItems().setAll(codigosPorEtiquetaEliminar.keySet());
        cmbItemEliminar.setValue(null);
    }

    @FXML
    private void elegirImagen() {
        FileChooser selector = new FileChooser();
        selector.setTitle("Elegir imagen del producto");
        selector.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Imágenes", "*.png", "*.jpg", "*.jpeg", "*.gif"));
        File archivo = selector.showOpenDialog(txtNombreNuevo.getScene().getWindow());
        if (archivo != null) {
            imagenSeleccionada = archivo.toPath();
            imgVistaPrevia.setImage(new Image(archivo.toURI().toString(), 150.0, 110.0, true, true));
            lblArchivoImagen.setText(archivo.getName());
        }
    }

    @FXML
    private void guardarNuevoItem() {
        try {
            TipoItem tipo = tiposPorEtiqueta.get(cmbTipoNuevo.getValue());
            if (txtPrecioNuevo.getText().isBlank()) {
                throw new NegocioException("Dato faltante", "Escribe el precio.");
            }
            java.math.BigDecimal precio = Formato.leerMonto(txtPrecioNuevo.getText());
            int stock = 0;
            if (tipo == TipoItem.PRODUCTO) {
                String textoStock = txtStockNuevo.getText().trim();
                stock = textoStock.isEmpty() ? 0 : Integer.parseInt(textoStock);
            }

            ItemVendible nuevo = administracion.registrarItem(tipo, txtNombreNuevo.getText(), precio,
                    cmbUnidadNuevo.getValue(), stock, imagenSeleccionada);

            agregarTarjeta(nuevo);
            actualizarListaProductos();
            limpiarFormularioAdministracion();
            refrescarVenta();
            Dialogos.informacion("Elemento guardado",
                    "\"" + nuevo.getNombre() + "\" se guardó con el código " + nuevo.getCodigo() + ".");
        } catch (NumberFormatException e) {
            Dialogos.informacion("Valor inválido", "Revisa que el precio y el stock sean números válidos "
                    + "(el stock debe ser un número entero).");
        } catch (NegocioException e) {
            Dialogos.informacion(e.getTitulo(), e.getMessage());
        }
    }

    @FXML
    private void reponerStock() {
        try {
            ItemVendible producto = catalogo.buscarPorNombre(cmbProductoStock.getValue())
                    .orElseThrow(() -> new NegocioException("Dato faltante", "Selecciona el producto."));
            int cantidad = Integer.parseInt(txtCantidadStock.getText().trim());
            administracion.reponerStock(producto.getCodigo(), cantidad);
            txtCantidadStock.clear();
            refrescarStock();
            Dialogos.informacion("Existencias actualizadas",
                    "Se agregaron " + cantidad + " a \"" + producto.getNombre() + "\".");
        } catch (NumberFormatException e) {
            Dialogos.informacion("Valor inválido", "La cantidad debe ser un número entero.");
        } catch (NegocioException e) {
            Dialogos.informacion(e.getTitulo(), e.getMessage());
        }
    }

    @FXML
    private void eliminarItem() {
        try {
            String codigo = codigosPorEtiquetaEliminar.get(cmbItemEliminar.getValue());
            // Primero se valida (existe y no está en el carrito) y solo después se pregunta
            ItemVendible item = administracion.validarEliminacion(codigo, venta.getCarrito());

            String detalle = "Ya no se podrá vender. El historial de ventas y citas se conserva.";
            if (item.controlaInventario()) {
                detalle += "\nTambién se borrarán sus existencias (Stock: "
                        + venta.stockDisponible(codigo) + item.getUnidadMedida() + ").";
            }
            boolean confirmado = Dialogos.confirmar("Eliminar del catálogo",
                    "¿Eliminar \"" + item.getNombre() + "\" (" + codigo + ")?", detalle);
            if (!confirmado) {
                return;
            }

            administracion.eliminarItem(codigo, venta.getCarrito());
            TarjetasVista.quitarTarjeta(codigo, contenedorProductos, contenedorServiciosMedicos, contenedorEstetica);
            etiquetasStock.remove(codigo);
            actualizarListaProductos();
            refrescarVenta();
            Dialogos.informacion("Elemento eliminado",
                    "\"" + item.getNombre() + "\" (" + codigo + ") se eliminó del catálogo.");
        } catch (NegocioException e) {
            Dialogos.informacion(e.getTitulo(), e.getMessage());
        }
    }

    /** Crea la tarjeta de un elemento en la sección que le corresponde y conecta su botón "+". */
    private void agregarTarjeta(ItemVendible item) {
        Image imagen = ImagenesVista.cargar(contexto.getCarpetaImagenes(), item.getImagen());
        VBox tarjeta = TarjetasVista.crearTarjeta(item, imagen, () -> agregar(item.getCodigo()));
        tarjeta.setUserData(item.getCodigo()); // permite encontrarla para eliminarla
        TilePane destino = switch (item.getTipo()) {
            case PRODUCTO -> contenedorProductos;
            case SERVICIO_MEDICO -> tileServiciosMedicos;
            case SERVICIO_ESTETICO -> tileEstetica;
        };
        destino.getChildren().add(tarjeta);
        if (item.controlaInventario()) {
            etiquetasStock.put(item.getCodigo(), TarjetasVista.etiquetaStock(tarjeta));
        }
        // Si hay algo escrito en el buscador, la tarjeta nueva también lo respeta
        TarjetasVista.filtrar(txtBuscar.getText(), contenedorProductos, contenedorServiciosMedicos, contenedorEstetica);
    }

    private void limpiarFormularioAdministracion() {
        txtNombreNuevo.clear();
        txtPrecioNuevo.clear();
        txtStockNuevo.clear();
        cmbTipoNuevo.setValue(TipoItem.PRODUCTO.getEtiqueta());
        cmbUnidadNuevo.setValue(AdministracionServicio.UNIDADES.get(0));
        imagenSeleccionada = null;
        imgVistaPrevia.setImage(null);
        lblArchivoImagen.setText("Sin imagen");
    }

    // =====================================================================
    // Actualizar la vista con lo que dice el modelo
    // =====================================================================

    /** Vuelve a dibujar resumen, totales y stock a partir del estado actual de la venta. */
    private void refrescarVenta() {
        listaProductosVenta.getChildren().clear();
        for (Carrito.Entrada entrada : venta.getCarrito().getEntradas()) {
            String codigo = entrada.getItem().getCodigo();
            listaProductosVenta.getChildren().add(FilaVentaVista.crear(entrada, () -> quitar(codigo)));
        }
        lblDescuento.setText("Descuento: " + Formato.dinero(venta.descuento()));
        lblTotal.setText("Total: " + Formato.dinero(venta.total()));
        refrescarStock();
    }

    private void refrescarStock() {
        etiquetasStock.forEach((codigo, etiqueta) -> {
            ItemVendible item = catalogo.buscarPorCodigo(codigo).orElse(null);
            String unidad = item == null ? "" : item.getUnidadMedida();
            etiqueta.setText("Stock: " + venta.stockDisponible(codigo) + unidad);
        });
    }
}
