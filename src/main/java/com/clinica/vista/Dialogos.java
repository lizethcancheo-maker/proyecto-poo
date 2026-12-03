package com.clinica.vista;

import java.util.Optional;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextInputDialog;

/** Ventanas emergentes reutilizables. Así los controladores no repiten código de {@code Alert}. */
public final class Dialogos {

    private Dialogos() {
    }

    public static void informacion(String titulo, String mensaje) {
        mostrar(AlertType.INFORMATION, titulo, null, mensaje);
    }

    public static void error(String titulo, String encabezado, String mensaje) {
        mostrar(AlertType.ERROR, titulo, encabezado, mensaje);
    }

    /** Pregunta Aceptar/Cancelar. @return true si el usuario aceptó */
    public static boolean confirmar(String titulo, String encabezado, String mensaje) {
        Alert alerta = new Alert(AlertType.CONFIRMATION);
        alerta.setTitle(titulo);
        alerta.setHeaderText(encabezado);
        alerta.setContentText(mensaje);
        Optional<ButtonType> opcion = alerta.showAndWait();
        return opcion.isPresent() && opcion.get() == ButtonType.OK;
    }

    /** Pide un texto. @return lo escrito, o vacío si el usuario canceló */
    public static Optional<String> pedirTexto(String titulo, String encabezado, String mensaje, String valorInicial) {
        TextInputDialog dialogo = new TextInputDialog(valorInicial);
        dialogo.setTitle(titulo);
        dialogo.setHeaderText(encabezado);
        dialogo.setContentText(mensaje);
        return dialogo.showAndWait();
    }

    private static void mostrar(AlertType tipo, String titulo, String encabezado, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(encabezado);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
