package com.clinica.vista;

import com.clinica.modelo.ItemVendible;
import com.clinica.servicio.CatalogoServicio;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;

/**
 * Apoyo para las "tarjetas" (cada VBox con imagen, nombre, precio y botón "+")
 * que ya están dibujadas en Principal.fxml. Así no hay que cambiar el diseño:
 * en lugar de eso, al arrancar se actualiza el precio mostrado con el del
 * catálogo JSON y se habilita el buscador.
 * <p>
 * Estructura esperada de cada tarjeta: [imagen, nombre, precio, (stock), botón +].
 */
public final class TarjetasVista {

    private TarjetasVista() {
    }

    /** Busca todas las tarjetas dentro de un contenedor. */
    private static List<VBox> buscarTarjetas(Parent raiz) {
        List<VBox> tarjetas = new ArrayList<>();
        for (Node hijo : raiz.getChildrenUnmodifiable()) {
            if (hijo instanceof VBox caja && esTarjeta(caja)) {
                tarjetas.add(caja);
            } else if (hijo instanceof Parent padre) {
                tarjetas.addAll(buscarTarjetas(padre));
            }
        }
        return tarjetas;
    }

    private static boolean esTarjeta(VBox caja) {
        return caja.getChildren().size() >= 4
                && caja.getChildren().get(1) instanceof Label
                && caja.getChildren().get(2) instanceof Label
                && caja.getChildren().get(caja.getChildren().size() - 1) instanceof Button;
    }

    /** Pone en cada tarjeta el precio real que viene de catalogo.json (según el nombre mostrado). */
    public static void sincronizarPrecios(CatalogoServicio catalogo, Parent... contenedores) {
        for (Parent contenedor : contenedores) {
            for (VBox tarjeta : buscarTarjetas(contenedor)) {
                Label nombre = (Label) tarjeta.getChildren().get(1);
                Label precio = (Label) tarjeta.getChildren().get(2);
                catalogo.buscarPorNombre(nombre.getText()).ifPresent(item -> precio.setText(textoPrecio(item)));
            }
        }
    }

    /** Muestra solo las tarjetas cuyo nombre contiene el texto buscado (sin importar mayúsculas). */
    public static void filtrar(String texto, Parent... contenedores) {
        String buscado = texto == null ? "" : texto.trim().toLowerCase();
        for (Parent contenedor : contenedores) {
            for (VBox tarjeta : buscarTarjetas(contenedor)) {
                String nombre = ((Label) tarjeta.getChildren().get(1)).getText().toLowerCase();
                boolean visible = buscado.isEmpty() || nombre.contains(buscado);
                tarjeta.setVisible(visible);
                tarjeta.setManaged(visible);
            }
        }
    }

    private static String textoPrecio(ItemVendible item) {
        String unidad = item.getUnidadMedida();
        return Formato.dinero(item.getPrecio()) + (unidad.isEmpty() ? "" : "/" + unidad);
    }

    /** Nombres de los elementos que ya tienen tarjeta dibujada en el FXML. */
    public static Set<String> nombresExistentes(Parent... contenedores) {
        Set<String> nombres = new HashSet<>();
        for (Parent contenedor : contenedores) {
            for (VBox tarjeta : buscarTarjetas(contenedor)) {
                nombres.add(((Label) tarjeta.getChildren().get(1)).getText());
            }
        }
        return nombres;
    }

    /**
     * Crea por código una tarjeta con el mismo aspecto que las del FXML
     * (imagen, nombre, precio, stock si es producto, y botón "+").
     *
     * @param imagen    imagen del elemento; puede ser null
     * @param alAgregar acción del botón "+" (la decide el controlador)
     */
    public static VBox crearTarjeta(ItemVendible item, Image imagen, Runnable alAgregar) {
        VBox tarjeta = new VBox(8.0);
        tarjeta.setAlignment(Pos.CENTER);
        tarjeta.setPrefSize(150.0, 200.0);
        tarjeta.setStyle("-fx-background-color: white; -fx-background-radius: 10px; "
                + "-fx-border-color: #DCE5EA; -fx-border-radius: 10px; -fx-padding: 10px;");

        ImageView vista = new ImageView();
        vista.setFitHeight(80.0);
        vista.setFitWidth(110.0);
        vista.setPreserveRatio(true);
        if (imagen != null) {
            vista.setImage(imagen);
        }

        Label nombre = new Label(item.getNombre());
        nombre.setStyle("-fx-text-fill: #244B63; -fx-font-size: 13px; -fx-font-weight: bold;");
        nombre.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
        nombre.setWrapText(true);

        Label precio = new Label(textoPrecio(item));

        tarjeta.getChildren().addAll(vista, nombre, precio);
        if (item.controlaInventario()) {
            tarjeta.getChildren().add(new Label("Stock: 0"));
        }

        Button agregar = new Button("+");
        agregar.setStyle("-fx-background-color: #658fc5; -fx-text-fill: white; -fx-font-size: 18px; "
                + "-fx-font-weight: bold; -fx-background-radius: 20px; -fx-cursor: hand;");
        agregar.setOnAction(e -> alAgregar.run());
        tarjeta.getChildren().add(agregar);
        return tarjeta;
    }

    /** Etiqueta de stock de una tarjeta de producto (la tercera posición, después del precio). */
    public static Label etiquetaStock(VBox tarjeta) {
        return (Label) tarjeta.getChildren().get(3);
    }

    /**
     * Quita de la pantalla la tarjeta del código indicado. Cada tarjeta guarda
     * su código en {@code userData} (en el FXML con {@code userData="PROD-001"}
     * y en las creadas por código desde el controlador).
     *
     * @return true si se encontró y se quitó la tarjeta
     */
    public static boolean quitarTarjeta(String codigo, Parent... contenedores) {
        boolean quitada = false;
        for (Parent contenedor : contenedores) {
            for (VBox tarjeta : buscarTarjetas(contenedor)) {
                if (codigo.equals(tarjeta.getUserData()) && tarjeta.getParent() instanceof Pane padre) {
                    padre.getChildren().remove(tarjeta);
                    quitada = true;
                }
            }
        }
        return quitada;
    }

    /**
     * Al arrancar, quita las tarjetas del FXML cuyo código ya no está en
     * catalogo.json (elementos eliminados en una sesión anterior).
     */
    public static void quitarTarjetasSinCatalogo(CatalogoServicio catalogo, Parent... contenedores) {
        for (Parent contenedor : contenedores) {
            for (VBox tarjeta : buscarTarjetas(contenedor)) {
                if (tarjeta.getUserData() instanceof String codigo
                        && catalogo.buscarPorCodigo(codigo).isEmpty()
                        && tarjeta.getParent() instanceof Pane padre) {
                    padre.getChildren().remove(tarjeta);
                }
            }
        }
    }
}
