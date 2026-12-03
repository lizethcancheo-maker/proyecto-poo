package com.clinica.controlador;

import com.clinica.excepcion.NegocioException;
import com.clinica.modelo.Usuario;
import com.clinica.servicio.ContextoAplicacion;
import com.clinica.vista.Dialogos;
import java.io.IOException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/**
 * CONTROLADOR de la pantalla Login.fxml (VISTA).
 * <p>
 * Su trabajo: recibir los clics y textos de la vista, pedirle al servicio
 * de autenticación (MODELO) que valide, y navegar a la pantalla principal.
 * No contiene usuarios ni contraseñas: eso está en {@code usuarios.json}.
 */
public class LoginController {

    @FXML
    private TextField txtUsuario;

    @FXML
    private PasswordField txtContrasena;

    private final ContextoAplicacion contexto = ContextoAplicacion.obtener();

    /** Permite iniciar sesión también con la tecla Enter en el campo de contraseña. */
    @FXML
    private void initialize() {
        txtContrasena.setOnAction(this::iniciarSesion);
    }

    @FXML
    public void iniciarSesion(ActionEvent event) {
        try {
            Usuario usuario = contexto.getAutenticacion().autenticar(txtUsuario.getText(), txtContrasena.getText());
            contexto.setUsuarioActual(usuario);
            abrirPantallaPrincipal();
        } catch (NegocioException e) {
            Dialogos.error("Error de inicio de sesión", e.getTitulo(), e.getMessage());
        } catch (IOException e) {
            Dialogos.error("Error", "No se pudo abrir la pantalla principal", e.getMessage());
        }
    }

    /** Cambia la escena de la misma ventana conservando su tamaño y posición. */
    private void abrirPantallaPrincipal() throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/clinica/vista/Principal.fxml"));
        Parent root = loader.load();

        Stage ventana = (Stage) txtUsuario.getScene().getWindow();
        double ancho = ventana.getWidth();
        double alto = ventana.getHeight();
        double x = ventana.getX();
        double y = ventana.getY();

        ventana.setScene(new Scene(root, ancho, alto));
        ventana.setTitle("VETCARE - Punto de Venta");
        ventana.setX(x);
        ventana.setY(y);
    }
}
