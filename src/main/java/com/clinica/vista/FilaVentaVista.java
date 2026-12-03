package com.clinica.vista;

import com.clinica.modelo.Carrito;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;

/**
 * Construye la fila visual de un elemento del resumen de venta
 * (nombre, cantidad con botón "-" y precio). Usa los mismos estilos y medidas
 * que tenía la pantalla original.
 */
public final class FilaVentaVista {

    private FilaVentaVista() {
    }

    /**
     * @param entrada elemento del carrito que se dibuja
     * @param alQuitar acción a ejecutar cuando se presiona "-" (la decide el controlador)
     */
    public static HBox crear(Carrito.Entrada entrada, Runnable alQuitar) {
        HBox fila = new HBox(25.0);
        fila.setAlignment(Pos.CENTER);

        Label lblNombre = new Label(entrada.getItem().getNombre());
        lblNombre.setPrefWidth(135.0);
        lblNombre.setAlignment(Pos.CENTER_LEFT);
        lblNombre.setWrapText(true);
        lblNombre.setStyle("-fx-text-fill: #244B63; -fx-font-weight: bold;");

        Label lblCantidad = new Label(String.valueOf(entrada.getCantidad()));
        lblCantidad.setPrefWidth(30.0);
        lblCantidad.setAlignment(Pos.CENTER);
        lblCantidad.setStyle("-fx-text-fill: #244B63; -fx-font-weight: bold;");

        Button btnQuitar = new Button("-");
        btnQuitar.setStyle("-fx-background-color: #d9534f; -fx-text-fill: white; -fx-font-weight: bold; "
                + "-fx-background-radius: 12px; -fx-cursor: hand;");
        btnQuitar.setOnAction(e -> alQuitar.run());

        HBox boxCantidad = new HBox(6.0, lblCantidad, btnQuitar);
        boxCantidad.setAlignment(Pos.CENTER);
        boxCantidad.setPrefWidth(65.0);

        Label lblPrecio = new Label(Formato.dinero(entrada.getSubtotal()));
        lblPrecio.setPrefWidth(75.0);
        lblPrecio.setAlignment(Pos.CENTER);
        lblPrecio.setStyle("-fx-text-fill: #244B63; -fx-font-weight: bold;");

        fila.getChildren().addAll(lblNombre, boxCantidad, lblPrecio);
        return fila;
    }
}
