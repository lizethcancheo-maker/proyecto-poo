This file is a merged representation of the entire codebase, combined into a single document by Repomix.

# File Summary

## Purpose
This file contains a packed representation of the entire repository's contents.
It is designed to be easily consumable by AI systems for analysis, code review,
or other automated processes.

## File Format
The content is organized as follows:
1. This summary section
2. Repository information
3. Directory structure
4. Repository files (if enabled)
5. Multiple file entries, each consisting of:
  a. A header with the file path (## File: path/to/file)
  b. The full contents of the file in a code block

## Usage Guidelines
- This file should be treated as read-only. Any changes should be made to the
  original repository files, not this packed version.
- When processing this file, use the file path to distinguish
  between different files in the repository.
- Be aware that this file may contain sensitive information. Handle it with
  the same level of security as you would the original repository.

## Notes
- Some files may have been excluded based on .gitignore rules and Repomix's configuration
- Binary files are not included in this packed representation. Please refer to the Repository Structure section for a complete list of file paths, including binary files
- Files matching patterns in .gitignore are excluded
- Files matching default ignore patterns are excluded
- Files are sorted by Git change count (files with more changes are at the bottom)

# Directory Structure
```
src/
  main/
    java/
      com/
        clinica/
          controlador/
            LoginController.java
            PrincipalControl.java
          App.java
    resources/
      com/
        clinica/
          imagenes/
            fondo.jpeg
            i.png
            l1.png
            l2.jpeg
            lo2.jpeg
            lo3.jpeg
            logo.png
            t1.png
            t2.1.png
            t2.2.png
            t2.3.png
            t2.4.jpeg
            t2.png
            t3.1.png
            t3.2.png
            t3.3.png
            t3.4.png
            t3.png
            t4.png
            t5.png
            t6.png
            t7.png
            t8.png
            usuario.png
          vista/
            Login.fxml
            Principal.fxml
pom.xml
```

# Files

## File: src/main/java/com/clinica/controlador/LoginController.java
```java
package com.clinica.controlador;

import java.io.IOException;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.event.ActionEvent;

public class LoginController {

    @FXML
    private TextField txtUsuario;

    @FXML
    private PasswordField txtContrasena;

    @FXML
    public void iniciarSesion(ActionEvent event) {

        String usuario = txtUsuario.getText();
        String contrasena = txtContrasena.getText();

        if (usuario.equals("admin") && contrasena.equals("1234")) {

            try {
                FXMLLoader loader = new FXMLLoader(
                        getClass().getResource("/com/clinica/vista/Principal.fxml"));

                Parent root = loader.load();

                Stage ventana = (Stage) txtUsuario.getScene().getWindow();

                double ancho = ventana.getWidth();
                double alto = ventana.getHeight();
                double x = ventana.getX();
                double y = ventana.getY();

                Scene escena = new Scene(root, ancho, alto);

                ventana.setScene(escena);
                ventana.setTitle("VETCARE - Punto de Venta");
                ventana.setX(x);
                ventana.setY(y);

            } catch (IOException e) {
                e.printStackTrace();
            }

        } else {

            Alert alerta = new Alert(Alert.AlertType.ERROR);
            alerta.setTitle("Error de inicio de sesión");
            alerta.setHeaderText("Datos incorrectos");
            alerta.setContentText("Verifica tu usuario y contraseña.");
            alerta.showAndWait();

        }
    }
}
```

## File: src/main/java/com/clinica/controlador/PrincipalControl.java
```java
package com.clinica.controlador;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.HBox;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;

public class PrincipalControl {

    @FXML
    private TilePane contenedorProductos;

    @FXML
    private VBox contenedorServiciosMedicos;

    @FXML
    private VBox contenedorEstetica;

    @FXML
    private VBox listaProductosVenta;

    @FXML
    private Label lblTotal;
    @FXML
    private Label lblDescuento;

    @FXML
    private Label lblStock1;
    @FXML
    private Label lblStock2;
    @FXML
    private Label lblStock3;
    @FXML
    private Label lblStock4;
    @FXML
    private Label lblStock5;
    @FXML
    private Label lblStock6;
    @FXML
    private Label lblStock7;
    @FXML
    private Label lblStock8;
    @FXML
    private ComboBox<String> cmbDescuento;

    private double total = 0.0;
    private double porcentajeDescuento = 0.0;
    private double totalFinal = 0.0;
    private String metodoPago = null;
    private double efectivoEntregado = 0.0;
    private double cambio = 0.0;
    private String referenciaTransferencia = "";
    private boolean pagoConfirmado = false;

    private final Map<String, FilaVenta> filasVenta = new HashMap<>();
    private final Map<String, InfoStock> inventario = new HashMap<>();

    private static class InfoStock {
        int disponible;
        final Label etiqueta;
        final String sufijo;

        InfoStock(int disponible, Label etiqueta, String sufijo) {
            this.disponible = disponible;
            this.etiqueta = etiqueta;
            this.sufijo = sufijo;
        }

        void actualizarEtiqueta() {
            if (etiqueta != null) {
                etiqueta.setText("Stock: " + disponible + sufijo);
            }
        }
    }

    private static class FilaVenta {
        final double precioUnitario;
        int cantidad;
        final HBox contenedorFila;
        final Label lblCantidad;
        final Label lblPrecio;

        FilaVenta(double precioUnitario, HBox contenedorFila, Label lblCantidad, Label lblPrecio) {
            this.precioUnitario = precioUnitario;
            this.cantidad = 1;
            this.contenedorFila = contenedorFila;
            this.lblCantidad = lblCantidad;
            this.lblPrecio = lblPrecio;
        }

        void incrementar() {
            cantidad++;
            lblCantidad.setText(String.valueOf(cantidad));
            lblPrecio.setText(String.format("$%.2f", precioUnitario * cantidad));
        }

        void decrementar() {
            cantidad--;
            lblCantidad.setText(String.valueOf(cantidad));
            lblPrecio.setText(String.format("$%.2f", precioUnitario * cantidad));
        }
    }

    @FXML
    private void initialize() {
        mostrarProductos();

        inventario.put("Alimento premium (Adulto) 25kg", new InfoStock(12, lblStock1, ""));
        inventario.put("Alimento a granel (kg)", new InfoStock(35, lblStock2, "kg"));
        inventario.put("Collar ajustable", new InfoStock(8, lblStock3, ""));
        inventario.put("Juguete de hueso", new InfoStock(6, lblStock4, ""));
        inventario.put("Transportadora portátil", new InfoStock(5, lblStock5, ""));
        inventario.put("Shampoo dermatológico", new InfoStock(10, lblStock6, ""));
        inventario.put("Torre rascadora para gato", new InfoStock(3, lblStock7, ""));
        inventario.put("Rueda de ejercicio para roedor", new InfoStock(7, lblStock8, ""));

        cmbDescuento.getItems().add("Sin descuento - 0%");
        cmbDescuento.getItems().add("Convenio con refugio - 10%");
        cmbDescuento.getItems().add("Convenio con asociación de rescate - 15%");

        cmbDescuento.setValue("Sin descuento - 0%");
        cmbDescuento.setOnAction(e -> actualizarTotal());
    }

    @FXML
    private void mostrarProductos() {
        contenedorProductos.setVisible(true);
        contenedorServiciosMedicos.setVisible(false);
        contenedorEstetica.setVisible(false);
    }

    @FXML
    private void mostrarServiciosMedicos() {
        contenedorProductos.setVisible(false);
        contenedorServiciosMedicos.setVisible(true);
        contenedorEstetica.setVisible(false);
    }

    @FXML
    private void mostrarEstetica() {
        contenedorProductos.setVisible(false);
        contenedorServiciosMedicos.setVisible(false);
        contenedorEstetica.setVisible(true);
    }

    // --- PRODUCTOS ---
    @FXML
    private void agregarAlimentoPremium() {
        agregarItem("Alimento premium (Adulto) 25kg", 899.00);
    }

    @FXML
    private void agregarAlimentoGranel() {
        agregarItem("Alimento a granel (kg)", 60.00);
    }

    @FXML
    private void agregarCollarAjustable() {
        agregarItem("Collar ajustable", 75.00);
    }

    @FXML
    private void agregarJugueteHueso() {
        agregarItem("Juguete de hueso", 50.00);
    }

    @FXML
    private void agregarTransportadoraPortatil() {
        agregarItem("Transportadora portátil", 280.00);
    }

    @FXML
    private void agregarShampooDermatologico() {
        agregarItem("Shampoo dermatológico", 90.00);
    }

    @FXML
    private void agregarTorreRascadora() {
        agregarItem("Torre rascadora para gato", 450.00);
    }

    @FXML
    private void agregarRuedaEjercicio() {
        agregarItem("Rueda de ejercicio para roedor", 180.00);
    }

    // --- SERVICIOS MÉDICOS ---
    @FXML
    private void agregarConsultaGeneral() {
        agregarItem("Consulta General", 500.00);
    }

    @FXML
    private void agregarAplicacionVacuna() {
        agregarItem("Aplicación de Vacuna", 250.00);
    }

    @FXML
    private void agregarDesparacitacion() {
        agregarItem("Desparacitación", 180.00);
    }

    @FXML
    private void agregarLimpiezaDental() {
        agregarItem("Limpieza dental (Profilaxis)", 500.00);
    }

    // --- ESTÉTICA ---
    @FXML
    private void agregarBanoYCorte() {
        agregarItem("Baño y corte", 300.00);
    }

    @FXML
    private void agregarBano() {
        agregarItem("Baño", 150.00);
    }

    @FXML
    private void agregarCorte() {
        agregarItem("Corte", 180.00);
    }

    @FXML
    private void agregarCorteUnas() {
        agregarItem("Corte de uñas", 120.00);
    }

    private void agregarItem(String nombre, double precio) {
        InfoStock stock = inventario.get(nombre);
        if (stock != null) {
            if (stock.disponible <= 0) {
                mostrarAlerta("Sin stock", "Ya no hay existencias disponibles de: " + nombre);
                return;
            }
            stock.disponible--;
            stock.actualizarEtiqueta();
        }

        FilaVenta existente = filasVenta.get(nombre);
        if (existente != null) {
            existente.incrementar();
        } else {
            HBox fila = new HBox(25.0);
            fila.setAlignment(Pos.CENTER);

            Label lblNombre = new Label(nombre);
            lblNombre.setPrefWidth(135.0);
            lblNombre.setAlignment(Pos.CENTER_LEFT);
            lblNombre.setWrapText(true);
            lblNombre.setStyle("-fx-text-fill: #244B63; -fx-font-weight: bold;");

            Label lblCantidad = new Label("1");
            lblCantidad.setPrefWidth(30.0);
            lblCantidad.setAlignment(Pos.CENTER);
            lblCantidad.setStyle("-fx-text-fill: #244B63; -fx-font-weight: bold;");

            Button btnQuitar = new Button("-");
            btnQuitar.setStyle("-fx-background-color: #d9534f; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 12px; -fx-cursor: hand;");
            btnQuitar.setOnAction(e -> quitarItem(nombre));

            HBox boxCantidad = new HBox(6.0, lblCantidad, btnQuitar);
            boxCantidad.setAlignment(Pos.CENTER);
            boxCantidad.setPrefWidth(65.0);

            Label lblPrecio = new Label(String.format("$%.2f", precio));
            lblPrecio.setPrefWidth(75.0);
            lblPrecio.setAlignment(Pos.CENTER);
            lblPrecio.setStyle("-fx-text-fill: #244B63; -fx-font-weight: bold;");

            fila.getChildren().addAll(lblNombre, boxCantidad, lblPrecio);
            listaProductosVenta.getChildren().add(fila);

            filasVenta.put(nombre, new FilaVenta(precio, fila, lblCantidad, lblPrecio));
        }

        total += precio;
        actualizarTotal();
    }
    private void quitarItem(String nombre) {
        FilaVenta fila = filasVenta.get(nombre);
        if (fila == null) {
            return;
        }

        InfoStock stock = inventario.get(nombre);
        if (stock != null) {
            stock.disponible++;
            stock.actualizarEtiqueta();
        }

        total -= fila.precioUnitario;

        if (total < 0) {
            total = 0;
        }

        actualizarTotal();
        if (fila.cantidad > 1) {
            fila.decrementar();
        } else {
            listaProductosVenta.getChildren().remove(fila.contenedorFila);
            filasVenta.remove(nombre);
        }
    }

    // 3. Elegir método de pago
    @FXML
    private void seleccionarEfectivo() {
        if (filasVenta.isEmpty()) {
            mostrarAlerta("Venta vacía", "Agrega al menos un producto o servicio antes de elegir el método de pago.");
            return;
        }
        actualizarTotal();

        TextInputDialog dialog = new TextInputDialog(String.format("%.2f", totalFinal));
        dialog.setTitle("Pago en efectivo");
        dialog.setHeaderText(String.format("Total a pagar: $%.2f", totalFinal));
        dialog.setContentText("Monto entregado por el cliente:");

        Optional<String> resultado = dialog.showAndWait();
        if (resultado.isPresent()) {
            try {
                double entregado = Double.parseDouble(resultado.get().trim().replace(",", "."));
                if (entregado < totalFinal) {
                    mostrarAlerta("Monto insuficiente", "El dinero entregado es menor al total a pagar.");
                    return;
                }
                metodoPago = "Efectivo";
                efectivoEntregado = entregado;
                cambio = entregado - totalFinal;
                referenciaTransferencia = "";
                pagoConfirmado = true;

                mostrarAlerta("Pago en efectivo",
                        String.format("Total a pagar: $%.2f%nEntregado: $%.2f%nCambio: $%.2f", totalFinal, efectivoEntregado, cambio));
            } catch (NumberFormatException e) {
                mostrarAlerta("Valor inválido", "Ingresa un monto numérico válido.");
            }
        }
    }

    @FXML
    private void seleccionarTarjeta() {
        if (filasVenta.isEmpty()) {
            mostrarAlerta("Venta vacía", "Agrega al menos un producto o servicio antes de elegir el método de pago.");
            return;
        }
        actualizarTotal();

        Alert confirmacion = new Alert(AlertType.CONFIRMATION);
        confirmacion.setTitle("Pago con tarjeta");
        confirmacion.setHeaderText(String.format("Total a pagar: $%.2f", totalFinal));
        confirmacion.setContentText("¿Confirmar que el pago con tarjeta fue realizado?");

        Optional<ButtonType> opcion = confirmacion.showAndWait();
        if (opcion.isPresent() && opcion.get() == ButtonType.OK) {
            metodoPago = "Tarjeta débito/crédito";
            efectivoEntregado = totalFinal;
            cambio = 0.0;
            referenciaTransferencia = "";
            pagoConfirmado = true;

            mostrarAlerta("Pago con tarjeta", "Pago con tarjeta realizado y confirmado.");
        }
    }

    @FXML
    private void seleccionarTransferencia() {
        if (filasVenta.isEmpty()) {
            mostrarAlerta("Venta vacía", "Agrega al menos un producto o servicio antes de elegir el método de pago.");
            return;
        }
        actualizarTotal();

        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Transferencia electrónica");
        dialog.setHeaderText(String.format("Total a pagar: $%.2f", totalFinal));
        dialog.setContentText("Ingresa la referencia o folio de la transferencia:");

        Optional<String> resultado = dialog.showAndWait();
        if (resultado.isPresent()) {
            String folio = resultado.get().trim();
            if (folio.isEmpty()) {
                mostrarAlerta("Dato faltante", "Debes ingresar una referencia o folio para confirmar la transferencia.");
                return;
            }
            metodoPago = "Transferencia electrónica";
            efectivoEntregado = totalFinal;
            cambio = 0.0;
            referenciaTransferencia = folio;
            pagoConfirmado = true;

            mostrarAlerta("Transferencia electrónica", "Transferencia registrada y confirmada. Folio/Referencia: " + folio);
        }
    }

    // 4. Confirmar la venta, 5. Generar ticket y 6. Limpiar la venta
    @FXML
    private void generarTicket() {
        if (filasVenta.isEmpty()) {
            mostrarAlerta("Venta vacía", "Agrega al menos un producto o servicio antes de generar el ticket.");
            return;
        }

        actualizarTotal();

        if (!pagoConfirmado || metodoPago == null) {
            mostrarAlerta("Método de pago requerido", "Selecciona y completa un método de pago antes de finalizar la venta.");
            return;
        }

        if ("Efectivo".equals(metodoPago) && efectivoEntregado < totalFinal) {
            mostrarAlerta("Datos incompletos", "El efectivo entregado es menor al total final.");
            return;
        }

        if ("Transferencia electrónica".equals(metodoPago) && referenciaTransferencia.isBlank()) {
            mostrarAlerta("Datos incompletos", "Falta la referencia o folio de la transferencia.");
            return;
        }

        double descuento = total * porcentajeDescuento;
        StringBuilder comprobante = new StringBuilder();
        comprobante.append("TICKET DE VENTA\n");
        comprobante.append("------------------------------\n");
        for (Map.Entry<String, FilaVenta> entry : filasVenta.entrySet()) {
            FilaVenta fila = entry.getValue();
            comprobante.append(String.format("%s (x%d): $%.2f%n", entry.getKey(), fila.cantidad, fila.precioUnitario * fila.cantidad));
        }
        comprobante.append("------------------------------\n");
        comprobante.append(String.format("Subtotal:  $%.2f%n", total));
        comprobante.append(String.format("Descuento: $%.2f%n", descuento));
        comprobante.append(String.format("Total:     $%.2f%n", totalFinal));
        comprobante.append("Método de pago: ").append(metodoPago).append("\n");

        if ("Efectivo".equals(metodoPago)) {
            comprobante.append(String.format("Cambio:    $%.2f%n", cambio));
        } else if ("Transferencia electrónica".equals(metodoPago)) {
            comprobante.append("Referencia/Folio: ").append(referenciaTransferencia).append("\n");
        }

        Alert ticket = new Alert(AlertType.INFORMATION);
        ticket.setTitle("Ticket");
        ticket.setHeaderText("Comprobante de venta");
        ticket.setContentText(comprobante.toString());
        ticket.showAndWait();

        listaProductosVenta.getChildren().clear();
        filasVenta.clear();
        total = 0.0;
        porcentajeDescuento = 0.0;
        totalFinal = 0.0;
        metodoPago = null;
        efectivoEntregado = 0.0;
        cambio = 0.0;
        referenciaTransferencia = "";
        pagoConfirmado = false;
        cmbDescuento.setValue("Sin descuento - 0%");
        lblDescuento.setText("Descuento: $0.00");
        lblTotal.setText("Total: $0.00");
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    private double obtenerPorcentajeDescuento() {
        String seleccion = cmbDescuento.getValue();

        if (seleccion == null) {
            return 0.0;
        }

        if (seleccion.startsWith("Convenio con refugio")) {
            return 0.10;
        }

        if (seleccion.startsWith("Convenio con asociación")) {
            return 0.15;
        }

        return 0.0;
    }

    private void actualizarTotal() {
        porcentajeDescuento = obtenerPorcentajeDescuento();

        double descuento = total * porcentajeDescuento;
        totalFinal = total - descuento;

        lblDescuento.setText(String.format("Descuento: $%.2f", descuento));
        lblTotal.setText(String.format("Total: $%.2f", totalFinal));
    }
}
```

## File: src/main/java/com/clinica/App.java
```java
package com.clinica;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage escenario) throws Exception {

        FXMLLoader cargador = new FXMLLoader(getClass().getResource("/com/clinica/vista/Login.fxml"));

        Scene escena = new Scene(cargador.load());

        escenario.setTitle("VETCARE - Inicio de sesión");
        escenario.setScene(escena);
        escenario.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
```

## File: src/main/resources/com/clinica/vista/Login.fxml
```
<?xml version="1.0" encoding="UTF-8"?>

<?import javafx.geometry.Insets?>
<?import javafx.scene.control.Button?>
<?import javafx.scene.control.Label?>
<?import javafx.scene.control.PasswordField?>
<?import javafx.scene.control.TextField?>
<?import javafx.scene.image.Image?>
<?import javafx.scene.image.ImageView?>
<?import javafx.scene.layout.AnchorPane?>
<?import javafx.scene.layout.HBox?>
<?import javafx.scene.layout.Region?>
<?import javafx.scene.layout.StackPane?>
<?import javafx.scene.layout.VBox?>

<AnchorPane prefHeight="800.0" prefWidth="1200.0" style="-fx-background-color: #166CA3;" xmlns="http://javafx.com/javafx/27.0.1.1" xmlns:fx="http://javafx.com/fxml/1" fx:controller="com.clinica.controlador.LoginController">
   <children>
      <!-- Barra superior responsiva -->
      <HBox alignment="CENTER_LEFT" prefHeight="60.0" spacing="15.0" style="-fx-background-color: #07558A;" AnchorPane.leftAnchor="0.0" AnchorPane.rightAnchor="0.0" AnchorPane.topAnchor="0.0">
         <padding>
            <Insets left="15.0" right="15.0" />
         </padding>
         <children>
            <ImageView fitHeight="49.0" fitWidth="81.0" pickOnBounds="true" preserveRatio="true">
               <image>
                  <Image url="@../imagenes/l1.png" />
               </image>
            </ImageView>
            <Label style="-fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold;" text="PetVet-Sitema de Punto Venta" />
         </children>
      </HBox>

      <!-- Contenedor principal: imagen de fondo + login encima -->
      <StackPane style="-fx-background-color: #dbf0fd;" AnchorPane.bottomAnchor="0.0" AnchorPane.leftAnchor="0.0" AnchorPane.rightAnchor="0.0" AnchorPane.topAnchor="60.0">
         <children>
            <!-- Imagen de fondo -->
            <ImageView fitHeight="750.0" fitWidth="1550.0" pickOnBounds="true" preserveRatio="false" StackPane.alignment="CENTER">
               <image>
                  <Image url="@../imagenes/fondo.jpeg" />
               </image>
            </ImageView>

            <!-- Capa superior con el formulario a la derecha -->
            <HBox alignment="CENTER_RIGHT" pickOnBounds="false">
               <children>
                  <Region HBox.hgrow="ALWAYS" />

                  <StackPane maxWidth="700.0" prefWidth="650.0" HBox.hgrow="SOMETIMES">
                     <padding>
                        <Insets bottom="20.0" left="25.0" right="25.0" top="20.0" />
                     </padding>
                     <children>
                        <VBox alignment="CENTER" maxHeight="-Infinity" maxWidth="400.0" prefWidth="400.0" spacing="10.0" style="-fx-background-color: white; -fx-background-radius: 20; -fx-border-color: #8CC8EB; -fx-border-radius: 20; -fx-border-width: 1.5; -fx-padding: 24 30 24 30;">
                           <children>
                              <ImageView fitHeight="88.0" fitWidth="88.0" pickOnBounds="true" preserveRatio="true">
                                 <image>
                                    <Image url="@../imagenes/l1.png" />
                                 </image>
                                 <VBox.margin>
                                    <Insets bottom="2.0" />
                                 </VBox.margin>
                              </ImageView>

                              <Label alignment="CENTER" maxWidth="340.0" style="-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #244B63;" text="¡Bienvenido al sistema de PetVet!" textAlignment="CENTER" wrapText="true">
                                 <VBox.margin>
                                    <Insets bottom="6.0" />
                                 </VBox.margin>
                              </Label>

                              <!-- Campo Usuario -->
                              <VBox maxWidth="340.0" prefWidth="340.0" spacing="4.0">
                                 <children>
                                    <Label style="-fx-text-fill: #244b63; -fx-font-size: 12px; -fx-font-weight: bold;" text="Usuario:" />
                                    <TextField fx:id="txtUsuario" prefHeight="34.0" promptText="Ingresa tu usuario" />
                                 </children>
                              </VBox>

                              <!-- Campo Contraseña -->
                              <VBox maxWidth="340.0" prefWidth="340.0" spacing="4.0">
                                 <children>
                                    <Label style="-fx-text-fill: #244b63; -fx-font-size: 12px; -fx-font-weight: bold;" text="Contraseña:" />
                                    <PasswordField fx:id="txtContrasena" prefHeight="34.0" promptText="Ingresa tu contraseña" />
                                 </children>
                              </VBox>

                              <!-- Botón de acceso -->
                              <Button maxWidth="340.0" onAction="#iniciarSesion" prefHeight="38.0" prefWidth="340.0" style="-fx-background-color: #07558A; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 13px; -fx-background-radius: 8; -fx-cursor: hand;" text="Iniciar sesión">
                                 <VBox.margin>
                                    <Insets top="8.0" />
                                 </VBox.margin>
                              </Button>

                              <!-- Nota de apoyo en el login -->
                              <Label alignment="CENTER" maxWidth="340.0" style="-fx-text-fill: #5C7A8E; -fx-font-size: 11px;" text="Acceso exclusivo para personal autorizado" textAlignment="CENTER" wrapText="true" />
                           </children>
                        </VBox>
                     </children>
                  </StackPane>
               </children>
            </HBox>
         </children>
      </StackPane>
   </children>
</AnchorPane>
```

## File: src/main/resources/com/clinica/vista/Principal.fxml
```
<?xml version="1.0" encoding="UTF-8"?>

<?import javafx.geometry.Insets?>
<?import javafx.scene.control.Button?>
<?import javafx.scene.control.ComboBox?>
<?import javafx.scene.control.Label?>
<?import javafx.scene.control.ScrollPane?>
<?import javafx.scene.control.TextField?>
<?import javafx.scene.image.Image?>
<?import javafx.scene.image.ImageView?>
<?import javafx.scene.layout.BorderPane?>
<?import javafx.scene.layout.HBox?>
<?import javafx.scene.layout.Pane?>
<?import javafx.scene.layout.StackPane?>
<?import javafx.scene.layout.TilePane?>
<?import javafx.scene.layout.VBox?>

<BorderPane prefHeight="700.0" prefWidth="1100.0" xmlns="http://javafx.com/javafx/21.0.2" xmlns:fx="http://javafx.com/fxml/1" fx:controller="com.clinica.controlador.PrincipalControl">

    <!-- Encabezado -->
    <top>
        <HBox alignment="CENTER_LEFT" prefHeight="80.0" spacing="15.0" style="-fx-background-color: #244B63;" BorderPane.alignment="CENTER_LEFT">
            <ImageView fitHeight="61.0" fitWidth="104.0" pickOnBounds="true" preserveRatio="true">
                <image>
                    <Image url="@../imagenes/logo.png" />
                </image>
            </ImageView>
            <Label style="-fx-text-fill: white; -fx-font-size: 22px; -fx-font-weight: bold;" text="Clínica Veterinaria y Tienda de Mascotas" />
            <Pane prefHeight="80.0" prefWidth="221.0" HBox.hgrow="ALWAYS" />
            <ImageView fitHeight="45.0" fitWidth="84.0" pickOnBounds="true" preserveRatio="true">
                <image>
                    <Image url="@../imagenes/usuario.png" />
                </image>
            </ImageView>
            <Label style="-fx-text-fill: white; -fx-font-size: 14px;" text="Usuario: Administrador">
                <HBox.margin>
                    <Insets right="75.0" />
                </HBox.margin>
            </Label>
            <padding>
                <Insets left="20.0" />
            </padding>
        </HBox>
    </top>

    <!-- Contenido principal -->
    <center>
        <HBox spacing="20.0" style="-fx-background-color: #e4eefd;">

            <!-- Catálogo -->
            <VBox prefHeight="680.0" spacing="15.0" style="-fx-background-color: #e4eefd;" HBox.hgrow="ALWAYS">
                <HBox spacing="10" style="-fx-background-color: #e4eefd;">
                    <Button onAction="#mostrarProductos" style="-fx-background-color: #244B63; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; -fx-background-radius: 8px; -fx-cursor: hand;" text="Productos" />
                    <Button onAction="#mostrarServiciosMedicos" style="-fx-background-color: #244B63; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; -fx-background-radius: 8px; -fx-cursor: hand;" text="Servicios Médicos" />
                    <Button onAction="#mostrarEstetica" style="-fx-background-color: #244B63; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; -fx-background-radius: 8px; -fx-cursor: hand;" text="Estética" />
                    <padding>
                        <Insets left="3.0" />
                    </padding>
                    <opaqueInsets>
                        <Insets />
                    </opaqueInsets>
                </HBox>
                <TextField promptText="Buscar producto..." />

                <StackPane prefHeight="500" prefWidth="680.0" style="-fx-background-color: #e4eefd; -fx-background-radius: 12px;">
                    <children>
                        <Label />
                        <TilePane fx:id="contenedorProductos" hgap="15.0" prefColumns="4" prefHeight="220.0" prefWidth="200.0" vgap="15.0">
                            <children>
                                <VBox alignment="CENTER" prefHeight="200.0" prefWidth="150.0" spacing="8.0" style="-fx-background-color: white; -fx-background-radius: 10px; -fx-border-color: #DCE5EA; -fx-border-radius: 10px; -fx-padding: 10px;" TilePane.alignment="CENTER">
                                    <children>
                                        <ImageView fitHeight="65.0" fitWidth="45.0" pickOnBounds="true" preserveRatio="true">
                                            <image>
                                                <Image url="@../imagenes/t1.png" />
                                            </image>
                                        </ImageView>
                                        <Label style="-fx-text-fill: #244B63; -fx-font-size: 13px; -fx-font-weight: bold;" text="Alimento premium (Adulto) 25kg" textAlignment="CENTER" wrapText="true" />
                                        <Label text="\$899.00" />
                                        <Label fx:id="lblStock1" text="Stock: 12" />
                                        <Button mnemonicParsing="false" onAction="#agregarAlimentoPremium" style="-fx-background-color: #658fc5; -fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold; -fx-background-radius: 20px; -fx-cursor: hand;" text="+" />
                                    </children>
                                </VBox>
                                <VBox alignment="CENTER" prefHeight="200.0" prefWidth="150.0" spacing="8.0" style="-fx-background-color: white; -fx-background-radius: 10px; -fx-border-color: #DCE5EA; -fx-border-radius: 10px; -fx-padding: 10px;" TilePane.alignment="CENTER">
                                    <children>
                                        <ImageView fitHeight="65.0" fitWidth="74.0" pickOnBounds="true" preserveRatio="true">
                                            <image>
                                                <Image url="@../imagenes/t2.png" />
                                            </image>
                                        </ImageView>
                                        <Label style="-fx-text-fill: #244B63; -fx-font-size: 13px; -fx-font-weight: bold;" text="Alimento a granel (kg)" textAlignment="CENTER" wrapText="true" />
                                        <Label text="\$60.00/kg" />
                                        <Label fx:id="lblStock2" text="Stock: 35kg" />
                                        <Button mnemonicParsing="false" onAction="#agregarAlimentoGranel" style="-fx-background-color: #658fc5; -fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold; -fx-background-radius: 20px; -fx-cursor: hand;" text="+" />
                                    </children>
                                </VBox>
                                <VBox alignment="CENTER" prefHeight="200.0" prefWidth="150.0" spacing="8.0" style="-fx-background-color: white; -fx-background-radius: 10px; -fx-border-color: #DCE5EA; -fx-border-radius: 10px; -fx-padding: 10px;">
                                    <children>
                                        <ImageView fitHeight="87.0" fitWidth="84.0" pickOnBounds="true" preserveRatio="true">
                                            <image>
                                                <Image url="@../imagenes/t3.png" />
                                            </image>
                                        </ImageView>
                                        <Label prefHeight="6.0" prefWidth="118.0" style="-fx-text-fill: #244B63; -fx-font-size: 13px; -fx-font-weight: bold;" text="Collar ajustable" textAlignment="CENTER" wrapText="true" />
                                        <Label text="\$75.00" />
                                        <Label fx:id="lblStock3" text="Stock: 8" />
                                        <Button mnemonicParsing="false" onAction="#agregarCollarAjustable" style="-fx-background-color: #658fc5; -fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold; -fx-background-radius: 20px; -fx-cursor: hand;" text="+" />
                                    </children>
                                </VBox>
                                <VBox alignment="CENTER" prefHeight="200.0" prefWidth="150.0" spacing="8.0" style="-fx-background-color: white; -fx-background-radius: 10px; -fx-border-color: #DCE5EA; -fx-border-radius: 10px; -fx-padding: 10px;">
                                    <children>
                                        <ImageView fitHeight="116.0" fitWidth="105.0" pickOnBounds="true" preserveRatio="true">
                                            <image>
                                                <Image url="@../imagenes/t4.png" />
                                            </image>
                                        </ImageView>
                                        <Label prefHeight="6.0" prefWidth="118.0" style="-fx-text-fill: #244B63; -fx-font-size: 13px; -fx-font-weight: bold;" text="Juguete de hueso" textAlignment="CENTER" wrapText="true" />
                                        <Label text="\$50.00" />
                                        <Label fx:id="lblStock4" text="Stock: 6" />
                                        <Button mnemonicParsing="false" onAction="#agregarJugueteHueso" style="-fx-background-color: #658fc5; -fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold; -fx-background-radius: 20px; -fx-cursor: hand;" text="+" />
                                    </children>
                                </VBox>
                                <VBox alignment="CENTER" prefHeight="200.0" prefWidth="150.0" spacing="8.0" style="-fx-background-color: white; -fx-background-radius: 10px; -fx-border-color: #DCE5EA; -fx-border-radius: 10px; -fx-padding: 10px;">
                                    <children>
                                        <ImageView fitHeight="70.0" fitWidth="70.0" pickOnBounds="true" preserveRatio="true">
                                            <image>
                                                <Image url="@../imagenes/t5.png" />
                                            </image>
                                        </ImageView>
                                        <Label style="-fx-text-fill: #244B63; -fx-font-size: 13px; -fx-font-weight: bold;" text="Transportadora portátil" textAlignment="CENTER" wrapText="true" />
                                        <Label text="\$280.00" />
                                        <Label fx:id="lblStock5" text="Stock: 5" />
                                        <Button mnemonicParsing="false" onAction="#agregarTransportadoraPortatil" style="-fx-background-color: #658fc5; -fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold; -fx-background-radius: 20px; -fx-cursor: hand;" text="+" />
                                    </children>
                                </VBox>
                                <VBox alignment="CENTER" prefHeight="200.0" prefWidth="150.0" spacing="8.0" style="-fx-background-color: white; -fx-background-radius: 10px; -fx-border-color: #DCE5EA; -fx-border-radius: 10px; -fx-padding: 10px;">
                                    <children>
                                        <ImageView fitHeight="63.0" fitWidth="65.0" pickOnBounds="true" preserveRatio="true">
                                            <image>
                                                <Image url="@../imagenes/t6.png" />
                                            </image>
                                        </ImageView>
                                        <Label style="-fx-text-fill: #244B63; -fx-font-size: 13px; -fx-font-weight: bold;" text="Shampoo dermatológico" textAlignment="CENTER" wrapText="true" />
                                        <Label text="\$90.00" />
                                        <Label fx:id="lblStock6" text="Stock: 10" />
                                        <Button mnemonicParsing="false" onAction="#agregarShampooDermatologico" style="-fx-background-color: #658fc5; -fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold; -fx-background-radius: 20px; -fx-cursor: hand;" text="+" />
                                    </children>
                                </VBox>
                                <VBox alignment="CENTER" prefHeight="200.0" prefWidth="150.0" spacing="8.0" style="-fx-background-color: white; -fx-background-radius: 10px; -fx-border-color: #DCE5EA; -fx-border-radius: 10px; -fx-padding: 10px;">
                                    <children>
                                        <ImageView fitHeight="65.0" fitWidth="32.0" pickOnBounds="true" preserveRatio="true">
                                            <image>
                                                <Image url="@../imagenes/t7.png" />
                                            </image>
                                        </ImageView>
                                        <Label style="-fx-text-fill: #244B63; -fx-font-size: 13px; -fx-font-weight: bold;" text="Torre rascadora para gato" textAlignment="CENTER" wrapText="true" />
                                        <Label text="\$450.00" />
                                        <Label fx:id="lblStock7" text="Stock: 3" />
                                        <Button mnemonicParsing="false" onAction="#agregarTorreRascadora" style="-fx-background-color: #658fc5; -fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold; -fx-background-radius: 20px; -fx-cursor: hand;" text="+" />
                                    </children>
                                </VBox>
                                <VBox alignment="CENTER" prefHeight="200.0" prefWidth="150.0" spacing="8.0" style="-fx-background-color: white; -fx-background-radius: 10px; -fx-border-color: #DCE5EA; -fx-border-radius: 10px; -fx-padding: 10px;">
                                    <children>
                                        <ImageView fitHeight="65.0" fitWidth="65.0" pickOnBounds="true" preserveRatio="true">
                                            <image>
                                                <Image url="@../imagenes/t8.png" />
                                            </image>
                                        </ImageView>
                                        <Label style="-fx-text-fill: #244B63; -fx-font-size: 13px; -fx-font-weight: bold;" text="Rueda de ejercicio para roedor" textAlignment="CENTER" wrapText="true" />
                                        <Label text="\$180.00" />
                                        <Label fx:id="lblStock8" text="Stock: 7" />
                                        <Button mnemonicParsing="false" onAction="#agregarRuedaEjercicio" style="-fx-background-color: #658fc5; -fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold; -fx-background-radius: 20px; -fx-cursor: hand;" text="+" />
                                    </children>
                                </VBox>
                            </children>
                        </TilePane>
                        <VBox fx:id="contenedorServiciosMedicos" prefHeight="200.0" prefWidth="100.0" spacing="20.0" visible="false">
                            <children>
                                <HBox alignment="BOTTOM_LEFT" prefHeight="201.0" prefWidth="650.0" spacing="20.0" style="-fx-background-radius: 12px; -fx-background-color: #a2b6d3;" VBox.vgrow="ALWAYS">
                                    <children>
                                        <ImageView fitHeight="200.0" fitWidth="220.0" pickOnBounds="true" preserveRatio="true">
                                            <image>
                                                <Image url="@../imagenes/i.png" />
                                            </image>
                                        </ImageView>
                                        <VBox prefHeight="205.0" prefWidth="410.0" style="-fx-background-color: #a2b6d3; -fx-background-radius: 12; -fx-padding: 20;">
                                            <children>
                                                <Label style="-fx-text-fill: #244B63; -fx-font-size: 12px; -fx-font-weight: bold;" text="Nombre del cliente:" />
                                                <TextField prefHeight="26.0" prefWidth="203.0" promptText="Ingrese su nombre" />
                                                <Label style="-fx-text-fill: #244B63; -fx-font-size: 12px; -fx-font-weight: bold;" text="Nombre de la mascota:" />
                                                <TextField promptText="Ingrese el nombre de la mascota" />
                                                <Label style="-fx-text-fill: #244B63; -fx-font-size: 12px; -fx-font-weight: bold;" text="Médicos disponibles" />
                                                <ComboBox promptText="Seleccionar médico" />
                                                <Label style="-fx-text-fill: #244B63; -fx-font-size: 12px; -fx-font-weight: bold;" text="Horario de la cita" />
                                                <ComboBox promptText="Seleccionar horario" />
                                            </children>
                                        </VBox>
                                    </children>
                                </HBox>
                                <TilePane hgap="15.0" prefColumns="2" prefHeight="200.0" prefWidth="200.0" vgap="15.0">
                                    <children>
                                        <VBox alignment="CENTER" prefHeight="200.0" prefWidth="150.0" style="-fx-background-color: white; -fx-background-radius: 10px; -fx-border-color: #DCE5EA; -fx-border-radius: 10px; -fx-padding: 10px;">
                                            <children>
                                                <ImageView fitHeight="92.0" fitWidth="119.0" pickOnBounds="true" preserveRatio="true">
                                                    <image>
                                                        <Image url="@../imagenes/t2.1.png" />
                                                    </image>
                                                </ImageView>
                                                <Label style="-fx-text-fill: #244B63; -fx-font-size: 13px; -fx-font-weight: bold;" text="Consulta General" textAlignment="CENTER" wrapText="true" />
                                                <Label text="\$500.00" />
                                                <Button mnemonicParsing="false" onAction="#agregarConsultaGeneral" style="-fx-background-color: #658fc5; -fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold; -fx-background-radius: 20px; -fx-cursor: hand;" text="+" />
                                            </children>
                                        </VBox>
                                        <VBox alignment="CENTER" prefHeight="200.0" prefWidth="150.0" style="-fx-background-color: white; -fx-background-radius: 10px; -fx-border-color: #DCE5EA; -fx-border-radius: 10px; -fx-padding: 10px;">
                                            <children>
                                                <ImageView fitHeight="69.0" fitWidth="69.0" pickOnBounds="true" preserveRatio="true">
                                                    <image>
                                                        <Image url="@../imagenes/t2.2.png" />
                                                    </image>
                                                </ImageView>
                                                <Label style="-fx-text-fill: #244B63; -fx-font-size: 13px; -fx-font-weight: bold;" text="Aplicación de Vacuna" textAlignment="CENTER" wrapText="true" />
                                                <Label text="\$250.00" />
                                                <Button mnemonicParsing="false" onAction="#agregarAplicacionVacuna" style="-fx-background-color: #658fc5; -fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold; -fx-background-radius: 20px; -fx-cursor: hand;" text="+" />
                                            </children>
                                        </VBox>
                                        <VBox alignment="CENTER" prefHeight="200.0" prefWidth="150.0" style="-fx-background-color: white; -fx-background-radius: 10px; -fx-border-color: #DCE5EA; -fx-border-radius: 10px; -fx-padding: 10px;">
                                            <children>
                                                <ImageView fitHeight="70.0" fitWidth="121.0" pickOnBounds="true" preserveRatio="true">
                                                    <image>
                                                        <Image url="@../imagenes/t2.3.png" />
                                                    </image>
                                                </ImageView>
                                                <Label style="-fx-text-fill: #244B63; -fx-font-size: 13px; -fx-font-weight: bold;" text="Desparacitación" textAlignment="CENTER" wrapText="true" />
                                                <Label text="\$180.00" />
                                                <Button mnemonicParsing="false" onAction="#agregarDesparacitacion" style="-fx-background-color: #658fc5; -fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold; -fx-background-radius: 20px; -fx-cursor: hand;" text="+" />
                                            </children>
                                        </VBox>
                                        <VBox alignment="CENTER" prefHeight="200.0" prefWidth="150.0" style="-fx-background-color: white; -fx-background-radius: 10px; -fx-border-color: #DCE5EA; -fx-border-radius: 10px; -fx-padding: 10px;">
                                            <children>
                                                <ImageView fitHeight="68.0" fitWidth="94.0" pickOnBounds="true" preserveRatio="true">
                                                    <image>
                                                        <Image url="@../imagenes/t2.4.jpeg" />
                                                    </image>
                                                </ImageView>
                                                <Label style="-fx-text-fill: #244B63; -fx-font-size: 13px; -fx-font-weight: bold;" text="Limpieza dental (Profilaxis)" textAlignment="CENTER" wrapText="true" />
                                                <Label text="\$500.00" />
                                                <Button mnemonicParsing="false" onAction="#agregarLimpiezaDental" style="-fx-background-color: #658fc5; -fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold; -fx-background-radius: 20px; -fx-cursor: hand;" text="+" />
                                            </children>
                                        </VBox>
                                    </children>
                                </TilePane>
                            </children>
                        </VBox>
                        <VBox fx:id="contenedorEstetica" prefHeight="200.0" prefWidth="100.0" spacing="20.0" visible="false">
                            <children>
                                <HBox alignment="BOTTOM_LEFT" prefHeight="201.0" prefWidth="650.0" spacing="20.0" style="-fx-background-radius: 12px; -fx-background-color: #a2b6d3;" VBox.vgrow="ALWAYS">
                                    <children>
                                        <ImageView fitHeight="200.0" fitWidth="220.0" pickOnBounds="true" preserveRatio="true">
                                            <image>
                                                <Image url="@../imagenes/i.png" />
                                            </image>
                                        </ImageView>
                                        <VBox prefHeight="205.0" prefWidth="410.0" style="-fx-background-color: #a2b6d3; -fx-background-radius: 12; -fx-padding: 20;">
                                            <children>
                                                <Label style="-fx-text-fill: #244B63; -fx-font-size: 12px; -fx-font-weight: bold;" text="Nombre del cliente:" />
                                                <TextField prefHeight="26.0" prefWidth="203.0" promptText="Ingrese su nombre" />
                                                <Label style="-fx-text-fill: #244B63; -fx-font-size: 12px; -fx-font-weight: bold;" text="Nombre de la mascota:" />
                                                <TextField promptText="Ingrese el nombre de la mascota" />
                                                <Label style="-fx-text-fill: #244B63; -fx-font-size: 12px; -fx-font-weight: bold;" text="Tamaño de la mascota" />
                                                <ComboBox promptText="Seleccionar tamaño" />
                                                <Label style="-fx-text-fill: #244B63; -fx-font-size: 12px; -fx-font-weight: bold;" text="Horario de la cita" />
                                                <ComboBox promptText="Seleccionar horario" />
                                            </children>
                                        </VBox>
                                    </children>
                                </HBox>
                                <TilePane hgap="15.0" prefColumns="2" prefHeight="200.0" prefWidth="200.0" vgap="15.0">
                                    <children>
                                        <VBox alignment="CENTER" prefHeight="200.0" prefWidth="150.0" style="-fx-background-color: white; -fx-background-radius: 10px; -fx-border-color: #DCE5EA; -fx-border-radius: 10px; -fx-padding: 10px;">
                                            <children>
                                                <ImageView fitHeight="80.0" fitWidth="89.0" pickOnBounds="true" preserveRatio="true">
                                                    <image>
                                                        <Image url="@../imagenes/t3.1.png" />
                                                    </image>
                                                </ImageView>
                                                <Label style="-fx-text-fill: #244B63; -fx-font-size: 13px; -fx-font-weight: bold;" text="Baño y corte" textAlignment="CENTER" wrapText="true" />
                                                <Label text="\$300.00" />
                                                <Button mnemonicParsing="false" onAction="#agregarBanoYCorte" style="-fx-background-color: #658fc5; -fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold; -fx-background-radius: 20px; -fx-cursor: hand;" text="+" />
                                            </children>
                                        </VBox>
                                        <VBox alignment="CENTER" prefHeight="200.0" prefWidth="150.0" style="-fx-background-color: white; -fx-background-radius: 10px; -fx-border-color: #DCE5EA; -fx-border-radius: 10px; -fx-padding: 10px;">
                                            <children>
                                                <ImageView fitHeight="80.0" fitWidth="124.0" pickOnBounds="true" preserveRatio="true">
                                                    <image>
                                                        <Image url="@../imagenes/t3.2.png" />
                                                    </image>
                                                </ImageView>
                                                <Label style="-fx-text-fill: #244B63; -fx-font-size: 13px; -fx-font-weight: bold;" text="Baño" wrapText="true" />
                                                <Label text="\$150.00" />
                                                <Button mnemonicParsing="false" onAction="#agregarBano" style="-fx-background-color: #658fc5; -fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold; -fx-background-radius: 20px; -fx-cursor: hand;" text="+" />
                                            </children>
                                        </VBox>
                                        <VBox alignment="CENTER" prefHeight="200.0" prefWidth="150.0" style="-fx-background-color: white; -fx-background-radius: 10px; -fx-border-color: #DCE5EA; -fx-border-radius: 10px; -fx-padding: 10px;">
                                            <children>
                                                <ImageView fitHeight="70.0" fitWidth="121.0" pickOnBounds="true" preserveRatio="true">
                                                    <image>
                                                        <Image url="@../imagenes/t3.3.png" />
                                                    </image>
                                                </ImageView>
                                                <Label style="-fx-text-fill: #244B63; -fx-font-size: 13px; -fx-font-weight: bold;" text="Corte" textAlignment="CENTER" wrapText="true" />
                                                <Label text="\$180.00" />
                                                <Button mnemonicParsing="false" onAction="#agregarCorte" style="-fx-background-color: #658fc5; -fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold; -fx-background-radius: 20px; -fx-cursor: hand;" text="+" />
                                            </children>
                                        </VBox>
                                        <VBox alignment="CENTER" prefHeight="200.0" prefWidth="150.0" style="-fx-background-color: white; -fx-background-radius: 10px; -fx-border-color: #DCE5EA; -fx-border-radius: 10px; -fx-padding: 10px;">
                                            <children>
                                                <ImageView fitHeight="78.0" fitWidth="104.0" pickOnBounds="true" preserveRatio="true">
                                                    <image>
                                                        <Image url="@../imagenes/t3.4.png" />
                                                    </image>
                                                </ImageView>
                                                <Label style="-fx-text-fill: #244B63; -fx-font-size: 13px; -fx-font-weight: bold;" text="Corte de uñas" textAlignment="CENTER" wrapText="true" />
                                                <Label text="\$120.00" />
                                                <Button mnemonicParsing="false" onAction="#agregarCorteUnas" style="-fx-background-color: #658fc5; -fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold; -fx-background-radius: 20px; -fx-cursor: hand;" text="+" />
                                            </children>
                                        </VBox>
                                    </children>
                                </TilePane>
                            </children>
                        </VBox>
                    </children>
                    <padding>
                        <Insets left="3.0" />
                    </padding>
                </StackPane>
                <padding>
                    <Insets left="20.0" top="10.0" />
                </padding>
            </VBox>

            <!-- Resumen de la venta -->
            <VBox prefWidth="440.0" prefHeight="400.0" spacing="5.0"
                  style="-fx-background-color: #e4eefd; -fx-background-radius: 12px; -fx-border-color: #DCE5EA; -fx-border-radius: 12px; -fx-padding: 12px;"
                  HBox.hgrow="NEVER">
                <children>
                    <Label style="-fx-text-fill: #244B63; -fx-font-size: 20px; -fx-font-weight: bold;"
                           text="Resumen de la venta" />
                           <HBox alignment="CENTER" spacing="40.0" style="-fx-padding: 4 0 4 0;">
    <children>
        <Label prefWidth="135.0" alignment="CENTER" style="-fx-text-fill: #244B63; -fx-font-weight: bold;" text="Producto" />
        <Label prefWidth="65.0" alignment="CENTER_LEFT" style="-fx-text-fill: #244B63; -fx-font-weight: bold;" text="Cantidad" />
        <Label prefWidth="75.0" alignment="CENTER_LEFT" style="-fx-text-fill: #244B63; -fx-font-weight: bold;" text="Precio" />
    </children>
</HBox>
                  <ScrollPane fitToWidth="true"
            prefHeight="100.0"
            minHeight="70.0"
            maxHeight="100.0"
            VBox.vgrow="NEVER"
            style="-fx-background-color: transparent;
                   -fx-background: transparent;
                   -fx-border-color: transparent;">
                        <content>
                            <VBox fx:id="listaProductosVenta"
                                  spacing="8.0"
                                  prefWidth="260.0" />
                        </content>
                    </ScrollPane>
                    <Label text="Aquí aparecerán los productos y servicios" />
                    <Label fx:id="lblDescuento" text="Descuento: $0.00" />
                    <Label fx:id="lblTotal"
                           prefHeight="35.0"
                           style="-fx-text-fill: #244B63; -fx-font-size: 20px; -fx-font-weight: bold;"
                           text="Total: $0.00" />
                    <Label style="-fx-text-fill: #244B63; -fx-font-size: 15px; -fx-font-weight: bold;" text="Descuento por convenio:" />
                    <HBox alignment="CENTER">
                        <children>
                            <ComboBox fx:id="cmbDescuento"
                                      prefHeight="26.0"
                                      prefWidth="395.0"
                                      promptText="Seleccionar descuento" />
                        </children>
                    </HBox>
                    <Label prefHeight="30.0" style="-fx-text-fill: #244B63; -fx-font-size: 17px; -fx-font-weight: bold;" text="Método de pago:" />
                    <HBox alignment="CENTER" prefHeight="60.0" prefWidth="200.0" spacing="8.0">
                        <children>
                            <Button mnemonicParsing="false" onAction="#seleccionarEfectivo" prefWidth="90.0" text="Efectivo" />
                            <Button mnemonicParsing="false" onAction="#seleccionarTarjeta" prefWidth="120.0" text="Tarjeta débito/crédito" />
                            <Button mnemonicParsing="false" onAction="#seleccionarTransferencia" prefWidth="120.0" text="Transferencia electrónica" />
                        </children>
                    </HBox>
                    <HBox alignment="CENTER">
                        <children>
                            <Button onAction="#generarTicket" prefHeight="45.0" prefWidth="395.0" style="-fx-background-color: #244B63; -fx-text-fill: white; -fx-font-size: 15px; -fx-font-weight: bold; -fx-background-radius: 8px; -fx-cursor: hand;" text="Generar Ticket" />
                        </children>
                    </HBox>
                </children>
            </VBox>

        </HBox>
    </center>

</BorderPane>
```

## File: pom.xml
```xml
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">

    <modelVersion>4.0.0</modelVersion>

    <groupId>com.clinica</groupId>
    <artifactId>clinica-veterinaria-pos</artifactId>
    <version>1.0-SNAPSHOT</version>

    <properties>
        <maven.compiler.release>21</maven.compiler.release>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
        <javafx.version>21.0.2</javafx.version>
    </properties>

    <dependencies>
        <dependency>
            <groupId>org.openjfx</groupId>
            <artifactId>javafx-controls</artifactId>
            <version>${javafx.version}</version>
        </dependency>

        <dependency>
            <groupId>org.openjfx</groupId>
            <artifactId>javafx-fxml</artifactId>
            <version>${javafx.version}</version>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-compiler-plugin</artifactId>
                <version>3.13.0</version>
            </plugin>

            <plugin>
                <groupId>org.openjfx</groupId>
                <artifactId>javafx-maven-plugin</artifactId>
                <version>0.0.8</version>
                <configuration>
                    <mainClass>com.clinica.App</mainClass>
                </configuration>
            </plugin>
        </plugins>
    </build>

</project>
```
